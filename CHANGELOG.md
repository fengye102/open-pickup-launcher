# Changelog

## 1.5.1

- **新增外观设置**：主题（跟随系统 / 浅色 / 深色）与背景（柔光 / 纯色）可在设置页切换，用 `attachBaseContext` 重写 `uiMode`，无需 AndroidX
- **重做背景**：四团高饱和光斑改为「竖向浅渐变 + 三团极淡色场 + 角部暗角」，另提供无装饰的纯色模式
- **重做图标**：绿渐变底 + 白色包裹 + 绿色胶带十字 + 顶部高光与落影，附描边式单色主题图标
- **分组修正**：京东、小红书从「取件码」移到「待取快递」
- **去重**：京东原有两条指向同一订单列表的深链，已合并为一条

## 1.4.1

- **修复英文系统下界面变英文**：把 `values-en` 移出打包（留档到 `docs/i18n/strings-en.xml`），
  并声明 `android:localeConfig` 仅 `zh-CN`，现在任何系统语言下界面与图标名都是「校园取件助手」
- 实测：系统语言 + 应用语言双强制 en-US 时，界面英文串为 0

## 1.3.1

CI 上线。

- `.github/workflows/build.yml`：push / PR 构建 + 签名校验 + 上传 artifact；`v*` tag 额外自动创建 Release 并挂 APK
- 可用 `KEYSTORE_B64` secret 固定签名密钥，保证覆盖升级不换签
- `.github/workflows/smoke.yml`：手动触发的模拟器冒烟（渲染断言 + 自动化入口断言 + 玻璃材质像素验收），best-effort 不拦发版
- README 增加徽章与发版手册

## 1.3.0

参考同类开源项目（[MashiroJKB/pickupcode](https://github.com/MashiroJKB/pickupcode)）的产品思路，补了三个实用能力。
**未使用对方任何代码**：那边是 Kotlin/Compose + 短信解析（需 READ_SMS），这边仍是零权限的深链发起器。

- **收藏置顶**：长按条目 → 收藏，置顶到分组最前并显示 ★，持久化到 SharedPreferences
- **长按菜单**：收藏 / 选择目标… / 复制链接（剪贴板，无权限）
- **站点口令**：设置页可把站点目录导出成一段 `OPC1:<crc32>:<base64>` 口令复制到剪贴板，同学粘贴即可导入；纯文本、不上传、不联网，导入项覆盖同 id 站点
- **背景性能**：柔光网格改为离屏位图缓存（半分辨率）+ 15 fps 节流 + 漂移只平移位图，不再每帧重画 4 个径向渐变 —— 120 Hz 屏上省电明显
- **小组件**：从 4 个槽位扩到 8 个（2×4）
- **版本号**改为构建期生成（`scripts/build.py` 写出 `AboutInfo.java`），不再硬编码
- **修复**：无收藏时点击收藏会崩（`Collections.emptySet()` 不可变 → 改为返回可变副本）

## 1.2.0

视觉重做：Liquid Glass。

- 新增 `MeshBackdropView`：4 团径向渐变柔光背景，缓慢漂移，零位图零权限
- 玻璃材质四层：磨砂体 + 斜向折射带 + 1dp 镜面顶边 + 圆角 26dp
- 站点徽章改为彩色玻璃球（三段渐变 + 顶部白雾 + 1dp 高光描边）
- 按压反馈：0.97 缩放 110ms 下压、240ms 回弹
- 首页大标题排版、分组标签带站点计数、玻璃胶囊按钮
- 亮/暗双主题独立 token；暗色背景 luma 从 114 降到 69
- 横屏/平板阅读列：内容最宽 560dp 并居中
- 图标重制：绿渐变 squircle + 白色玻璃包裹字形 + 顶部高光弧，附 Android 13 单色图标
- 小组件玻璃底板、快捷方式图标同步更新
- 新增 `scripts/check-visuals.py`：无眼像素验收（lift / sheen / saturation / std）
- 构建脚本：debug keystore 固定到 `.keys/`，避免每次构建签名变化

## 1.1.0

- 站点目录数据化（`assets/sites.json`），内置 8 个站点、2 个分组
- 三级降级路由：深链 → 宿主 App → 浏览器
- 三种打开策略：自动 / 仅深链 / 仅浏览器
- 「环境自检」、静态快捷方式、桌面小组件
- 自动化入口 `io.github.openpickup.action.OPEN` + `site` extra（白名单校验）
- 零权限、无网络、零三方依赖；`scripts/build.py` 无需 Gradle 即可构建
