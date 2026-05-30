---
template: plan
description: 修复 Android 截屏保护不生效计划
---

# 计划：修复 Android 截屏保护

状态：DONE
日期：2026-05-30

## 目标

- 修复 Android 模拟器在密码库页面仍能截图的问题。
- 确保 `FLAG_SECURE` 绑定到当前真实 Activity window。
- 保持截屏保护只覆盖密码库页面，不扩大到设置、生成工具和分类管理页面。

## 非目标

- 不新增密码数据存储或加密逻辑变更。
- 不实现 iOS/Desktop 截屏保护能力。
- 不调整密码库 UI 交互。

## 影响范围

- Common: 如有必要，仅保持页面级开关逻辑。
- Android: 修复 `ScreenCaptureProtection` 获取 Activity/window 的生命周期问题。
- iOS: 不变，仍为当前降级实现。
- Desktop: 不变，仍为当前降级实现。
- 数据/安全: 不接触持久化数据；修复敏感页面系统截图泄露。

## 文件清单

- `composeApp/src/androidMain/kotlin/com/passwordmanager/platform/ScreenCaptureProtection.kt`
- `composeApp/src/androidMain/kotlin/com/passwordmanager/MainActivity.kt`
- `composeApp/src/androidInstrumentedTest/kotlin/com/passwordmanager/AndroidFeatureFlowTest.kt`
- `composeApp/src/commonMain/kotlin/com/passwordmanager/presentation/navigation/NavHost.kt`

## 风险点

- 多平台兼容: Android 专属修复不能泄漏到 commonMain。
- 敏感数据: 验证截图结果不能输出真实密码。
- 数据兼容: 无数据库和模型变更。
- 回滚: 恢复 Android `ScreenCaptureProtection` 实现即可。

## 验证计划

- `./gradlew :composeApp:assembleDebug`
- `./gradlew :composeApp:compileKotlinIosSimulatorArm64`
- `./gradlew :composeApp:compileKotlinDesktop`
- Android 模拟器进入密码库后用 `adb exec-out screencap -p` 验证截图受保护。
- `git diff --check`

## 过程更新

- 用户反馈：模拟器截图仍能截取，当前保护未真实生效。
- 已定位 Android `ScreenCaptureProtection` 依赖 Koin `Context` 转 `Activity` 不可靠，可能没有作用到真实 window。
- 已改为 `MainActivity` 显式绑定当前 Activity，`ScreenCaptureProtection` 从弱引用获取前台 window。
- 已新增 Android 仪器测试断言密码库 tab 的 `FLAG_SECURE` 开启、设置 tab 关闭。
- `./gradlew :composeApp:assembleDebug` 通过。
- `./gradlew :composeApp:connectedDebugAndroidTest` 通过，3 个 Android 用例均通过。
- 密码库页 `adb exec-out screencap` 结果为黑屏，切到设置页后截图可见。
- `./gradlew :composeApp:compileKotlinIosSimulatorArm64`、`./gradlew :composeApp:compileKotlinDesktop` 和 `git diff --check` 通过。
