---
description: Animal Island UI（动森风格）设计体系完整参考，皮肤适配实施的数据源。来源：github.com/guokaigdg/animal-island-ui 的 docs/design-system（CC BY-NC 4.0，仅风格参考）。使用前以本文件为准，无需回看上游。
---

# Animal Island UI 设计体系参考

## 七条设计法则（design-rules.md）

1. **Color**：大地棕文字 + 薄荷青主色 + 羊皮纸底。禁纯黑（#000/#111）、禁冷灰（#fafafa/#f5f5f5）、禁冷蓝。
2. **Radius**：交互元素最小 12px；按钮和输入框 50px pill；卡片 20px；Tooltip 16px。
3. **Depth**：3D 堆叠阴影（`0 Npx 0 0 深色` + hover 抬升/active 按压）**仅限** primary、danger-primary 按钮、Input(shadow=true)、Switch 轨道 inset；default/dashed/text/link 用软阴影 `0 2px 4px rgba(61,52,40,0.06)` / hover `0 3px 10px rgba(61,52,40,0.10)`。
4. **Typography**：Nunito 圆体；正文 500、按钮/标题 600-700、数字与飘带 900、placeholder 400；任何地方不低于 400；禁 monospace（CodeBlock 除外）。
5. **Motion**：0.15-0.35s，`cubic-bezier(0.4, 0, 0.2, 1)`。
6. **Focus**：输入类黄 #FFCC00（阴影色 #E0B800）、Radio #F5C31C、按钮青 #19C8B9。禁蓝。
7. **Forbidden**：直角交互元素、纯黑文字、冷蓝色调、无阴影扁平。

## 核心 token（css-variables.md）

```
primary #19C8B9 / hover #3DD4C6 / active #11A89B / bg #E6F9F6
text #794F27（标题侧栏）/ body #725D42 / secondary #9F927D / muted #8A7B66 / disabled #C4B89E
bg #F8F8F0（主背景）/ content rgb(247,243,223)=#F7F3DF（Modal/Card）/ secondary #F0E8D8 / disabled #F0ECE2 / input #FFFBE7 / input-disabled #ECE8DC
border #C4B89E（input）/ strong #9F927D / hover #A89878
radius sm 12 / base 18 / lg 24 / pill 50
shadow-btn #BDAEA0 / shadow-input #D4C9B4 / shadow-switch-on #5A9E1E
focus-yellow #FFCC00 / dark #E0B800
sidebar-active #B7C6E5 / hover #D6DFF0
success #6FBA2C (active #5A9E1E) / warning #F5C31C (active #DBA90E) / error #E05A5A (active #C94444)
spacing xs4 sm8 md12 lg16 xl24
borders 默认 2px solid、input 2.5px、大 input 3px
letter-spacing 正文 0.01em / 按钮标题 0.02em / 大写标签 1.5px
```

12 品牌色板（Card/Tag 共用）：app-pink #F8A6B2、purple #B77DEE、app-blue #889DF0、app-yellow #F7CD67、app-orange #E59266、app-teal #82D5BB、app-green #8AC68A、app-red #FC736D、lime-green #D1DA49（字 #3D5A1A）、yellow-green #ECDF52（字 #725D42）、brown #9A835A、warm-peach-pink #E18C6F；其余字色 #FFF。soft 变体：app-pink #FCE4EC/#C2185B、purple #F3E5F5/#7B1FA2、app-blue #E6F0FF/#1565C0、app-yellow #FFF8E1/#F9A825、app-orange #FFF3E0/#E65100、app-teal #E0F2F1/#00695C、app-green #E8F5E9/#2E7D32、app-red #FFEBEE/#C62828、lime-green #F1F8E9/#558B2F、yellow-green #F9FBE7/#827717、brown #EFEBE9/#4E342E、warm-peach-pink #FBE9E7/#BF360C。

## 组件像素规范（components/*.md）

### Button
- 尺寸：small 高32/padding 0 16/字号12/圆角12；middle 高45/0 20/14/**50px pill**；large 高48/0 32/16/圆角24。边框均 2px。
- primary（唯一 3D 阴影）：背景/边框 #F8F8F0、文字 #794F27、字重600、字距0.02em、`box-shadow 0 5px 0 0 #BDAEA0`；hover `translateY(-1px)` + 阴影6px；active `translateY(2px)` + 阴影1px；focus ring #19C8B9；disabled opacity 0.5。
- danger-primary：文字 #FFF、阴影 `0 5px 0 0 #C94444`（hover6/active1）。
- default/dashed/text/link：静止软阴影 `0 2px 4px rgba(61,52,40,0.06)`；hover 色/边框变 #19C8B9、阴影 `0 3px 10px rgba(61,52,40,0.10)`、translateY(-1px)；active #11A89B 回落。
- loading 斜条纹：`repeating-linear-gradient(-45deg,#0EC4B6 0 10px,#01B0A7 10px 20px)` 1s 滚动。
- Modal 内按钮：普通高40/0 24/18px/边框 `2px rgba(114,93,66,0.3)`/圆角≈pill，hover 边框 `rgba(114,93,66,0.6)`+背景 `rgba(114,93,66,0.08)`；确认钮游戏黄 #FFCC00+棕字，hover 透明度0.85；footer gap 12。

### Card
- 默认：20px 圆角、#F7F3DF、padding 16 24、文字 #725D42/500、**无 box-shadow**、hover 仅 `translateY(-2px)`（hoverable 时）、transition 0.3s。
- dashed：边框 `2px dashed #E8DCC8`、背景 #FAF8F2、hover 只变边框色 #D4C4A8 无位移。
- pattern 波点（纯 CSS）：两层错位 radial 点（1.5px 点 28px 网格 + 1px 点 14px 网格错位 7px）叠 12 色浅底 + 1.5px 同色边框。例 app-pink：`radial-gradient(circle,rgba(248,166,178,.18) 1.5px,transparent 1.5px) 0 0/28px 28px, radial-gradient(circle,rgba(255,200,210,.12) 1px,transparent 1px) 7px 7px/14px 14px, #FDE4E8`。
- Table 外壳（PasswordCard 列表参考）：#F7F3DF、20px、padding 6、行分隔 `1px dashed rgb(240,232,216)` 6/6、斑马纹 `rgba(248,248,240,0.6)`、行 hover 青斜条纹 `repeating-linear-gradient(-45deg,rgba(25,200,185,.6) 0 10px,rgba(14,196,182,.6) 10px 20px)` + `clip-path inset(0 round 30px)` + 文字 #3D2E1E。

### Input（含 Search 类）
- 尺寸：small 高32/0 14/12/圆角40；middle 高40/0 18/14/**50**；large 高48/0 22/16/50。
- **无边框**、背景 #FFFBE7、文字 #8A7B66/500/字距0.01em；placeholder #C4B89E/400。
- shadow prop 默认 false；显式开启：middle `0 3px 0 0 #D4C9B4`（small 2 / large 4）；hover 阴影色 #C4B89E。
- focus：`0 3px 0 0 #E0B800` + `0 0 0 3px rgba(255,204,0,0.15)` 金晕（始终渲染，不受 shadow prop 控制）；error 阴影 #C94444；warning #DBA90E；disabled 背景 #ECE8DC 无阴影 opacity .6。
- 清除钮 20×20 圆 #C4B89E/13px/700，hover #725D42+`rgba(114,93,66,0.1)`。
- Select 触发器（带边框风格）：边框 `2px #E8DCC8`、12px 圆角、背景 #FFF、hover 边框 #D4C4A8+背景 #FFFDF7；面板 #FFFCEF、`1.5px #C4B89E`、12px、阴影 `0 6px 18px rgba(61,52,40,0.12)`、选项激活 #E6F9F6/#19C8B9。

### Switch
- 轨道：52×28（small 38×20）、边框 `2.5px #C4B89E`、50px、OFF 背景 #D4C9B4、`inset 0 2px 4px rgba(114,93,66,0.15)`。
- 手柄：21×21（small 14）、#F7F3DF、`2.5px #C4B89E`、圆形、无外阴影、top 50% translateY(-50%)、left 2px（ON: `calc(100%-24px)`，small 1/`calc(100%-16px)`）。
- ON：轨道 #86D67A、边框 #6FBA2C、inset 阴影 `rgba(90,158,30,0.2)`；手柄边框 #6FBA2C。
- focus ring #FFCC00；disabled opacity .5；内嵌字 11px/700/#FFF（small 9px）。

### Modal / Dialog
- 遮罩 `rgba(0,0,0,0.35)` fade-in 0.25s；容器 zoom-in 0.3s（opacity 0 + scale(0.92) → 1）；内容 #F7F3DF、文字 `rgb(128,115,89)`、padding 48 48 32 48。
- **SVG blob clip-path**（clipPathUnits=objectBoundingBox，归一化 path）：
```
M0.501,0.005 L0.501,0.005 L0.523,0.005 L0.549,0.006 C0.704,0.01,0.796,0.017,0.825,0.027 L0.827,0.028 C0.872,0.045,0.939,0.044,0.978,0.17 C1,0.254,1,0.365,0.99,0.505 L0.988,0.513 C0.979,0.558,0.971,0.598,0.965,0.633 C0.956,0.689,0.979,0.77,0.964,0.865 C0.953,0.928,0.921,0.966,0.869,0.979 C0.821,0.986,0.773,0.992,0.726,0.995 L0.712,0.996 L0.694,0.997 C0.648,1,0.586,1,0.507,1 L0.501,1 L0.464,1 C0.385,1,0.325,0.998,0.283,0.995 C0.234,0.992,0.184,0.987,0.133,0.979 C0.081,0.966,0.05,0.928,0.039,0.865 C0.023,0.77,0.047,0.689,0.037,0.633 C0.031,0.595,0.023,0.552,0.013,0.505 C-0.006,0.365,-0.002,0.254,0.024,0.17 C0.064,0.045,0.13,0.045,0.174,0.028 L0.175,0.028 C0.204,0.017,0.303,0.009,0.474,0.005 L0.501,0.005
```
- 标题 28px/700/`rgba(114,93,66,1)`/padding-bottom 15；正文 20px/600/1.6/#8A7B66/padding-bottom 20；关闭钮 32×32 圆 22px `rgba(114,93,66,0.6)`，hover `rgba(114,93,66,0.1)` 背景。

### Drawer（供侧滑面板参考）
遮罩 `rgba(0,0,0,0.18)`；面板 #F7F3DF、right 向 `20px 0 0 20px` 圆角、阴影 `-12px 0 32px rgba(61,52,40,0.18)`、0.3s 标准缓动；背景下沉 `translateY(24px) scale(0.96)` + `brightness(0.85) saturate(0.9)`。

### Toast / Notification
- 单卡 384px 宽、padding 14 16、#F7F3DF、`2px` 类型色边框、18px 圆角、阴影 `0 6px 18px rgba(61,52,40,0.14)`。
- 类型：success 边框 #6FBA2C/阴影 `rgba(111,186,44,0.18)`/图标底 #E9F6D4 字 #5A9E1E；info #19C8B9/`rgba(25,200,185,0.18)`/#E6F9F6/#11A89B；warning #F5C31C/`rgba(245,195,28,0.20)`/#FDF3C4/#B88A06；error #E05A5A/`rgba(224,90,90,0.18)`/#FBE0E0/#C94444。
- 图标圆 32、title 15/700/#794F27、desc 13/500/1.55/#8A7B66、关闭钮 22 圆。
- 进出场 0.25s 标准缓动，top 组 translateY(-16px) 滑入、bottom 组 +16px 升起。

### Tag
- pill 999px、字重600、边框 1.5px；small 高24/0 10/12、medium 高32/0 12/14、large 高40/0 16/16。
- 4 变体：solid（饱和底+白字+同色边框）/outlined/dashed（透明底+彩色字边框）/soft（粉彩底+深字无边框）。
- 可点击 hover `translateY(-1px)` + `0 2px 6px rgba(61,52,40,0.12)`。

### Tabs（CategoryTabs 参考）
- 外容器 #F7F3DF、20px、`2px #9F927D`；tab 列表 gap4 padding12、`rgba(255,255,255,0.6)`、底线 `2px #C4B89E`。
- tab 项 padding 6 14、pill、14px/500/#8A7B66；hover `rgba(25,200,185,0.1)`/#725D42；active `#0CC0B5` + `#FFF9E3` 字/600（可选阴影 `0 3px 0 0 #D4C9B4`）。
- 内容区 padding24、fadeIn 0.25s（translateY 4px→0）；叶子装饰右上角 `leafWiggle 2s infinite`（0/100% 0deg、25% -10deg、75% 10deg）。

### Progress（StrengthBar 参考）
- 轨道 #F8F8F0、`2px #E8DCC8`、inset `0 2px 4px rgba(114,93,66,0.08)`、999px pill；高 small12/middle20/large28。
- 填充 #0EC4B6 斜条纹 `repeating-linear-gradient(-45deg,#0EC4B6 0 10px,#01B0A7 10px 20px)` 1s 滚动；宽度过渡 0.6s 标准缓动。
- 内嵌白字 11px/800 + `text-shadow 0 1px 1px rgba(0,0,0,0.15)`；<18% 时标签移出。

### Collapse（SettingsSection 参考）
外卡 18px 圆角 `2px #9F927D`；问题栏 padding 16 24 gap12；图标圆 28×28 #19C8B9 白字，展开 rotate(180deg)；展开动画 grid-rows 0fr→1fr 0.3s 标准缓动；问题 16/600；答案 14/1.7。

### 动效总表
- 通用 `all 0.25s cubic-bezier(0.4,0,0.2,1)`；fast 0.15s（清除钮等）；卡片 0.3s；入场 zoom-in（scale .92→1 + fade）、fade-in、fade-up（translateY 8px→0）。
- hover：按钮/输入 -1px、卡片 -2px；active：按钮 +2px（下沉）。
- 图标 bounce：scale 1→1.2 rotate -5deg→1.1 rotate -4deg（0.3s forwards）。
- 骨架屏 shimmer 1.6s；数字翻牌 0.35s。

## 与本应用组件映射（适配要点）

| 本应用组件 | 动森规范 |
|---|---|
| AppButton(PRIMARY) | 45 高 pill、#F8F8F0 底 #794F27 字 600、3D 阴影 #BDAEA0 5dp（hover6/active1 + translateY2dp） |
| AppButton(DANGER) | 同上但阴影 #C94444、白字 |
| AppButton(SECONDARY/GHOST) | 软阴影 rgba(61,52,40,0.06)、hover 青边框 -1px |
| PasswordCard | 20dp 圆角 #F7F3DF 无阴影、hover -2px；可选 pattern 波点 |
| SearchBar/PlatformTextField | #FFFBE7 无边框 pill、focus 金底刃 #E0B800 3dp + 金晕、error 红底刃 |
| AppToggle | 52×28 2.5dp 边框 pill；OFF #D4C9B4 → ON #86D67A/#6FBA2C；手柄扁平圆 2.5dp 边框 |
| ConfirmDialog/PasswordEditModal | blob 形状 + rgba(0,0,0,0.35) 遮罩 + zoom-in 0.3s；确认钮 #FFCC00 |
| Toast | 18dp 圆角 + 2dp 类型色边框 + 0.25s 滑入 |
| CategoryTabs | active #0CC0B5 pill + #FFF9E3 字；可选叶摆 |
| StrengthBar | pill 轨道 + -45° 斜条纹滚动 |
| SettingsSection | Collapse 风：18dp 圆角 2dp #9F927D 边框 |
| BottomNav/Sidebar | 侧栏选中 #B7C6E5 / hover #D6DFF0 |
| FAB | 圆形、drop-shadow、hover scale(1.08)、0.3s |

## Compose 落地换算备忘

- `cubic-bezier(0.4,0,0.2,1)` → `CubicBezierEasing(0.4f, 0f, 0.2f, 1f)`；0.25s→250ms。
- CSS `0 5px 0 0 #BDAEA0` → drawBehind 底部偏移 5dp 实色圆角块 + 按压 translationY 2dp + 阴影高度 5→1dp。
- blob clip-path → 自定义 `Shape`，归一化贝塞尔按 size 缩放（Path.cubicTo）。
- 波点纹理 → `Brush.radialGradient` 或 drawBehind 双层错位循环点阵。
- 字体：Nunito 打包（Google Fonts OFL），中文 expect/actual 平台字体回退链。
- CSS px → Compose dp（web 45px 按钮高 ≈ 40-45dp，微调即可）。
