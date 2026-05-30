1. 所有输出尽量使用中文。
2. /pushignore 生成精简且语义化的 commit msg，忽略所有检查，自动完成推送代码到远端。
3. /push 生成精简且语义化的 commit msg，自动完成推送代码到远端。
4. 修改功能或 UI 时必须严格考虑多平台兼容性：优先使用 commonMain 抽象；涉及 Android、iOS、Desktop 差异时使用 expect/actual 或平台目录隔离实现；修复后尽量验证受影响平台的编译或运行表现，避免只修单平台导致其他平台回归。
5. Agent 工程化文档入口在 `.agents/README.md`，执行任务时请先读取该文档
