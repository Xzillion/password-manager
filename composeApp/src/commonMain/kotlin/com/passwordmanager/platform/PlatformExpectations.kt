package com.passwordmanager.platform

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
}

expect fun createScreenCaptureProtection(): ScreenCaptureProtection

// 剪贴板操作
expect class ClipboardManager {
    fun copyText(text: String)
    fun getText(): String?
}

expect fun createClipboardManager(): ClipboardManager
