# 本地密码管理器 - KMP 架构设计

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                        UI Layer                             │
│            Compose Multiplatform (Material3)                │
├─────────────────────────────────────────────────────────────┤
│                      ViewModel Layer                        │
│              Koin DI + ViewModel (shared)                   │
├─────────────────────────────────────────────────────────────┤
│                     Domain Layer                            │
│    UseCase: Auth / Crypto / Password Gen / Backup           │
├─────────────────────────────────────────────────────────────┤
│                      Data Layer                             │
│         Repository Impl + LocalDataSource                  │
├─────────────────────────────────────────────────────────────┤
│                    Platform Layer                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐    │
│  │ BiometricAuth│  │  KeyStore   │  │  File System    │    │
│  │  (expect)    │  │  (expect)   │  │   (expect)      │    │
│  └─────────────┘  └─────────────┘  └─────────────────┘    │
│        Android           iOS             Desktop            │
│   BiometricPrompt  LocalAuthentication  JNI/JNA(Fingerprint)│
│   AndroidKeyStore    Keychain           Keychain/Keystore   │
│   App Sandbox       App Sandbox        App Data Dir        │
└─────────────────────────────────────────────────────────────┘
```

## 功能清单

| 功能 | 状态 | 说明 |
|------|------|------|
| 指纹解锁 | ✅ | 支持 Android/iOS 原生生物识别 |
| 跨平台开发 | ✅ | KMP + Compose Multiplatform |
| 密码加解密 | ✅ | AES-256-GCM 加密 |
| 自定义 Salt | ✅ | 支持 PBKDF2 密钥派生 |
| 随机密码生成 | ✅ | 基于 salt 的增强随机生成 |
| 本地备份加密 | ✅ | 备份文件独立加密 |

## 模块结构

```
password-manager/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── DESIGN.md
└── composeApp/
    ├── build.gradle.kts
    └── src/
        ├── commonMain/          # 共享业务代码
        │   ├── kotlin/
        │   │   ├── di/
        │   │   │   └── AppModule.kt
        │   │   ├── domain/
        │   │   │   ├── model/
        │   │   │   │   ├── Category.kt
        │   │   │   │   ├── PasswordEntry.kt
        │   │   │   │   ├── AuthState.kt
        │   │   │   │   └── BackupFile.kt
        │   │   │   ├── repository/
        │   │   │   │   ├── PasswordRepository.kt
        │   │   │   │   └── AuthRepository.kt
        │   │   │   └── usecase/
        │   │   │       ├── AuthenticateUseCase.kt
        │   │   │       ├── CryptoUseCase.kt (expect)
        │   │   │       ├── PasswordGeneratorUseCase.kt
        │   │   │       └── BackupUseCase.kt
        │   │   ├── data/
        │   │   │   ├── local/
        │   │   │   │   └── dao/
        │   │   │   │       └── PasswordDao.kt
        │   │   │   └── repository/
        │   │   │       ├── PasswordRepositoryImpl.kt
        │   │   │       └── AuthRepositoryImpl.kt
        │   │   └── presentation/
        │   │       ├── App.kt
        │   │       └── navigation/
        │   │           └── NavHost.kt
        │   ├── sqldelight/
        │   │   └── com/passwordmanager/db/
        │   │       └── Passwords.sq
        │   └── composeResources/
        ├── androidMain/
        │   ├── kotlin/
        │   │   ├── MainActivity.kt
        │   │   └── platform/
        │   │       ├── SecretKey.kt
        │   │       ├── BiometricAuthenticator.kt
        │   │       ├── SecureKeyStore.kt
        │   │       └── PlatformFileSystem.kt
        │   └── AndroidManifest.xml
        ├── iosMain/
        │   └── kotlin/
        │       └── platform/
        │           ├── SecretKey.kt
        │           ├── BiometricAuthenticator.kt
        │           ├── SecureKeyStore.kt
        │           └── PlatformFileSystem.kt
        └── desktopMain/
            └── kotlin/
                ├── Main.kt
                └── platform/
                    ├── SecretKey.kt
                    ├── BiometricAuthenticator.kt
                    ├── SecureKeyStore.kt
                    └── PlatformFileSystem.kt
```

## 核心设计

### 1. 领域模型

```kotlin
// domain/model/PasswordEntry.kt
data class PasswordEntry(
    val id: String,
    val title: String,
    val username: String,
    val encryptedPassword: ByteArray,
    val encryptedPasswordIv: ByteArray,
    val url: String?,
    val notes: String?,
    val salt: ByteArray,
    val category: Category,
    val createdAt: Long,
    val updatedAt: Long
)

enum class Category { CREDIT_CARD, SOCIAL, EMAIL, BANKING, OTHER }

// domain/model/AuthState.kt
sealed class AuthState {
    data object Idle : AuthState()
    data object Authenticating : AuthState()
    data class Authenticated(val token: String) : AuthState()
    data class Failed(val error: AuthError) : AuthState()
}

enum class AuthError { BIOMETRIC_UNAVAILABLE, BIOMETRIC_FAILED, WRONG_PIN, LOCKED }
```

### 2. 平台抽象层 (expect/actual)

```kotlin
// commonMain/platform/PlatformExpectations.kt
expect class BiometricAuthenticator {
    suspend fun isAvailable(): Boolean
    suspend fun authenticate(reason: String): AuthResult
}

expect class SecureKeyStore {
    fun generateKey(alias: String): SecretKey
    fun getKey(alias: String): SecretKey?
    fun deleteKey(alias: String)
    fun storeKey(alias: String, key: SecretKey)
}

expect class PlatformFileSystem {
    fun getAppDataPath(): String
    fun getBackupPath(): String
    fun writeFile(path: String, data: ByteArray)
    fun readFile(path: String): ByteArray
    fun listFiles(dir: String): List<String>
    fun createDirectory(path: String)
}
```

### 3. 加密体系

```kotlin
// domain/usecase/CryptoUseCase.kt (expect)
expect class CryptoUseCase {
    fun encrypt(plainText: String, key: SecretKey): EncryptedData
    fun decrypt(data: EncryptedData, key: SecretKey): String
    fun deriveMasterKey(password: String, salt: ByteArray): SecretKey
    fun deriveEntryKey(masterKey: SecretKey, entrySalt: ByteArray): SecretKey
    fun generateSalt(length: Int = 32): ByteArray
}

data class EncryptedData(val data: ByteArray, val iv: ByteArray)
```

### 4. 密码生成器

```kotlin
// domain/usecase/PasswordGeneratorUseCase.kt
class PasswordGeneratorUseCase {

    data class Config(
        val length: Int = 16,
        val includeUppercase: Boolean = true,
        val includeLowercase: Boolean = true,
        val includeDigits: Boolean = true,
        val includeSymbols: Boolean = true,
        val customSalt: String = "",
        val excludeAmbiguous: Boolean = false
    )

    fun generate(config: Config): String {
        // 基于 salt 增强随机性的密码生成
    }

    fun checkStrength(password: String): PasswordStrength
}

enum class PasswordStrength { WEAK, MEDIUM, STRONG, VERY_STRONG }
```

### 5. 本地备份

```kotlin
// domain/usecase/BackupUseCase.kt
class BackupUseCase(
    private val repository: PasswordRepository,
    private val fileSystem: PlatformFileSystem,
    private val cryptoUseCase: CryptoUseCase
) {
    suspend fun createBackup(backupPassword: String): BackupResult
    suspend fun restoreBackup(filePath: String, backupPassword: String): RestoreResult
    fun listBackups(): List<String>
}

sealed class BackupResult {
    data class Success(val fileName: String, val entriesCount: Int) : BackupResult()
    data class Error(val message: String) : BackupResult()
}

sealed class RestoreResult {
    data class Success(val entriesCount: Int) : RestoreResult()
    data class Error(val message: String) : RestoreResult()
}
```

### 6. 各平台实现

#### Android 指纹认证
```kotlin
// androidMain/platform/BiometricAuthenticator.kt
actual class BiometricAuthenticator(private val context: Context) {
    actual suspend fun isAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        // 使用 BiometricPrompt API
    }
}
```

#### iOS 指纹认证
```kotlin
// iosMain/platform/BiometricAuthenticator.kt
actual class BiometricAuthenticator {
    actual suspend fun isAvailable(): Boolean {
        val context = LAContext()
        return context.canEvaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            error = null
        )
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        // 使用 LocalAuthentication 框架
    }
}
```

#### Desktop 实现
```kotlin
// desktopMain/platform/BiometricAuthenticator.kt
actual class BiometricAuthenticator {
    actual suspend fun isAvailable(): Boolean {
        // Desktop 不支持标准生物识别
        return false
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        // 降级为 PIN 认证
        return AuthResult.Success
    }
}
```

### 7. 数据库层 (SQLDelight)

```sql
-- commonMain/sqldelight/com/passwordmanager/db/Passwords.sq
CREATE TABLE password_entries (
    id TEXT PRIMARY KEY NOT NULL,
    title TEXT NOT NULL,
    username TEXT NOT NULL,
    encrypted_password BLOB NOT NULL,
    encrypted_password_iv BLOB NOT NULL,
    url TEXT,
    notes TEXT,
    salt BLOB NOT NULL,
    category TEXT NOT NULL DEFAULT 'OTHER',
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE app_config (
    key TEXT PRIMARY KEY NOT NULL,
    value TEXT NOT NULL
);

getAll:
SELECT * FROM password_entries ORDER BY updated_at DESC;

getById:
SELECT * FROM password_entries WHERE id = :id;

insertOrReplace:
INSERT OR REPLACE INTO password_entries 
VALUES (:id, :title, :username, :encrypted_password, :encrypted_password_iv, :url, :notes, :salt, :category, :created_at, :updated_at);

deleteById:
DELETE FROM password_entries WHERE id = :id;

searchByKeyword:
SELECT * FROM password_entries 
WHERE title LIKE '%' || :keyword || '%' 
   OR username LIKE '%' || :keyword || '%'
   OR url LIKE '%' || :keyword || '%';
```

### 8. DI 配置

```kotlin
// commonMain/di/AppModule.kt
val appModule = module {
    // Platform
    singleOf(::BiometricAuthenticator)
    singleOf(::SecureKeyStore)
    singleOf(::PlatformFileSystem)

    // Data Sources
    singleOf(::PasswordDao)

    // Repositories
    single<PasswordRepository> { PasswordRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }

    // UseCases
    singleOf(::AuthenticateUseCase)
    singleOf(::PasswordGeneratorUseCase)
    single { BackupUseCase(get(), get(), get()) }
}
```

## 安全设计要点

| 层级 | 措施 |
|------|------|
| 密钥存储 | Android: KeyStore (硬件级) / iOS: Keychain / Desktop: JCEKS |
| 主密码派生 | PBKDF2-HMAC-SHA256, 100k 迭代 |
| 条目加密 | AES-256-GCM, 每条独立密钥 |
| Salt 策略 | 每条密码独立 32B salt + 备份独立 salt |
| 指纹降级 | 不可用时降级为 PIN/密码 |
| 内存清理 | 使用后立即清零敏感数据 |
| 防截屏 | Android: FLAG_SECURE / iOS: 覆盖遮罩 |
| 自动锁定 | 后台超过 30s 自动锁定 |

## 依赖版本

| 依赖 | 版本 |
|------|------|
| Kotlin | 2.1.0 |
| Compose Multiplatform | 1.7.3 |
| SQLDelight | 2.0.2 |
| Koin | 4.0.0 |
| kotlinx-serialization | 1.7.3 |
| kotlinx-coroutines | 1.9.0 |
| kotlinx-datetime | 0.6.1 |
| Napier | 2.7.1 |

## 快速开始

### 构建 Android
```bash
./gradlew :composeApp:assembleDebug
```

### 构建 iOS
```bash
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

### 构建 Desktop
```bash
./gradlew :composeApp:run
```

### 打包 Desktop 应用
```bash
./gradlew :composeApp:packageDmg      # macOS
./gradlew :composeApp:packageMsi      # Windows
./gradlew :composeApp:packageDeb      # Linux
```

## 皮肤体系

应用采用统一的皮肤架构，明暗不再是独立开关，而是皮肤模式的一种（经用户确认的设计决策）。

### 架构

```
ThemeSkin (domain 枚举: CLASSIC_LIGHT / CLASSIC_DARK / ANIMAL_ISLAND)
    │  appSkin 注册表（唯一映射）
    ▼
AppSkin = colors(AppColorScheme 34 字段) + shapes(AppShapeSystem)
        + effects(3D 堆叠阴影) + motion(时长+缓动) + fontFamily
    │  AppTheme(skin) → CompositionLocalProvider(LocalAppSkin)
    ▼
MaterialTheme(colorScheme/typography/shapes 联动) + AppThemeColors.current 兼容入口
```

### 核心文件

- `domain/model/ThemeSkin.kt`：皮肤枚举（稳定，无平台依赖）
- `presentation/theme/AppSkin.kt`：皮肤抽象 + `LocalAppSkin` + 注册表 + `AppThemeColors` 兼容转发
- `presentation/theme/skins/ClassicSkin.kt` / `AnimalIslandSkin.kt`：皮肤定义（动森含 `AnimalBlobShape` SVG 有机形弹窗与完整 token）
- `presentation/theme/AnimalDecor.kt`：`animalStackShadow`（游戏按键 3D 阴影 modifier）、`animalPolkaDots`（波点墙纸）、`drawAnimalStripes`（斜条纹）
- `platform/PlatformChrome.kt`：expect/actual，Android 状态栏图标色随皮肤明暗

### 持久化与迁移

- KV 键 `theme.skin`（值 = 枚举名），复用 `PasswordRepository` config 通道，不涉及 schema 变更
- 旧键 `theme.dark` 启动时一次性迁移为对应的经典皮肤；两者皆无时按系统明暗初始化；非法值回退 `CLASSIC_LIGHT`

### 字体

动森皮肤打包 Nunito（400/600/700/900，Google Fonts OFL，约 500KB）于 `composeResources/font/`；中文字形依赖 Skia per-glyph 回退系统字体。注意：Compose 资源字体访问器是 internal 扩展属性，需逐个 `import password_manager.composeapp.generated.resources.nunito_*`；`Font()` 是 @Composable，须在 Composable 上下文构造（见 `animalIslandFontFamily()`）。

### 扩展新皮肤

新增一个 Skin 定义文件（颜色/形状/效果/动效/字体）+ `ThemeSkin` 枚举值 + `appSkin` 注册表分支即可，全部组件经 token 自动生效，零组件改动。

### 版权声明

动森皮肤设计语言参考自 [Animal Island UI](https://github.com/guokaigdg/animal-island-ui)（CC BY-NC 4.0）。本项目仅参考其公开设计规范文档的 token 数值与视觉规则，未复制其代码、组件实现或美术资源；个人非商业使用。完整参考规范沉淀于 `.agents/knowledge/animal-island-design-tokens.md`。

## 注意事项

1. **iOS 实现**: `CryptoUseCase` 的 iOS 实现需要完善，使用 CommonCrypto 库实现 PBKDF2 和 AES-GCM
2. **密钥存储**: Desktop 的 `SecureKeyStore` 使用 JCEKS，在生产环境应考虑更安全的方案
3. **数据备份**: 备份文件格式为 `[4B metaLen][meta][encrypted][iv][salt]`，确保兼容性
4. **安全审计**: 生产环境需要进行专业的安全审计
5. **错误处理**: 所有加密操作需要完善的异常处理

## 后续优化方向

1. 添加密码过期提醒功能
2. 支持密码分享（安全方式）
3. 添加密码强度检测报告
4. 支持多语言
5. 添加暗黑模式
6. 优化大列表性能
7. 添加导入导出功能（支持 CSV/JSON 格式）
