---
name: platform-capability-change
description: 修改 KeyStore、Keychain、生物识别、剪贴板、文件系统、截屏保护、键盘或安全区时使用
---

# 平台能力改动技能

修改 KeyStore/Keychain/JCEKS、生物识别、剪贴板、文件系统、截屏保护、键盘或安全区时使用本 skill。

## 必读

- `.agents/rules/platform-compatibility.md`
- `.agents/rules/kmp-architecture.md`
- `.agents/rules/security-data.md`

## 工作步骤

1. 先确认 common facade、接口或 expect 声明是否已经存在。
2. 优先扩展既有 platform API，避免每个平台发散出不同业务语义。
3. 为不可用平台定义明确降级结果和用户可见反馈。
4. 检查 DI 或工厂创建路径，确保 Android、iOS、Desktop 都能装配。
5. 对 iOS/Native 避免 JVM-only API；对 Desktop 避免 Android API。

## 验证

- Android：`./gradlew :composeApp:assembleDebug`
- iOS：`./gradlew :composeApp:compileKotlinIosSimulatorArm64`
- Desktop：`./gradlew :composeApp:compileKotlinDesktop`
- 无法覆盖的平台必须在交付中写明原因和风险。
