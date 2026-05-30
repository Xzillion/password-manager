---
paths:
  - "composeApp/src/commonMain/**"
  - "composeApp/src/commonTest/**"
  - "composeApp/src/androidMain/**"
  - "composeApp/src/iosMain/**"
  - "composeApp/src/desktopMain/**"
  - "composeApp/build.gradle.kts"
---

# KMP 架构规则

## 分层

- `commonMain/domain/**` 承载模型、仓库接口和用例。
- `commonMain/data/**` 承载跨平台数据实现和 SQLDelight DAO 封装。
- `commonMain/presentation/**` 承载 Compose Multiplatform UI、导航和主题。
- `commonMain/platform/**` 只放跨平台 facade、expect 声明或通用平台接口。
- `androidMain`、`iosMain`、`desktopMain` 只实现真实平台差异。

## 依赖规则

- `domain/**` 不依赖 `data/**`、`presentation/**` 和平台专属 API。
- `presentation/**` 通过 use case、repository 或明确传入的状态访问业务能力。
- 平台实现不得直接创建页面级状态；平台对象通过 DI 或工厂注入。
- 新功能优先在 `commonMain` 完成闭环，再补平台 actual。

## 多平台规则

- 改动 common API 时，同时检查 Android、iOS、Desktop actual 是否完整。
- 引入新平台能力时，必须定义不可用平台的降级行为。
- 不要为了修单个平台，把通用能力复制到平台目录。
- iOS/Native 代码要避免依赖 JVM-only API；Desktop 代码要避免依赖 Android API。
