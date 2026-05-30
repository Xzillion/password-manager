# iOS App - Password Manager

## 构建说明

### 前置条件
1. 安装 Xcode 15.0+
2. 安装 xcodegen: `brew install xcodegen`
3. 确保已安装 Kotlin Multiplatform 依赖

### 步骤

#### 1. 编译 Kotlin Multiplatform 框架
```bash
# 在项目根目录执行
cd /Users/bytedance/myspace/password-manager

# 编译 iOS 框架
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

#### 2. 生成 Xcode 项目
```bash
cd iosApp
xcodegen generate
```

#### 3. 打开 Xcode 项目
```bash
open PasswordManager.xcodeproj
```

#### 4. 在 Xcode 中运行
1. 选择目标设备（模拟器或真机）
2. 点击运行按钮 (⌘R)

## 项目结构

```
iosApp/
├── PasswordManager/
│   ├── PasswordManagerApp.swift    # App 入口
│   ├── ContentView.swift           # 主视图，包含 Compose 视图
│   └── Info.plist                  # 应用配置
├── project.yml                     # xcodegen 配置文件
└── README.md                       # 本文件
```

## 注意事项

1. **框架路径**: 确保 `composeApp.framework` 已正确生成在 `composeApp/build/bin/iosArm64/debugFramework/` 目录
2. **模拟器支持**: 如果需要在模拟器上运行，需要编译 `iosSimulatorArm64` 或 `iosX64` 版本的框架
3. **真机支持**: 在真机上运行需要有效的开发者证书

## 模拟器运行

如果需要在模拟器上运行，需要先编译模拟器版本的框架：

```bash
# 编译模拟器版本（Apple Silicon Mac）
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64

# 或者编译 x86_64 版本（Intel Mac 模拟器）
./gradlew :composeApp:linkDebugFrameworkIosX64
```

然后修改 `project.yml` 中的框架路径：
```yaml
dependencies:
  - framework: ../composeApp/build/bin/iosSimulatorArm64/debugFramework/composeApp.framework
    embed: true
```

## 故障排除

### 问题: 框架找不到
**解决**: 确保已运行 `./gradlew :composeApp:linkDebugFrameworkIosArm64` 并且框架已生成

### 问题: 编译错误
**解决**: 检查 Xcode 版本是否为 15.0+，确保 Swift 版本为 5.9+

### 问题: 签名错误
**解决**: 在 Xcode 中设置正确的开发团队，或选择 "Automatically manage signing"
