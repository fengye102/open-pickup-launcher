#!/usr/bin/env python3
"""Copy classes.dex into an aapt2-linked APK (aapt2 cannot emit dex itself)."""
import shutil
import sys
import zipfile


def main(apk_path: str, dex_path: str) -> int:
    shutil.copyfile(apk_path, apk_path + ".tmp")
    with zipfile.ZipFile(apk_path + ".tmp", "a", zipfile.ZIP_DEFLATED) as zf:
        names = set(zf.namelist())
        if "classes.dex" in names:
            raise SystemExit("apk already contains classes.dex")
        zf.write(dex_path, "classes.dex")
    shutil.move(apk_path + ".tmp", apk_path)
    print("merged classes.dex into", apk_path)
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    sys.exit(main(sys.argv[1], sys.argv[2]))
