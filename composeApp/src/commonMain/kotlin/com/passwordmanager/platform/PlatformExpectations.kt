package com.passwordmanager.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.domain.usecase.CryptoUseCase
import com.passwordmanager.db.PasswordDatabase

expect class SecretKey

expect class BiometricAuthenticator {
    suspend fun isAvailable(): Boolean
    suspend fun authenticate(reason: String): AuthResult
}

sealed class AuthResult {
    data object Success : AuthResult()
    data class Failed(val code: Int, val message: String) : AuthResult()
}

expect class SecureKeyStore {
    fun generateKey(alias: String): SecretKey
    fun getKey(alias: String): SecretKey?
    fun deleteKey(alias: String)
    fun storeKey(alias: String, key: SecretKey)
    fun deriveKeyFromPin(pin: String, salt: ByteArray): SecretKey
}

expect class PlatformFileSystem {
    fun getAppDataPath(): String
    fun getBackupPath(): String
    fun writeFile(path: String, data: ByteArray)
    fun readFile(path: String): ByteArray
    fun listFiles(dir: String): List<String>
    fun createDirectory(path: String)
}

expect fun createBiometricAuthenticator(): BiometricAuthenticator
expect fun createSecureKeyStore(): SecureKeyStore
expect fun createPlatformFileSystem(): PlatformFileSystem
expect fun createAuthRepository(biometricAuth: BiometricAuthenticator, keyStore: SecureKeyStore): AuthRepository
expect fun createCryptoUseCase(keyStore: SecureKeyStore): CryptoUseCase
expect fun createDatabaseDriver(): PasswordDatabase

// 禁止截屏功能
expect class ScreenCaptureProtection {
    fun enableProtection()
    fun disableProtection()
    fun isScreenCaptured(): Boolean
    fun consumeScreenshotDetected(): Boolean
}

expect fun createScreenCaptureProtection(): ScreenCaptureProtection

// 请求将应用退出到后台或关闭。不可用平台返回 false，由调用方给用户反馈。
expect fun requestAppExit(): Boolean

// 剪贴板操作
expect class ClipboardManager {
    fun copySensitiveText(text: String)
    fun copyText(text: String)
    fun getText(): String?
}

expect fun createClipboardManager(): ClipboardManager

// 平台特定的 Modifier 扩展
@Composable
expect fun Modifier.platformImePadding(): Modifier

// 平台特定的密码可视转换
@Composable
expect fun platformPasswordVisualTransformation(): VisualTransformation

// 平台特定的状态栏 padding
@Composable
expect fun Modifier.platformStatusBarPadding(): Modifier

// 平台特定的底部导航栏 padding
@Composable
expect fun Modifier.platformNavigationBarPadding(): Modifier
