---
description: Agent 工程化文档入口
---

# Agent 文档中心

`.agents/` 是本项目的工具无关 agent 工程化目录。稳定规则、任务流程、
知识快照和项目记忆优先沉淀到这里；`AGENTS.md` 保留为多数代码 agent
能发现的标准入口。

## 语言规范

仓库内 agent 文档优先使用中文。以下内容保持原文：

- 代码标识、类型名、函数名、接口字段名。
- 文件路径、命令、环境变量、URL。
- 第三方产品、平台、协议和库的正式名称。

## 目录模型

- `instructions/`：总是需要读取的项目说明、工作流、验证要求和工程契约。
- `rules/`：长期、可按路径匹配的约束，适合放架构、UI、安全、数据和平台规则。
- `skills/`：任务型流程，只在任务命中时加载。
- `knowledge/`：参考事实、目录地图、测试清单和历史背景，使用前回看代码确认。
- `memory/`：精简经验和当前状态，用来减少后续 agent 重复摸索。
- `templates/`：计划、ADR、PR 说明等可复用模板。
- `plans/`：进行中的工作计划。
- `archive/plans/`：已完成的工作计划。

## 阅读顺序

实现类任务按以下顺序读取：

1. 先读 `instructions/project.md`。
2. 再读 `instructions/workflow.md` 和 `instructions/verification.md`。
3. 按改动范围读取匹配规则：
   - KMP 架构与分层：`rules/kmp-architecture.md`
   - UI/交互：`rules/ui-compose.md`
   - 安全与本地数据：`rules/security-data.md`
   - 平台能力：`rules/platform-compatibility.md`
4. 如果任务匹配某个 skill，读取对应的 `skills/*/SKILL.md`。
5. 只有任务需要额外上下文时，才读取 `knowledge/` 和 `memory/`。

## 维护规则

- 新的稳定约束写入 `rules/`，不要只写在 `memory/`。
- 可重复执行的流程写入 `skills/`，不要写成长篇通用 rule。
- 会漂移的当前事实写入 `knowledge/`，并提醒使用前回看代码确认。
- Bug 经验或重复纠正写入 `memory/learnings.md`。
- 当前项目状态写入 `memory/progress.md`。
- 历史计划放入 `archive/plans/`，只作为背景，不反向覆盖当前规则。
