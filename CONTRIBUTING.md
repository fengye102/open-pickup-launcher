# 参与贡献

## 最常见的贡献：加/改一个站点

只改 `app/src/main/assets/sites.json`：

1. 追加一个对象（字段说明见 README）；
2. 若引入新的 URL scheme，同时在 `AndroidManifest.xml` 的 `<queries>` 里声明；
3. `python3 scripts/build.py` 构建；
4. 在真机/模拟器上点「环境自检」，确认 `DeepLink` 计数 > 0；
5. 提交 PR，附上自检截图或 `adb logcat -s OpenPickup` 日志。

## 代码贡献

- 保持零权限、零网络依赖：不要引入需要新权限的 API；
- 不引入 AndroidX / Kotlin / 三方库（体积与可审计性），除非有充分理由并在 PR 里说明；
- 所有「打开某处」的逻辑必须经过 `Router`，不要在 Activity 里直接 `startActivity`；
- `Router` 的每个分支都要有日志（tag `OpenPickup`），便于线上排障；
- 中文文案放 `res/values/strings.xml`，英文放 `res/values-en/strings.xml`，不要硬编码。

## 提 issue

请附：设备型号 / Android 版本、目标站点 id、`adb logcat -s OpenPickup` 输出、以及「环境自检」截图。

## 免责

本站只做**跳转**，不解析、不抓取、不存储任何账户或包裹数据；深链属于各厂商私有接口，可能随时失效。
