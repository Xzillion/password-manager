---
paths:
  - "composeApp/src/commonMain/kotlin/com/passwordmanager/presentation/**"
  - "composeApp/src/androidMain/kotlin/com/passwordmanager/presentation/**"
  - "composeApp/src/desktopMain/kotlin/com/passwordmanager/presentation/**"
  - "composeApp/src/iosMain/kotlin/com/passwordmanager/presentation/**"
---

# Compose UI 规则

## 组件边界

- 页面级状态和流程编排放在 `presentation/screens/**`。
- 可复用控件放在 `presentation/components/**`。
- 颜色、尺寸、主题 token 放在 `presentation/theme/**`。
- 复杂业务判断优先抽到 use case 或 helper，不要堆在 Composable 内。

## 多平台体验

- UI 默认写在 `commonMain`，只在输入法、安全区、系统控件等真实差异处平台化。
- Android、iOS、Desktop 都要考虑窗口尺寸、键盘遮挡、状态栏和底部安全区。
- 固定格式控件要有稳定尺寸，避免 hover、错误文案或动态内容导致布局跳动。
- 文案应短而明确；错误状态不能展示 `null` 或原始异常。

## 交互规则

- 密码明文显示、复制、导出、销毁等操作必须有明确用户反馈。
- 危险操作需要确认流程，不能通过单次误触直接执行。
- 搜索、分类、编辑弹窗和底部导航修改后，回看 `TEST_CASES.md` 中对应流程。
