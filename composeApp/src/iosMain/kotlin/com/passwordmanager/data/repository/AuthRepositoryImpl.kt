@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.AuthError
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.platform.BiometricAuthenticator
import com.passwordmanager.platform.SecureKeyStore
import kotlinx.cinterop.*
import platform.Security.*

actual class AuthRepositoryImpl(
    private val biometricAuth: BiometricAuthenticator,
    private val keyStore: SecureKeyStore
) : AuthRepository {

    private var currentAuthState: AuthState = AuthState.Idle
    private var pinSalt: ByteArray? = null
    private var pinVerification: ByteArray? = null
    private var biometricEnabled: Boolean = false

    actual override suspend fun authenticateWithBiometric(): AuthState {
        currentAuthState = AuthState.Authenticating

        return if (!biometricAuth.isAvailable()) {
            currentAuthState = AuthState.Failed(AuthError.BIOMETRIC_UNAVAILABLE)
            currentAuthState
        } else {
            when (val result = biometricAuth.authenticate("请验证指纹以解锁")) {
                is com.passwordmanager.platform.AuthResult.Success -> {
                    val token = generateToken()
                    currentAuthState = AuthState.Authenticated(token)
                    currentAuthState
                }
                is com.passwordmanager.platform.AuthResult.Failed -> {
                    currentAuthState = AuthState.Failed(AuthError.BIOMETRIC_FAILED)
                    currentAuthState
                }
            }
        }
    }

    actual override suspend fun authenticateWithPin(pin: String): AuthState {
        currentAuthState = AuthState.Authenticating

        if (pinSalt == null) {
            setPin(pin)
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            return currentAuthState
        }

        return if (verifyPin(pin)) {
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            currentAuthState
        } else {
            currentAuthState = AuthState.Failed(AuthError.WRONG_PIN)
            currentAuthState
        }
    }

    actual override suspend fun setPin(pin: String) {
        val salt = ByteArray(32)
        salt.usePinned { pinned ->
            SecRandomCopyBytes(kSecRandomDefault, 32.toULong(), pinned.addressOf(0))
        }
        val derivedKey = keyStore.deriveKeyFromPin(pin, salt)

        pinSalt = salt
        pinVerification = derivedKey.data.copyOf(16)

        keyStore.storeKey("master_key", derivedKey)
    }

    actual override suspend fun hasPin(): Boolean {
        return pinSalt != null
    }

    actual override suspend fun verifyPin(pin: String): Boolean {
        val salt = pinSalt ?: return false
        val storedVerification = pinVerification ?: return false
        val derivedKey = keyStore.deriveKeyFromPin(pin, salt)
        val verificationData = derivedKey.data.copyOf(16)
        return verificationData.contentEquals(storedVerification)
    }

    actual override suspend fun changePin(oldPin: String, newPin: String): Boolean {
        if (!verifyPin(oldPin)) {
            return false
        }
        setPin(newPin)
        return true
    }

    actual override suspend fun isBiometricAvailable(): Boolean {
        return biometricAuth.isAvailable()
    }

    actual override suspend fun isBiometricEnabled(): Boolean {
        return biometricEnabled
    }

    actual override suspend fun setBiometricEnabled(enabled: Boolean) {
        biometricEnabled = enabled
    }

    actual override fun getAuthState(): AuthState = currentAuthState

    actual override fun setAuthState(state: AuthState) {
        currentAuthState = state
    }

    actual override suspend fun logout() {
        currentAuthState = AuthState.Idle
    }

    private fun generateToken(): String {
        val bytes = ByteArray(32)
        bytes.usePinned { pinned ->
            SecRandomCopyBytes(kSecRandomDefault, 32.toULong(), pinned.addressOf(0))
        }
        return bytes.joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
    }
}
