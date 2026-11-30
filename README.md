<p align="center">
  <a href="https://github.com/fengye102/open-pickup-launcher/actions/workflows/build.yml"><img alt="build" src="https://github.com/fengye102/open-pickup-launcher/actions/workflows/build.yml/badge.svg"></a>
  <a href="https://github.com/fengye102/open-pickup-launcher/releases/latest"><img alt="release" src="https://img.shields.io/github/v/release/fengye102/open-pickup-launcher"></a>
  <a href="LICENSE"><img alt="license" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>
<p align="center">
  <b>取件助手 / OpenPickup</b><br>
  一步打开各家快递取件码 · 零权限 · 不联网 · MIT
</p>

## 这是什么

国内取件码散落在菜鸟、淘宝、拼多多、京东、小红书各自的 App 里，每次要点四五层。
**OpenPickup** 把「打开取件码 / 查看待取快递」变成一次点击：

- 优先用各家 App 的 **deep link** 直达取件码页面；
- 深链不可用时退回**打开官方 App**；
- 再不行就用**浏览器打开网页版**兜底；
- 桌面快捷方式、桌面小组件、`adb`/Tasker 自动化入口一应俱全。

## 设计原则

| 原则 | 落地方式 |
| --- | --- |
| 零权限 | `AndroidManifest.xml` 里没有任何 `<uses-permission>`，无 `INTERNET` |
| 不联网 | 代码中不存在 Socket / HttpURLConnection / WebView |
| 零依赖 | 只依赖 Android framework，不用 AndroidX / Kotlin，APK < 40 KB |
| 数据驱动 | 站点目录是 `app/src/main/assets/sites.json`，加站点不用改 Java |
| 可构建 | `scripts/build.py` 直接用 aapt2 / javac / d8 / apksigner，不依赖 Gradle |
| 可审计 | 全部逻辑集中在 `Router`（约 150 行），有日志、有环境自检 |

## 视觉

**Liquid Glass 风格**：四层材质（网格柔光背景 → 磨砂玻璃体 → 斜向折射 → 镜面顶边），
卡片能透出背景颜色，按下有 0.97 缩放回弹；亮/暗双主题各有一套 token，
平板与横屏自动收窄到 560dp 阅读列。

| 亮色 | 暗色 |
| --- | --- |
| ![light](docs/screenshots/home-light.png) | ![dark](docs/screenshots/home-dark.png) |

材质无关模糊：不依赖 API 31 的 `RenderEffect`，API 26 上效果一致；
像素级验收脚本见 `scripts/check-visuals.py`，规范见 [docs/VISUAL.md](docs/VISUAL.md)。

## 功能

- **取件码**：菜鸟身份码、淘宝取件码、拼多多身份码、京东订单、小红书待取
- **待取快递**：淘宝末端驿站列表、拼多多/京东订单列表
- **收藏置顶**：长按条目收藏，置顶并显示 ★
- **站点口令**：把站点目录导出成一段文本口令发给同学，对方粘贴即可导入（纯本地、不上传）
- **三种打开策略**（设置页可切换）：自动 / 仅深链 / 仅浏览器
- **长按条目**：手动选择具体深链或浏览器目标，方便调试新加的站点
- **环境自检**：一键列出每个站点「App 是否安装 / 深链是否可解析 / 有无网页兜底」
- **自动化入口**：

  ```bash
  adb shell am start -a io.github.openpickup.action.OPEN --es site taobao \
        -n io.github.openpickup/.HomeActivity
  ```

  站点 id 走白名单校验，未知 id 会被拒绝并提示。

## 构建

需要：JDK 17+、Android SDK（build-tools + `platforms/android-35`）、Python 3。**不需要 Gradle，不需要联网**。

```bash
export ANDROID_SDK_ROOT=~/Android/Sdk   # Windows: set ANDROID_SDK_ROOT=D:\Android\Sdk
python3 scripts/build.py                # -> build/openpickup-1.0.0.apk
```

Windows 也可以用 `powershell -ExecutionPolicy Bypass -File scripts/build.ps1 -Sdk D:\Android\Sdk`。

细节见 [docs/BUILD.md](docs/BUILD.md)，架构见 [docs/DESIGN.md](docs/DESIGN.md)。

## 安装

```bash
adb install -r build/openpickup-1.0.0.apk
```

发布版请用你自己的 keystore 签名：`python3 scripts/build.py --keystore my.jks`。

## 添加一个站点

编辑 `app/src/main/assets/sites.json`：

```json
{
  "id": "site_id",
  "group": "pickup",
  "label": "显示名",
  "hint": "副标题",
  "monogram": "单",
  "color": "#123456",
  "package": "com.example.app",
  "deepLinks": ["scheme://path"],
  "web": "https://example.com/fallback",
  "openAppOnDeepLinkMiss": true
}
```

如果新站点用了新的 URL scheme，还要在 `AndroidManifest.xml` 的 `<queries>` 里声明，否则 Android 11+ 的包可见性会挡住解析。

## 目录结构

```
app/src/main/
  AndroidManifest.xml
  assets/sites.json        # 站点目录（数据，不是代码）
  java/io/github/openpickup/
    Router.java            # 深链 → App → 浏览器 的降级路由
    SiteCatalog.java       # 读取并校验 sites.json
    Site.java  Actions.java  Prefs.java  RouteMode.java  Ui.java  AboutInfo.java
    HomeActivity.java  SettingsActivity.java  PickupWidgetProvider.java
  res/                     # 布局、主题、图标、快捷方式、小组件
scripts/
  build.py                 # 构建驱动（跨平台）
  build.ps1  build.sh      # 薄包装
  merge-dex.py             # 把 classes.dex 合进 aapt2 产物
docs/                      # 设计与构建说明
```

## 兼容性

- `minSdk 26`（Android 8.0），`targetSdk 35`（Android 15）
- 已在 Android 15 x86_64 模拟器实测：安装、冷启动、三级降级、自动化入口、白名单拦截

## 已知限制

- 站点的深链属于各厂商私有 scheme，随时可能变更；改 `sites.json` 即可修，不需要发新版代码逻辑。
- 部分厂商的取件码页面需要登录态，本应用不参与登录，只负责「跳到正确的地方」。
- `HomeActivity` 为了支持自动化而 `exported`，站点 id 有白名单校验；若你不需要自动化，可自行加签名级权限。

## 发版

CI 是唯一的发版通道（[`.github/workflows/build.yml`](.github/workflows/build.yml)）：

```bash
git tag v1.4.0 && git push origin v1.4.0   # 构建 + 校验签名 + 自动创建 Release 并挂 APK
```

- `push` / PR：只构建并上传 artifact，用于验证可编译；
- `tag v*`：额外跑 `apksigner verify` 并调用 `gh release create`（或已存在时 `upload --clobber`）；
- 想要升级时不换签名，把 keystore 塞进仓库 secret（只需要一次）：

  ```bash
  base64 -w0 .keys/openpickup-debug.keystore | gh secret set KEYSTORE_B64
  ```

  没配的话 CI 会临时生成一把钥匙，各次发行签名不同，`install -r` 覆盖升级会失败。

硬件在环的冒烟测试见 [`.github/workflows/smoke.yml`](.github/workflows/smoke.yml)：起 API 35 模拟器 → 安装 → 断言站点目录渲染 → 断言自动化入口会路由 → 用 `check-visuals.py` 验收玻璃材质。

## 致谢

产品思路参考了同类开源项目 [MashiroJKB/pickupcode](https://github.com/MashiroJKB/pickupcode)（MIT，Kotlin/Compose，短信解析路线）。
本项目**未使用其任何代码**，定位也不同：那边读短信解析取件码，这边零权限做深链发起；
借鉴的只有三点设计经验：玻璃背景缓存、收藏置顶、规则分享。

## 许可

MIT，见 [LICENSE](LICENSE)。本项目是独立实现，未使用任何第三方组件。
