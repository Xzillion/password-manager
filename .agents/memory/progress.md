---
description: 当前项目状态记录
---

# 当前状态

- 已建立 `.agents/` agent 工程化目录，作为后续规则、技能、知识和记忆的主入口。
- 当前仓库是 Kotlin Multiplatform 密码管理应用，核心目标平台为 Android、iOS 和 Desktop。
- 现有关键回归用例集中在 `TEST_CASES.md`。
- 修改功能或 UI 时，应优先考虑 `commonMain`，并按影响面验证平台编译。
