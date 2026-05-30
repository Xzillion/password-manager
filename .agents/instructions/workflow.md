---
description: 默认开发、验证和汇报流程
---

# 工作流说明

## 默认流程

代码改动使用 计划 -> 执行 -> 验证 -> 汇报 流程。

## 计划

除豁免场景外，代码改动前创建或更新进行中的计划。

- 进行中计划路径：`.agents/plans/plan-YYYYMMDD-<中文主题>.md`
- 已完成计划路径：`.agents/archive/plans/plan-YYYYMMDD-<中文主题>.md`
- 使用 `.agents/templates/plan.md` 作为基础模板。
- 当范围、文件、风险或验证计划变化时，同步更新计划。
- 归档前在文件顶部标记 `状态：DONE`。

以下情况不强制写计划：

- 只修改 `.agents/**`、`AGENTS.md`、`README.md` 下的纯文档或记忆内容。
- 只回答问题，不修改文件。
- 用户明确要求跳过计划。

## 执行

- 保持改动小而聚焦，贴合当前 KMP/Clean Architecture 分层。
- 优先把共享业务、状态和 UI 放在 `commonMain`。
- 只有存在真实平台差异时，才在 `androidMain`、`iosMain`、`desktopMain` 增加实现。
- 平台差异通过 expect/actual、接口、工厂或 platform facade 隔离。
- 涉及安全、加密、数据库、认证状态时，先读 `rules/security-data.md`。
- 如果代码与文档不一致，以代码为准；同时更新 `.agents/**` 或在交付中说明文档债。
- 涉及代码逻辑的相关的修改，需要梳理清楚影响面，包括功能、界面、交互等，有必要请更新相关架构文档和TEST_CASES.md。

## 验证

按 `.agents/instructions/verification.md` 执行验证。

如果同类验证失败连续出现两次，停止盲修，回到计划记录观察到的根因并重新定位。

## 汇报

最终交付说明应包含：

- 修改了哪些文件。
- 行为变化或文档影响。
- 已运行的验证命令及结果。
- 已知风险、跳过的检查或后续工作。
