# 架构设计

## 目标

把「打开某个 App 的某个页面」这件事，做成**一次可解释的意图解析**：每一层降级都有日志、都能被自检报告验证，
并且站点数据与代码解耦——运营层面的变化（换深链、加平台）不需要改 Java。

## 分层

```
sites.json  ──►  SiteCatalog  ──►  Site(值对象)
                                     │
                     HomeActivity ───┼───► Router ──► 深链 / App / 浏览器
                     Widget        ──┘        │
                                    Prefs(RouteMode)
```

| 组件 | 职责 | 不做什么 |
| --- | --- | --- |
| `Site` | 不可变值对象：id、分组、展示文案、宿主包名、深链列表、网页兜底 | 不做解析、不做 IO |
| `SiteCatalog` | 读 `assets/sites.json`，逐条校验，坏数据跳过并告警，内置 fallback | 不写文件、不缓存到磁盘 |
| `Router` | 意图解析与降级的唯一实现，返回 `Result(Outcome, target)` | 不碰 UI、不弹窗（Toast 由 Activity 决定） |
| `Prefs` | 一个设置：`RouteMode` | 不做迁移逻辑 |
| `HomeActivity` | 渲染分组列表、长按选目标、环境自检、处理自动化 intent | 不直接调 `startActivity` 打开站点（统一走 Router） |
| `PickupWidgetProvider` | 小组件：前 4 个「取件码」站点一键直达 | 不做数据加载之外的逻辑 |

## 路由算法

```
open(site, mode):
  if mode != BROWSER_ONLY:
    for link in site.deepLinks:            # 顺序即优先级
      if resolveActivity(VIEW link, package=site.package):
        startActivity(); return DEEP_LINK
    if mode == AUTO and site.openAppOnDeepLinkMiss:
      if launchIntent(site.package) exists:
        startActivity(); return APP
    if mode == DEEP_LINK_ONLY: return NOTHING
  if site.web:
    try VIEW web with package scope        # 宿主 App 内浏览器优先
    try VIEW web without scope             # 任意浏览器
    return BROWSER
  return NOTHING
```

关键点：**先解析再启动**。`resolveActivity` 为 null 就不 `startActivity`，从而避免 `ActivityNotFoundException`，
也让「环境自检」能够在不产生副作用的情况下预测真实行为。

## 为什么不用 AndroidX / Kotlin

- APK 体积：整包 < 40 KB，便于审计；
- 构建：只用 JDK + SDK 自带工具即可复现，CI 不需要下载 Gradle 与依赖；
- 供应链：零三方依赖 = 零依赖风险，`sites.json` 是唯一的外部输入。

## exported 组件的取舍

`HomeActivity` 需要 `exported=true` 才能被 `adb`/Tasker/快捷方式以显式 intent 拉起（快捷方式 `<extra>` 也依赖它）。
加固手段：

1. `Actions.siteIdOf` 只认固定 action，其它 action 一律当普通启动；
2. 站点 id 必须命中 `SiteCatalog` 白名单，未命中只记日志 + Toast，不执行任何跳转；
3. 深链 URI 全部来自 `sites.json`，用户输入无法注入 scheme。

## 可测试性

- `Router` 无静态状态、返回值自带结果，便于 JVM 单测（mock `Context`）；
- `SiteCatalog.parseQuietly` 可脱离 Android 直接对 JSON 字符串单测；
- 「环境自检」把路由决策可视化，等价于一次真机集成测试。

## 玻璃背景的性能取舍

径向渐变每帧重新着色在 120 Hz 屏上是纯浪费：`MeshBackdropView` 在 `onSizeChanged` 时把
4 团柔光一次性光栅化进半分辨率位图，动画阶段只做 bitmap 平移（1.18× 出血避免露边），
并把回调节流到 ~15 fps。代价是启动时一次 `drawBitmap` 开销，收益是每帧只有一次贴图。
