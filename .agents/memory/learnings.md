---
description: 项目经验和重复纠正规则
---

# 经验记录

- iOS 首次设置 PIN 或认证链路异常时，先查 `AuthRepositoryImpl.setPin`、数据库 driver 创建、Keychain/NSUserDefaults 存储和模拟器旧包残留。
- 源码修复后现象仍存在时，优先确认模拟器是否安装了新构建产物。
- Desktop 运行若卡在 Gradle wrapper 或缓存锁权限，先区分环境阻塞和应用代码崩溃。
- 用户可见错误不能展示 `null`，认证和设置入口尤其需要明确反馈。
- 用户要求构建 Android 测试包时，在仓库根目录运行 `env JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home ./gradlew :composeApp:packageDebugTestApk`；产物生成到 `composeApp/build/outputs/test-apk/debug/`，文件名包含当前版本号和秒级时间戳。
