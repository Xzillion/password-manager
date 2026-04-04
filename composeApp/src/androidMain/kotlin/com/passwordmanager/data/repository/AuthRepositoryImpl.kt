package com.passwordmanager.data.repository

import android.content.Context
import android.util.Log
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.AuthError
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.platform.BiometricAuthenticator
import com.passwordmanager.platform.AuthResult
import com.passwordmanager.platform.SecureKeyStore

actual class AuthRepositoryImpl(
    private val context: Context,
    private val biometricAuth: BiometricAuthenticator,
    private val keyStore: SecureKeyStore
) : AuthRepository {

    private var currentAuthState: AuthState = AuthState.Idle
    
    // 使用 SharedPreferences 持久化存储
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    }

    actual override suspend fun authenticateWithBiometric(): AuthState {
        Log.d("AuthRepository", "authenticateWithBiometric called")
        currentAuthState = AuthState.Authenticating
        
        return if (!biometricAuth.isAvailable()) {
            Log.d("AuthRepository", "Biometric not available")
            currentAuthState = AuthState.Failed(AuthError.BIOMETRIC_UNAVAILABLE)
            currentAuthState
        } else {
            when (val result = biometricAuth.authenticate("请验证指纹以解锁")) {
                is AuthResult.Success -> {
                    Log.d("AuthRepository", "Biometric auth success")
                    val token = generateToken()
                    currentAuthState = AuthState.Authenticated(token)
                    currentAuthState
                }
                is AuthResult.Failed -> {
                    Log.d("AuthRepository", "Biometric auth failed: ${result.message}")
                    currentAuthState = AuthState.Failed(AuthError.BIOMETRIC_FAILED)
                    currentAuthState
                }
            }
        }
    }

    actual override suspend fun authenticateWithPin(pin: String): AuthState {
        Log.d("AuthRepository", "authenticateWithPin called")
        currentAuthState = AuthState.Authenticating
        
        // 如果还没有设置密码，允许首次设置
        if (!hasPin()) {
            Log.d("AuthRepository", "First time, setting pin")
            setPin(pin)
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            return currentAuthState
        }
        
        val inputHash = hashPin(pin)
        val storedHash = prefs.getString(KEY_PIN_HASH, null)
        return if (inputHash == storedHash) {
            Log.d("AuthRepository", "Pin auth success")
            val token = generateToken()
            currentAuthState = AuthState.Authenticated(token)
            currentAuthState
        } else {
            Log.d("AuthRepository", "Pin auth failed")
            currentAuthState = AuthState.Failed(AuthError.WRONG_PIN)
            currentAuthState
        }
    }

    actual override suspend fun setPin(pin: String) {
        val hash = hashPin(pin)
        prefs.edit().putString(KEY_PIN_HASH, hash).apply()
        Log.d("AuthRepository", "Pin set, hasPin=${hasPin()}")
    }

    actual override suspend fun hasPin(): Boolean {
        val result = prefs.getString(KEY_PIN_HASH, null) != null
        Log.d("AuthRepository", "hasPin=$result")
        return result
    }

    actual override suspend fun verifyPin(pin: String): Boolean {
        val inputHash = hashPin(pin)
        val storedHash = prefs.getString(KEY_PIN_HASH, null)
        return inputHash == storedHash
    }

    actual override suspend fun changePin(oldPin: String, newPin: String): Boolean {
        if (!verifyPin(oldPin)) {
            return false
        }
        setPin(newPin)
        return true
    }

    actual override suspend fun isBiometricAvailable(): Boolean {
        val result = biometricAuth.isAvailable()
        Log.d("AuthRepository", "isBiometricAvailable=$result")
        return result
    }

    actual override suspend fun isBiometricEnabled(): Boolean {
        val result = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        Log.d("AuthRepository", "isBiometricEnabled=$result")
        return result
    }

    actual override suspend fun setBiometricEnabled(enabled: Boolean) {
        Log.d("AuthRepository", "setBiometricEnabled=$enabled")
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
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
