---
description: 项目验证命令和测试策略
---

# 验证说明

验证命令以 Gradle task 和本机平台能力为准。

## 常用命令

- 通用测试：`./gradlew :composeApp:allTests`
- 通用 JVM 相关测试：`./gradlew :composeApp:desktopTest`
- Android 编译：`./gradlew :composeApp:assembleDebug`
- Android 仪器测试：`./gradlew :composeApp:connectedDebugAndroidTest`
- iOS Simulator framework 编译：`./gradlew :composeApp:compileKotlinIosSimulatorArm64`
- iOS Simulator framework 链接：`./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`
- Desktop 编译：`./gradlew :composeApp:compileKotlinDesktop`
- Desktop 运行：`./gradlew :composeApp:run`
- SQLDelight 生成/校验相关：优先使用受影响 Gradle task，通常由编译或测试触发。

## 验证矩阵

| 改动类型 | 必做 | 建议 |
| --- | --- | --- |
| 纯文档或 `.agents/**` | `git diff --check` | 无 |
| commonMain 业务逻辑 | `./gradlew :composeApp:allTests` | 受影响平台编译 |
| Compose UI/交互 | `./gradlew :composeApp:compileKotlinMetadata` | Android、iOS、Desktop 至少覆盖受影响平台 |
| Android 平台实现 | `./gradlew :composeApp:assembleDebug` | `connectedDebugAndroidTest` |
| iOS 平台实现 | `./gradlew :composeApp:compileKotlinIosSimulatorArm64` | `linkDebugFrameworkIosSimulatorArm64` |
| Desktop 平台实现 | `./gradlew :composeApp:compileKotlinDesktop` | `:composeApp:run` |
| SQLDelight schema/DAO | `./gradlew :composeApp:allTests` | Android/iOS/Desktop 编译 |
| 认证/加密/备份恢复 | `./gradlew :composeApp:allTests` | 按影响面补平台编译和手测 |
| 跨平台重构 | `./gradlew :composeApp:allTests` | Android、iOS、Desktop 编译 |

## 测试策略

- 新增 use case、修复业务 Bug、改动加密/认证/数据映射时，应新增或更新测试。
- 可测试规则优先放到 `commonTest`，避免只在平台层手测。
- UI 变更需要结合 `TEST_CASES.md` 检查关键流程和安全区表现。
- 复制、备份、KeyStore、Keychain、生物识别等平台能力要说明未覆盖的平台风险。
- 如果本机环境阻塞某个平台验证，最终汇报必须写明命令、失败原因和替代验证。
