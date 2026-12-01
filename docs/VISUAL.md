# 视觉规范：Liquid Glass

目标是 iOS 26 那种「液态玻璃」：**能透过材质看见背景的颜色**，边缘有镜面高光，按下时有液体的回弹。
纯 framework 实现，不引入任何 blur 库，也没有额外权限。

## 四层结构

```
┌─────────────────────────────────────┐
│ ① 网格柔光背景  MeshBackdropView      │  4 团径向渐变，26s 缓慢漂移
│ ② 磨砂玻璃体    glass_fill_top→bottom │  白 55% → 8%，透出①的颜色
│ ③ 斜向折射      angle=315 白光带      │  模拟玻璃弯曲光线的那道亮带
│ ④ 镜面顶边      glass_specular        │  1dp 高光条，玻璃顶缘的强反光
└─────────────────────────────────────┘
```

## 设计 token

| token | 亮色 | 暗色 | 用途 |
| --- | --- | --- | --- |
| `mesh_base` | `#E8F0EA` | `#07090A` | 背景底色 |
| `mesh_blob_1..4` | 薄荷/天蓝/蜜桃/丁香，α 0.40–0.55 | 同色系，α 0.10 | 柔光团 |
| `glass_fill_top` | `#8CFFFFFF` | `#30FFFFFF` | 卡片顶部 |
| `glass_fill_bottom` | `#14FFFFFF` | `#14FFFFFF` | 卡片底部（更透） |
| `glass_stroke` | `#B8FFFFFF` | `#4DFFFFFF` | 1dp 边缘 |
| `glass_specular` | `#FFFFFFFF` | `#8CFFFFFF` | 顶部高光 |
| `accent` | `#2B62D9` | `#6FA8FF` | 强调色（与图标同色系） |

## 交互

- **按压回弹**：`Ui.liquidPress()`，按下 0.972 缩放 110ms，松开 240ms 弹回；
- **水波纹**：`ripple_card.xml` / `ripple_pill.xml`，用 mask 保持 26dp 圆角；
- **栅格**：`Ui.applyReadingColumn()`，内容列最宽 560dp，平板/横屏自动居中。

## 为什么不用 RenderEffect 模糊

`RenderEffect.createBlurEffect` 需要 API 31+，且只能模糊自己的绘制内容；本项目背景是矢量渐变，模糊没有增益却增加兼容分支。
真玻璃感来自**透光 + 高光 + 边缘**三件事，而不是模糊半径。整套材质在 API 26 上表现一致。

## 无眼验收：像素指标

CI 里没有眼睛，`scripts/check-visuals.py` 用材质本身的物理特征做断言：

```bash
adb exec-out screencap -p > shot.png
python3 scripts/check-visuals.py shot.png          # 亮色
python3 scripts/check-visuals.py shot.png --dark   # 暗色
```

| 指标 | 含义 | 期望 |
| --- | --- | --- |
| `lift` | 卡片亮度 − 背景亮度 | 亮 > 6，暗 > 0（玻璃要比背景亮一档） |
| `sheen` | 卡片顶部 − 底部 | > 0（镜面渐变存在） |
| `backdrop sat` | 背景饱和度 | > 0.05（柔光团有效，不是死白） |
| `screen std` | 整屏亮度标准差 | > 3（不是一片平色） |
| `dark backdrop luma` | 暗色背景亮度 | < 110（够黑） |

当前实测：亮色 lift **+19.4**、暗色 lift **+7.6**、暗色背景 luma **69**。
