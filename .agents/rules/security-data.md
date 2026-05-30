---
paths:
  - "composeApp/src/commonMain/kotlin/com/passwordmanager/domain/**"
  - "composeApp/src/commonMain/kotlin/com/passwordmanager/data/**"
  - "composeApp/src/commonMain/sqldelight/**"
  - "composeApp/src/*Main/kotlin/com/passwordmanager/platform/**"
---

# 安全与数据规则

## 敏感数据

- 密码明文、主密码、派生密钥、salt、iv 和备份密钥不得写入日志、配置或崩溃信息。
- 只在必要的最短路径中持有密码明文；完成复制、加密或保存后不要扩散到全局状态。
- 错误文案面向用户，不暴露内部栈、SQL、密钥库别名或文件路径。

## 加密与认证

- 密码条目存储必须经过加密，不得新增明文字段保存密码。
- 主密码/PIN 校验逻辑必须保持可测试，优先覆盖到 `commonTest`。
- KeyStore/Keychain/JCEKS 行为差异通过 platform facade 隔离。
- 生物识别不可用或失败时必须有降级路径，不能阻塞主密码解锁。

## 数据库与备份

- SQLDelight schema 变更必须考虑迁移、默认值和旧数据兼容。
- DAO 查询和写入要保持领域模型字段含义一致，不在 UI 层补数据库策略。
- 备份恢复要校验格式、版本、解密失败和部分失败，不吞掉错误。
- 一键销毁、导入覆盖、密钥轮换等高风险操作必须具备确认和可解释结果。
