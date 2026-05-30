---
description: 项目目录和模块参考快照
---

# 项目地图

该文件是参考快照，使用前应回看实际代码确认。

## 根目录

- `composeApp/`：KMP 主应用模块。
- `iosApp/`：iOS Swift 宿主工程。
- `gradle/libs.versions.toml`：依赖版本目录。
- `README.md`：项目介绍、架构和构建说明。
- `TEST_CASES.md`：关键人工回归用例。
- `DESIGN.md`：设计说明。

## composeApp

- `src/commonMain/kotlin/com/passwordmanager/domain/**`：领域模型、仓库接口和 use case。
- `src/commonMain/kotlin/com/passwordmanager/data/**`：仓库实现和本地数据访问。
- `src/commonMain/kotlin/com/passwordmanager/di/**`：Koin module。
- `src/commonMain/kotlin/com/passwordmanager/presentation/**`：Compose UI、导航和主题。
- `src/commonMain/kotlin/com/passwordmanager/platform/**`：跨平台能力 facade。
- `src/commonMain/sqldelight/**`：SQLDelight schema。
- `src/androidMain/**`：Android Activity、平台能力和资源。
- `src/iosMain/**`：iOS 平台能力和 cinterop。
- `src/desktopMain/**`：Desktop 入口和平台能力。
- `src/commonTest/**`：通用单元测试。
- `src/androidInstrumentedTest/**`：Android 仪器测试。
