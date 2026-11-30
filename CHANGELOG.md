# Changelog

## 1.0.0

首个版本。

- 站点目录数据化（`assets/sites.json`），内置 8 个站点、2 个分组
- 三级降级路由：深链 → 宿主 App → 浏览器，逐级带包名限定与日志
- 三种打开策略：自动 / 仅深链 / 仅浏览器（SharedPreferences 持久化）
- 长按条目手动选择深链或浏览器目标
- 「环境自检」：列出每站点 App 安装状态、可解析深链数、网页兜底情况
- 静态快捷方式 ×3、桌面小组件（前 4 个取件码站点）
- 自动化入口 `io.github.openpickup.action.OPEN` + `site` extra（白名单校验）
- 零权限、无网络、零三方依赖；`scripts/build.py` 无需 Gradle 即可构建
