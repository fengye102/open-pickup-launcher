# Changelog

## 1.2.0

视觉重做：Liquid Glass。

- 新增 `MeshBackdropView`：4 团径向渐变柔光背景，26 秒缓慢漂移，零位图零权限
- 玻璃材质四层：磨砂体 + 斜向折射带 + 1dp 镜面顶边 + 圆角 26dp
- 站点徽章改为彩色玻璃球（三段渐变 + 顶部白雾 + 1dp 高光描边）
- 按压反馈 `Ui.liquidPress()`：0.97 缩放 110ms 下压、240ms 回弹
- 首页大标题排版、分组标签带站点计数、玻璃胶囊按钮
- 亮/暗双主题独立 token；暗色背景 luma 从 114 降到 69
- 横屏/平板阅读列：`Ui.applyReadingColumn()` 限制 560dp 并居中
- 图标重制：绿渐变 squircle + 白色玻璃包裹字形 + 顶部高光弧，附 Android 13 单色图标
- 小组件玻璃底板、快捷方式图标同步更新
- 新增 `scripts/check-visuals.py`：无眼像素验收（lift / sheen / saturation / std）
- 构建脚本：debug keystore 固定到 `.keys/`，避免每次构建签名变化

## 1.1.0

- 站点目录数据化（`assets/sites.json`），内置 8 个站点、2 个分组
- 三级降级路由：深链 → 宿主 App → 浏览器，逐级带包名限定与日志
- 三种打开策略：自动 / 仅深链 / 仅浏览器
- 长按条目手动选择深链或浏览器目标
- 「环境自检」：App 安装状态、可解析深链数、网页兜底情况
- 静态快捷方式 ×3、桌面小组件
- 自动化入口 `io.github.openpickup.action.OPEN` + `site` extra（白名单校验）
- 零权限、无网络、零三方依赖；`scripts/build.py` 无需 Gradle 即可构建
