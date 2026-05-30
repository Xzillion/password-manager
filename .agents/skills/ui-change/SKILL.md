---
name: ui-change
description: 修改 Compose 页面、组件、主题、导航、弹窗、输入框、列表或响应式布局时使用
---

# UI 与交互改动技能

修改 Compose 页面、组件、主题、导航、弹窗、输入框、列表或响应式布局时使用本 skill。

## 必读

- `.agents/rules/ui-compose.md`
- `.agents/rules/kmp-architecture.md`
- 涉及平台输入/安全区时读取 `.agents/rules/platform-compatibility.md`

## 工作步骤

1. 页面编排留在 `presentation/screens/**`，可复用控件沉到 `presentation/components/**`。
2. 视觉 token 统一走 `presentation/theme/**`，避免页面内散落颜色和尺寸。
3. 检查 Android、iOS、Desktop 的窗口尺寸、输入法、安全区和底部导航。
4. 错误、复制、保存、删除、导出等状态要有明确反馈。
5. 与 `TEST_CASES.md` 对照受影响流程。

## 验证

- 必做：`./gradlew :composeApp:compileKotlinMetadata`
- 建议：受影响平台编译；可见 UI 在模拟器或 Desktop 运行检查。
