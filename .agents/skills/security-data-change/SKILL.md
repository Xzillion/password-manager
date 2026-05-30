---
name: security-data-change
description: 修改认证、加密、密码条目存储、SQLDelight schema、备份恢复、密钥轮换或一键销毁时使用
---

# 安全与数据改动技能

修改认证、加密、密码条目存储、SQLDelight schema、备份恢复、密钥轮换或一键销毁时使用本 skill。

## 必读

- `.agents/rules/security-data.md`
- `.agents/rules/kmp-architecture.md`
- `.agents/instructions/verification.md`

## 工作步骤

1. 梳理明文、密钥、salt、iv、数据库字段和备份文件的流转路径。
2. 确认新增字段是否需要 SQLDelight migration 或旧数据兼容。
3. 保持用户错误文案明确，不展示 `null`、栈信息或内部路径。
4. 高风险操作添加确认和结果反馈。
5. 补充或更新 `commonTest`，覆盖成功、失败和边界输入。
6. 修改备份格式时更新版本兼容说明或知识文档。

## 验证

- 必做：`./gradlew :composeApp:allTests`
- 建议：受影响平台编译；备份/恢复和认证链路手测。
