---
name: kmp-feature-change
description: 新增或修改认证、密码库、生成工具、备份恢复、设置等跨平台功能时使用
---

# KMP 功能改动技能

新增或修改认证、密码库、生成工具、备份恢复、设置等跨平台功能时使用本 skill。

## 必读

- `.agents/instructions/project.md`
- `.agents/rules/kmp-architecture.md`
- 涉及敏感数据时读取 `.agents/rules/security-data.md`
- 涉及 UI 时读取 `.agents/rules/ui-compose.md`
- 涉及平台能力时读取 `.agents/rules/platform-compatibility.md`

## 工作步骤

1. 明确功能应落在 domain、data、presentation、platform 哪一层。
2. 优先在 `commonMain` 建立领域模型、use case 和 UI 状态闭环。
3. 只有真实平台差异才新增 expect/actual、平台工厂或平台接口实现。
4. 更新 DI 装配，避免页面直接创建仓库或平台对象。
5. 对核心规则补 `commonTest`；平台差异按影响面补平台编译或手测说明。
6. 回看 `TEST_CASES.md`，确认受影响流程没有遗漏。

## 验证

- 必做：按 `.agents/instructions/verification.md` 的改动类型选择命令。
- 跨平台功能建议至少覆盖 `allTests` 和受影响平台编译。
