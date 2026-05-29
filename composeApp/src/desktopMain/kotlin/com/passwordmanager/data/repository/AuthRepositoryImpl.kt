package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.AuthError
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.platform.BiometricAuthenticator
import com.passwordmanager.platform.SecureKeyStore

actual class AuthRepositoryImpl(
    private val biometricAuth: BiometricAuthenticator,
    private val keyStore: SecureKeyStore
) : AuthRepository {

    private var currentAuthState: AuthState = AuthState.Idle
    private var storedPinHash: String? = null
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
        
        if (storedPinHash == null) {
            setPin(pin)
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            return currentAuthState
        }
        
        val inputHash = hashPin(pin)
        return if (inputHash == storedPinHash) {
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            currentAuthState
        } else {
            currentAuthState = AuthState.Failed(AuthError.WRONG_PIN)
            currentAuthState
        }
    }

    actual override suspend fun setPin(pin: String) {
        storedPinHash = hashPin(pin)
    }

    actual override suspend fun hasPin(): Boolean {
        return storedPinHash != null
    }

    actual override suspend fun verifyPin(pin: String): Boolean {
        val inputHash = hashPin(pin)
        return inputHash == storedPinHash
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
        kotlin.random.Random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPin(pin: String): String {
        var hash = 0L
        for (char in pin) {
            hash = hash * 31 + char.code
        }
        return hash.toString(16)
    }
}
