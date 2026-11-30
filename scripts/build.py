#!/usr/bin/env python3
"""OpenPickup build driver: aapt2 -> javac -> d8 -> merge -> zipalign -> apksigner.

No Gradle, no network, no SDK manager. Works on Windows, Linux and macOS.

    python3 scripts/build.py
    python3 scripts/build.py --sdk ~/Android/Sdk --version-name 1.0.1
    python3 scripts/build.py --no-sign

Environment: ANDROID_SDK_ROOT (or ANDROID_HOME), JAVA_HOME (optional).
"""
from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
EXE = ".exe" if os.name == "nt" else ""


def log(msg: str) -> None:
    print(msg, flush=True)


def die(msg: str) -> "None":
    print("error: " + msg, file=sys.stderr, flush=True)
    raise SystemExit(1)


def run(args: list[str], what: str) -> None:
    log("  $ " + " ".join(args[:4]) + (" ..." if len(args) > 4 else ""))
    proc = subprocess.run(args, cwd=ROOT, capture_output=True, text=True)
    if proc.stdout.strip():
        print(proc.stdout.rstrip())
    if proc.returncode != 0:
        print(proc.stderr.rstrip(), file=sys.stderr)
        die(what + " failed with code " + str(proc.returncode))
    if proc.stderr.strip():
        print(proc.stderr.rstrip())


def newest_build_tools(sdk: Path) -> Path:
    root = sdk / "build-tools"
    if not root.is_dir():
        die("no build-tools in " + str(sdk))
    def key(p: Path):
        parts = re.findall(r"\d+", p.name)
        return [int(x) for x in parts[:3]] or [0]
    return sorted((p for p in root.iterdir() if p.is_dir()), key=key)[-1]


def tool(bt: Path, name: str) -> str:
    """Resolve a build-tools binary across .exe / .bat / bare names."""
    for cand in (bt / (name + ".exe"), bt / (name + ".bat"), bt / name):
        if cand.exists():
            return str(cand)
    die("missing build-tool: " + name + " in " + str(bt))
    return ""


def find_java_tool(name: str) -> str:
    home = os.environ.get("JAVA_HOME")
    if home:
        cand = Path(home) / "bin" / (name + EXE)
        if cand.exists():
            return str(cand)
    found = shutil.which(name)
    if found:
        return found
    die(name + " not found; install a JDK 17+ or set JAVA_HOME")
    return ""


def main() -> int:
    ap = argparse.ArgumentParser(description="Build OpenPickup without Gradle")
    ap.add_argument("--sdk", default=os.environ.get("ANDROID_SDK_ROOT") or os.environ.get("ANDROID_HOME"))
    ap.add_argument("--version-name", default="1.0.0")
    ap.add_argument("--version-code", type=int, default=1)
    ap.add_argument("--min-sdk", type=int, default=26)
    ap.add_argument("--target-sdk", type=int, default=35)
    ap.add_argument("--keystore", default="")
    ap.add_argument("--no-sign", action="store_true")
    args = ap.parse_args()

    if not args.sdk:
        die("pass --sdk <path> or set ANDROID_SDK_ROOT")
    sdk = Path(args.sdk).expanduser().resolve()

    bt = newest_build_tools(sdk)
    aapt2 = tool(bt, "aapt2")
    d8 = tool(bt, "d8")
    zipalign = tool(bt, "zipalign")
    apksigner = tool(bt, "apksigner")
    android_jar = sdk / "platforms" / ("android-" + str(args.target_sdk)) / "android.jar"
    for binary in (aapt2, d8, zipalign, apksigner, str(android_jar)):
        if not Path(binary).exists():
            die("missing: " + binary)

    java = find_java_tool("javac")
    keytool = find_java_tool("keytool")
    log("build-tools " + bt.name + " | android-" + str(args.target_sdk) + " | " + args.version_name)

    out = ROOT / "build"
    gen, obj, dex, compiled = out / "gen", out / "obj", out / "dex", out / "compiled"
    if out.exists():
        shutil.rmtree(out)
    for d in (gen, obj, dex, compiled):
        d.mkdir(parents=True)

    log("[1/6] aapt2 compile")
    run([aapt2, "compile", "--dir", str(ROOT / "app/src/main/res"),
         "-o", str(compiled / "res.zip")], "aapt2 compile")

    log("[2/6] aapt2 link")
    run([aapt2, "link",
         "-o", str(out / "unsigned.apk"),
         "-I", str(android_jar),
         "--manifest", str(ROOT / "app/src/main/AndroidManifest.xml"),
         "-R", str(compiled / "res.zip"),
         "-A", str(ROOT / "app/src/main/assets"),
         "--java", str(gen),
         "--auto-add-overlay",
         "--min-sdk-version", str(args.min_sdk),
         "--target-sdk-version", str(args.target_sdk),
         "--version-code", str(args.version_code),
         "--version-name", args.version_name], "aapt2 link")
    if not (out / "unsigned.apk").exists():
        die("aapt2 link produced no apk")

    log("[3/6] javac")
    sources = sorted(list(gen.rglob("*.java")) + list((ROOT / "app/src/main/java").rglob("*.java")))
    if not sources:
        die("no java sources found")
    run([java, "--release", "11", "-encoding", "UTF-8", "-nowarn",
         "-classpath", str(android_jar),
         "-d", str(obj)] + [str(s) for s in sources], "javac")

    log("[4/6] d8")
    classes = sorted(obj.rglob("*.class"))
    run([d8, "--lib", str(android_jar), "--min-api", str(args.min_sdk),
         "--output", str(dex)] + [str(c) for c in classes], "d8")

    log("[5/6] merge dex + zipalign")
    unaligned = out / "unaligned.apk"
    shutil.copyfile(out / "unsigned.apk", unaligned)
    run([sys.executable, str(ROOT / "scripts/merge-dex.py"), str(unaligned),
         str(dex / "classes.dex")], "merge-dex")
    run([zipalign, "-f", "4", str(unaligned), str(out / "aligned.apk")], "zipalign")

    if args.no_sign:
        target = out / ("openpickup-" + args.version_name + "-unsigned.apk")
        shutil.copyfile(out / "aligned.apk", target)
        log("built (unsigned): " + str(target))
        return 0

    log("[6/6] sign")
    keystore = Path(args.keystore) if args.keystore else ROOT / ".keys" / "openpickup-debug.keystore"
    keystore.parent.mkdir(parents=True, exist_ok=True)
    if not keystore.exists():
        log("  generating debug keystore " + keystore.name)
        run([keytool, "-genkeypair", "-keystore", str(keystore), "-alias", "openpickup",
             "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000",
             "-storepass", "android", "-keypass", "android",
             "-dname", "CN=OpenPickup Debug, OU=dev, O=OpenPickup, C=CN"], "keytool")

    apk = out / ("openpickup-" + args.version_name + ".apk")
    run([apksigner, "sign", "--ks", str(keystore), "--ks-pass", "pass:android",
         "--key-pass", "pass:android", "--v1-signing-enabled", "true",
         "--v2-signing-enabled", "true", "--out", str(apk), str(out / "aligned.apk")], "apksigner")
    run([apksigner, "verify", "--print-certs", str(apk)], "apksigner verify")
    log("")
    log("built: " + str(apk))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
