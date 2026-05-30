---
paths:
  - "composeApp/src/androidMain/**"
  - "composeApp/src/iosMain/**"
  - "composeApp/src/desktopMain/**"
  - "iosApp/**"
---

# 平台兼容规则

## Android

- Android 专属能力放在 `androidMain`，避免泄漏到 `commonMain`。
- 涉及 Activity、Biometric、Clipboard、FLAG_SECURE、文件访问时检查生命周期和权限。
- Android 改动至少尝试 `./gradlew :composeApp:assembleDebug`。

## iOS

- iOS 专属能力放在 `iosMain` 或 `iosApp`，避免使用 JVM-only API。
- 涉及 Keychain、LocalAuthentication、文件沙盒、状态栏和键盘时检查模拟器表现。
- iOS KMP 改动至少尝试 `compileKotlinIosSimulatorArm64` 或 framework 链接。

## Desktop

- Desktop 专属能力放在 `desktopMain`。
- 涉及本地文件、JCEKS、剪贴板、窗口尺寸和系统菜单时检查跨 OS 默认行为。
- Desktop 改动至少尝试 `compileKotlinDesktop`；运行失败时区分环境权限和应用崩溃。

## 共同要求

- 修复某个平台问题时，必须说明其他平台是否受影响。
- 新增 expect/actual 后，所有目标都要有 actual 或明确的不可用实现。
- 平台不可用能力要返回可解释结果，不要静默 no-op。
