<p align="center">
  <img src="docs/screenshots/icon-120.png" width="96" alt="校园取件助手">
</p>

<h1 align="center">校园取件助手<br><sub>Campus Pickup</sub></h1>

<p align="center">
  <a href="https://github.com/fengye102/open-pickup-launcher/actions/workflows/build.yml"><img alt="build" src="https://github.com/fengye102/open-pickup-launcher/actions/workflows/build.yml/badge.svg"></a>
  <a href="https://github.com/fengye102/open-pickup-launcher/releases/latest"><img alt="release" src="https://img.shields.io/github/v/release/fengye102/open-pickup-launcher"></a>
  <a href="LICENSE"><img alt="license" src="https://img.shields.io/badge/license-MIT-blue"></a>
  <img alt="minSdk" src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3ddc84">
  <img alt="size" src="https://img.shields.io/badge/APK-58%20KB-2f6b4f">
</p>

一款零权限、不联网的 Android 取件码快捷启动器：把散落在菜鸟、淘宝、拼多多、京东、小红书里的取件入口收进一个界面，点一下就直达取件码页面。

整个应用只有 14 个类、58 KB，只依赖 Android framework —— 没有 AndroidX、没有 Kotlin、没有第三方库，也没有任何 `uses-permission`。

## 下载安装

前往 [Releases](https://github.com/fengye102/open-pickup-launcher/releases/latest) 下载最新 `openpickup-<版本>.apk`，或直接命令行安装：

```bash
adb install -r openpickup-1.4.1.apk
```

也可以在手机文件管理器里点开 APK 安装（需允许「安装未知来源应用」）。

> 系统要求：Android 8.0（API 26）及以上；已在 Android 15 实测。

## 界面预览

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home-light.png" width="420"><br><sub>亮色 · Liquid Glass</sub></td>
    <td align="center"><img src="docs/screenshots/home-dark.png" width="420"><br><sub>暗色</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="docs/screenshots/settings-share.png" width="420"><br><sub>设置页 · 外观与策略</sub></td>
  </tr>
</table>

## 核心功能

- **一键直达**：取件码（菜鸟身份码 / 淘宝取件码 / 拼多多身份码）与待取快递（淘宝末端驿站、拼多多订单、京东订单、小红书待取）分两组呈现。
- **三级降级路由**：先试深链（带包名限定）→ 打不开就唤起官方 App → 再不行用浏览器打开网页版，全程先 `resolveActivity` 再 `startActivity`，不会抛 `ActivityNotFoundException`。
- **外观可调**：设置页「外观」卡片可选 跟随系统 / 浅色 / 深色，背景可选 柔光（极光色场）或 纯色（安静渐变），切换即时生效。
- **收藏置顶**：长按任意条目收藏，置顶到分组最前并显示 ★。
- **长按菜单**：收藏 / 选择目标（手动指定某条深链或网页）/ 复制链接。
- **站点口令**：设置页把站点配置导出成一段 `OPC1:<crc32>:<base64>` 文本口令，发给同学后对方粘贴即可导入，纯剪贴板传递、不上传任何服务器。
- **三种打开策略**：自动 / 仅深链 / 仅浏览器，按习惯切换。
- **环境自检**：一键列出每个站点的「App 是否安装 / 深链是否可解析 / 有无网页兜底」，排障不用猜。
- **桌面入口**：2×4 玻璃小组件、静态快捷方式、`adb`/Tasker 可用的自动化 intent。
- **站点目录数据化**：所有站点写在 `app/src/main/assets/sites.json`，加一个平台 = 提一个 JSON 补丁，不用改 Java。
- **Liquid Glass 界面**：柔光网格背景 + 磨砂玻璃卡片 + 镜面高光 + 按压回弹；亮/暗双主题；平板与横屏自动收窄到 560dp 阅读列。
- **中文优先**：无论系统语言是中文还是英文，界面与桌面图标名都显示「校园取件助手」。

## 为什么零权限也能直达取件码

它不读短信、不抓取包裹、不登录账号，也不联网。所谓「直达」，本质是**构造一条 intent 交给系统去解析**：

```
Router.open(site):
  对每条深链:  能解析 → startActivity 并结束
  自动模式下:  宿主 App 已安装 → 打开 App
  兜底:        网页版 → 包名限定优先，其次任意浏览器
```

因此 `AndroidManifest.xml` 里**一个权限都没有**，代码里也没有 `Socket` / `HttpURLConnection` / `WebView`。站点数据是本地的 JSON，口令分享也只是复制一段文本。

## 自动化用法

```bash
# 直接打开某个站点的取件码（站点 id 走白名单校验，未知 id 会被拒绝）
adb shell am start -a io.github.openpickup.action.OPEN --es site taobao \
      -n io.github.openpickup/.HomeActivity
```

`site` 取值：`cainiao` `taobao` `pinduoduo` `taobao_pending` `pinduoduo_pending` `jd` `xhs`。

## 本地构建

不需要 Gradle，也不需要联网拉依赖，只要有 JDK 17+、Android SDK（build-tools + `platforms/android-35`）和 Python 3：

```bash
export ANDROID_SDK_ROOT=~/Android/Sdk        # Windows: set ANDROID_SDK_ROOT=D:\Android\Sdk
python3 scripts/build.py                      # 产物 build/openpickup-1.4.1.apk
```

Windows 等价写法：`powershell -ExecutionPolicy Bypass -File scripts/build.ps1 -Sdk D:\Android\Sdk`。
更多细节见 [docs/BUILD.md](docs/BUILD.md)，架构见 [docs/DESIGN.md](docs/DESIGN.md)，视觉规范见 [docs/VISUAL.md](docs/VISUAL.md)。

## 项目结构

```
app/src/main/
  AndroidManifest.xml            零权限声明 + 包可见性 <queries>
  assets/sites.json              站点目录（数据，不是代码）
  java/io/github/openpickup/
    Router.java                  深链 → App → 浏览器 的降级路由
    SiteCatalog.java             读取并校验 sites.json，合并导入的站点
    CatalogToken.java            站点口令的编码 / 校验（Base64 + CRC32）
    Prefs.java  Site.java  RouteMode.java  Actions.java  Ui.java
    HomeActivity.java  SettingsActivity.java  PickupWidgetProvider.java
    MeshBackdropView.java        柔光背景（离屏位图缓存，120Hz 友好）
  res/                           布局、主题、图标、快捷方式、小组件
scripts/
  build.py                       构建驱动（aapt2 → javac → d8 → zipalign → apksigner）
  check-visuals.py               玻璃材质的像素级验收（无需人眼看图）
docs/                            设计、构建、视觉规范与截图
```

## 添加一个站点

编辑 `app/src/main/assets/sites.json` 即可，字段含义：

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

若新站点用了新的 URL scheme，记得同时在 `AndroidManifest.xml` 的 `<queries>` 里声明，否则 Android 11+ 的包可见性会挡住解析。

## 常见问题

<details>
<summary>英文系统下界面会变英文吗？</summary>

不会。v1.4.1 起已移除英文资源并声明 `android:localeConfig="zh-CN"`，任何系统语言下界面与桌面图标名都是中文。
</details>

<details>
<summary>GitHub 下载的包能和本地构建的包互相覆盖升级吗？</summary>

可以。CI 使用仓库 Secrets 里的固定签名密钥（`KEYSTORE_B64`），与本地 `.keys/` 为同一把钥匙；v1.4.1 起两边证书指纹一致。
</details>

<details>
<summary>会不会偷偷收集我的包裹信息？</summary>

不会，也没有能力：应用只有一个权限都不申请的清单，运行时无任何网络调用，站点口令只走剪贴板。
</details>

<details>
<summary>某个平台打不开了怎么办？</summary>

厂商私有 scheme 随时可能变更。请在设置页点「环境自检」看是哪一级失败，然后提 issue 或直接改 `sites.json` —— 不需要改代码逻辑。
</details>

## 社区支持

- [LINUX DO](https://linux.do)：交流使用经验、反馈问题与建议。
- [Issues](https://github.com/fengye102/open-pickup-launcher/issues)：Bug 与功能请求，请附设备型号、Android 版本与「环境自检」截图。
- [Contributing](CONTRIBUTING.md)：加站点、改文案、提 PR 都欢迎。

## 致谢

- 产品思路参考了同类开源项目 [MashiroJKB/pickupcode](https://github.com/MashiroJKB/pickupcode)（MIT，Kotlin/Compose 路线）。
  本项目**未使用其任何代码**，定位也不同：那边读短信解析取件码，这边零权限做深链发起；借鉴的只有三点设计经验 —— 玻璃背景缓存、收藏置顶、规则分享。
- 图标与界面基于 Android framework 自绘，无第三方素材。

## 许可

[MIT](LICENSE)。可自由使用、修改、分发，保留版权声明即可。
