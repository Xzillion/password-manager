---
description: 项目事实、业务域和代码边界
---

# 项目说明

## 项目事实

- `password-manager` 是 Kotlin Multiplatform 密码管理应用。
- 共享业务和 Compose Multiplatform UI 位于 `composeApp/src/commonMain/**`。
- Android 实现位于 `composeApp/src/androidMain/**`。
- Desktop 实现位于 `composeApp/src/desktopMain/**`。
- iOS KMP 实现位于 `composeApp/src/iosMain/**`，宿主工程位于 `iosApp/**`。
- SQLDelight schema 位于 `composeApp/src/commonMain/sqldelight/**`。
- 通用测试位于 `composeApp/src/commonTest/**`，Android 仪器测试位于
  `composeApp/src/androidInstrumentedTest/**`。

## 业务域

- 认证：主密码/PIN 设置、解锁、登出、生物识别入口和认证状态。
- 密码库：密码条目列表、分类、搜索、新增、编辑、删除、收藏、复制。
- 生成工具：密码生成、系统密钥生成、强度反馈和复制。
- 备份恢复：本地备份文件、加密导出、恢复导入。
- 设置与安全：主题、生物识别开关、密钥轮换、一键销毁、截屏保护。

## 代码边界

- `domain/model/**`：领域模型和稳定枚举，不依赖平台 API。
- `domain/repository/**`：仓库接口，定义业务能力边界。
- `domain/usecase/**`：业务用例和可测试规则，优先放在 `commonMain`。
- `data/repository/**`：仓库实现，负责协调 DAO、加密、平台能力和持久化。
- `data/local/**`：本地数据访问封装。
- `di/**`：Koin 依赖装配。
- `presentation/screens/**`：页面级编排和状态连接。
- `presentation/components/**`：可复用 UI 控件。
- `presentation/theme/**`：主题、颜色、尺寸和视觉 token。
- `platform/**`：平台差异能力；跨平台入口应通过 expect/actual、接口或工厂隔离。

## 禁止的依赖方向

- `domain/**` 不得依赖 `presentation/**`、`data/**` 或平台专属 API。
- `commonMain/**` 不得直接引用 Android/iOS/Desktop 专属类型。
- 页面层不得重复实现加密、认证、数据落库或平台权限策略。
- 平台目录中的实现不得反向污染通用业务模型。
- 密码明文不得写入日志、持久化配置、崩溃信息或测试输出。

## 当前权威来源

先以实际代码为准，其次是 `.agents/**`、`AGENTS.md`、`README.md` 和
`TEST_CASES.md`。如果文档与代码不一致，修复时应更新文档或在交付中说明文档债。
