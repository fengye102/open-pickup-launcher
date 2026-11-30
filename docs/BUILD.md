# 构建说明（不用 Gradle）

## 依赖

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 17+ | 提供 `javac` / `keytool`；`JAVA_HOME` 可选 |
| Android SDK | build-tools 34+ | 提供 `aapt2`、`d8`、`zipalign`、`apksigner` |
| Android platform | `android-35` | 提供 `android.jar` |
| Python | 3.8+ | 构建驱动与 dex 合并 |

> 平台包缺失时可用 `sdkmanager "platforms;android-35"`，或直接解压 Google 的 `platform-35_rXX.zip` 到 `$ANDROID_SDK_ROOT/platforms/`。

## 一键构建

```bash
export ANDROID_SDK_ROOT=/path/to/sdk
python3 scripts/build.py
```

产物：`build/openpickup-1.0.0.apk`（v1+v2 已签名）。

## 常用参数

| 参数 | 作用 |
| --- | --- |
| `--sdk PATH` | 指定 SDK（优先于环境变量） |
| `--version-name 1.1.0` `--version-code 2` | 版本号 |
| `--min-sdk 26` `--target-sdk 35` | SDK 区间 |
| `--keystore my.jks` | 用自有签名（默认生成 `build/openpickup-debug.keystore`） |
| `--no-sign` | 只产出 unsigned APK |

## 构建流水线

```
res/ ──aapt2 compile──► compiled/res.zip
                            │
AndroidManifest.xml ──aapt2 link──► build/unsigned.apk + build/gen/R.java
                            │
java/ ────────────javac───► build/obj/*.class
                            │
                        d8 ─► build/dex/classes.dex
                            │
          merge-dex.py + zipalign ─► build/aligned.apk
                            │
                     apksigner ─► build/openpickup-<ver>.apk
```

### 踩坑记录

- `aapt2 link` 只管资源，不生成 dex；`classes.dex` 要自己塞进 zip（`scripts/merge-dex.py`），**zipalign 必须在签名之前**。
- JDK 23 上 `javac -source/-target 11` 会报 “requires --boot-class-path”，改用 `--release 11` + `-classpath android.jar`。
- `AndroidManifest.xml` 的注释里不能出现 `--`（XML 规范），写 `adb` 命令示例时容易中招。
- Windows 上 `d8` / `apksigner` 是 `.bat`，解析工具路径时要按 `.exe`→`.bat`→无后缀 依次尝试。
