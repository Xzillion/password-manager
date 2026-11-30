# Password Manager

一个基于 Kotlin Multiplatform 的跨平台密码管理应用，支持 Android、Desktop 和 iOS 平台。

## 项目架构

### 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Kotlin | 2.1.0 | 主要编程语言 |
| Compose Multiplatform | 1.7.3 | UI 框架 |
| Koin | 4.0.0 | 依赖注入 |
| SQLDelight | 2.0.2 | 数据库 |
| Kotlinx Serialization | 1.7.3 | JSON 序列化 |
| Kotlinx Coroutines | 1.9.0 | 异步编程 |

### 模块结构

```
password-manager/
├── composeApp/
│   ├── src/
│   │   ├── commonMain/         # 共享代码
│   │   ├── androidMain/        # Android 平台实现
│   │   ├── desktopMain/        # Desktop 平台实现
│   │   └── iosMain/            # iOS 平台实现
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml      # 版本目录
└── settings.gradle.kts
```

### 代码架构 (Clean Architecture)

```
com.passwordmanager/
├── data/                       # 数据层
│   ├── local/
│   │   └── dao/               # 数据访问对象
│   └── repository/            # 仓库实现
├── di/                        # 依赖注入
├── domain/                    # 领域层
│   ├── model/                 # 数据模型
│   ├── repository/            # 仓库接口
│   └── usecase/               # 用例
├── platform/                  # 平台特定实现
└── presentation/              # 表现层
    ├── navigation/            # 导航
    └── theme/                 # 主题
```

## 功能模块

### 1. 认证模块
- **密码认证**: 主密码保护，支持设置和修改密码
- **生物识别**: 指纹/面部识别解锁
- **密码持久化**: 使用 SharedPreferences 持久化存储

**相关文件**:
- `domain/usecase/AuthenticateUseCase.kt`
- `data/repository/AuthRepositoryImpl.kt`
- `platform/BiometricAuthenticator.kt`

### 2. 密码管理模块
- **密码存储**: 使用 SQLDelight 本地数据库
- **密码分类**: 支持信用卡、社交媒体、邮箱、银行等分类
- **密码搜索**: 支持按标题搜索
- **密码复制**: 一键复制用户名/密码

**相关文件**:
- `data/local/dao/PasswordDao.kt`
- `domain/model/PasswordEntry.kt`
- `domain/model/Category.kt`

### 3. 密码生成器模块
- **自定义长度**: 8-32 位密码
- **字符选项**: 大小写字母、数字、特殊符号
- **一键生成/复制**

**相关文件**:
- `domain/usecase/PasswordGeneratorUseCase.kt`

### 4. 备份恢复模块
- **加密备份**: AES-GCM 加密
- **本地存储**: 备份文件存储到本地

**相关文件**:
- `domain/usecase/BackupUseCase.kt`
- `domain/usecase/CryptoUseCase.kt`

### 5. 安全模块
- **禁止截屏**: 敏感页面禁止截屏
- **任务视图遮罩**: 切换应用时显示安全遮罩
- **数据加密**: AES-256-GCM 加密存储

**相关文件**:
- `platform/ScreenCaptureProtection.kt`
- `MainActivity.kt` (遮罩实现)

## 界面设计

### 主题
- 蓝紫色调渐变主题
- Material3 设计语言
- 支持浅色/深色模式

### 页面结构
```
AuthScreen (登录页)
    ├── PasswordListScreen (密码列表)
    │   ├── PasswordDetailScreen (密码详情)
    │   ├── PasswordEditScreen (密码编辑)
    │   ├── GeneratorScreen (密码生成器)
    │   ├── BackupScreen (备份恢复)
    │   └── SettingsScreen (设置)
    └── 侧边抽屉菜单
```

## 平台适配

### Android
- `BiometricAuthenticator`: 使用 AndroidX Biometric API
- `SecureKeyStore`: 使用 AndroidKeyStore
- `PlatformFileSystem`: 使用内部存储

### Desktop
- `BiometricAuthenticator`: 暂不支持
- `SecureKeyStore`: 使用 JCEKS KeyStore
- `PlatformFileSystem`: 使用用户主目录

### iOS
- `BiometricAuthenticator`: 使用 LocalAuthentication
- `SecureKeyStore`: 使用 Keychain
- `PlatformFileSystem`: 使用应用沙盒

## 构建说明

### 前置要求
- JDK 17
- Android SDK
- Xcode (iOS)

### 构建命令

```bash
# Android
./gradlew assembleDebug

# Desktop
./gradlew :composeApp:run

# iOS (需要 macOS)
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

## Agent 工程化

本仓库已建立工具无关的 Harness Engineering 文档体系，入口为 `.agents/README.md`。

- `instructions/`：项目事实、默认工作流和验证矩阵。
- `rules/`：KMP 架构、Compose UI、安全数据和平台兼容规则。
- `skills/`：KMP 功能、平台能力、安全数据、UI 改动的任务型流程。
- `knowledge/`：项目地图等参考快照，使用前以代码为准。
- `memory/`：当前状态和历史经验。
- `templates/`：计划、ADR、PR 说明模板。

## 依赖注入配置

```kotlin
val appModule = module {
    // Platform
    single { createBiometricAuthenticator() }
    single { createSecureKeyStore() }
    single { createPlatformFileSystem() }
    single { createScreenCaptureProtection() }

    // Data Sources
    singleOf(::PasswordDao)

    // Repositories
    single<PasswordRepository> { PasswordRepositoryImpl(get()) }
    single<AuthRepository> { createAuthRepository(get(), get()) }

    // UseCases
    singleOf(::AuthenticateUseCase)
    singleOf(::PasswordGeneratorUseCase)
    single { BackupUseCase(get(), get(), get()) }
}
```

## 数据库结构

```sql
CREATE TABLE Passwords (
    id TEXT PRIMARY KEY NOT NULL,
    title TEXT NOT NULL,
    username TEXT NOT NULL,
    encrypted_password BLOB NOT NULL,
    encrypted_password_iv BLOB NOT NULL,
    url TEXT,
    notes TEXT,
    category TEXT NOT NULL,
    favorite INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);
```

## 安全特性

1. **数据加密**: 使用 AES-256-GCM 加密存储密码
2. **密钥管理**: 使用平台原生密钥库存储加密密钥
3. **生物识别**: 支持指纹/面部识别解锁
4. **截屏保护**: 敏感页面禁止截屏
5. **任务视图遮罩**: 切换应用时显示安全遮罩
6. **主密码哈希**: 使用哈希存储主密码

## 界面皮肤

应用支持多皮肤切换，皮肤 = 颜色 + 形状 + 阴影效果 + 动效 + 字体的完整视觉体系：

| 皮肤 | 说明 |
|------|------|
| 经典 · 浅色 | 现代简约的浅色主题（默认） |
| 经典 · 深色 | 适合夜间的深色主题 |
| 动森小岛 | Animal Crossing 风格的温暖岛屿主题：羊皮纸暖底、大地棕文字、薄荷青主色、3D 游戏按键阴影、奶油黄胶囊输入框、有机 blob 弹窗、Nunito 圆体 |

在「设置 → 外观」中选择皮肤，选择即时生效并持久化（重启保留）。新增皮肤只需新增一个 `AppSkin` 定义并注册到 `ThemeSkin` 枚举，组件代码零改动。

动森皮肤的设计语言参考自开源项目 [Animal Island UI](https://github.com/guokaigdg/animal-island-ui)（CC BY-NC 4.0，本项目仅作风格参考，未复制其代码与美术资源，个人非商业使用）。

## License

私有项目
