@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.AuthError
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.platform.BiometricAuthenticator
import com.passwordmanager.platform.SecureKeyStore
import kotlinx.cinterop.*
import platform.Foundation.NSUserDefaults
import platform.Security.*

actual class AuthRepositoryImpl(
    private val biometricAuth: BiometricAuthenticator,
    private val keyStore: SecureKeyStore
) : AuthRepository {

    private var currentAuthState: AuthState = AuthState.Idle
    private var pinSalt: ByteArray? = null
    private var pinVerification: ByteArray? = null
    private var pinIterations: Int = LEGACY_PIN_ITERATIONS
    private var biometricEnabled: Boolean = false

    init {
        loadPersistedAuthState()
    }

    companion object {
        private const val KEY_PIN_SALT = "passwordmanager.auth.pin_salt"
        private const val KEY_PIN_VERIFICATION = "passwordmanager.auth.pin_verification"
        private const val KEY_PIN_ITERATIONS = "passwordmanager.auth.pin_iterations"
        private const val KEY_BIOMETRIC_ENABLED = "passwordmanager.auth.biometric_enabled"
        private const val CURRENT_PIN_ITERATIONS = 30_000
        private const val LEGACY_PIN_ITERATIONS = 100_000
    }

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
        val salt = runStep("generate salt") {
            ByteArray(32).also { bytes ->
                bytes.usePinned { pinned ->
                    SecRandomCopyBytes(kSecRandomDefault, 32.toULong(), pinned.addressOf(0))
                }
            }
        }
        val derivedKey = runStep("derive pin key") {
            keyStore.deriveKeyFromPin(pin, salt, CURRENT_PIN_ITERATIONS)
        }

        runStep("save pin state") {
            pinSalt = salt
            pinVerification = derivedKey.data.copyOf(16)
            pinIterations = CURRENT_PIN_ITERATIONS
            persistPinState()
        }
    }

    actual override suspend fun hasPin(): Boolean {
        return pinSalt != null
    }

    actual override suspend fun verifyPin(pin: String): Boolean {
        val salt = pinSalt ?: return false
        val storedVerification = pinVerification ?: return false
        if (matchesPin(pin, salt, storedVerification, pinIterations)) {
            if (pinIterations != CURRENT_PIN_ITERATIONS) {
                setPin(pin)
            }
            return true
        }

        if (pinIterations != LEGACY_PIN_ITERATIONS && matchesPin(pin, salt, storedVerification, LEGACY_PIN_ITERATIONS)) {
            setPin(pin)
            return true
        }

        return false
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
        NSUserDefaults.standardUserDefaults.setBool(enabled, KEY_BIOMETRIC_ENABLED)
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

    private fun loadPersistedAuthState() {
        val defaults = NSUserDefaults.standardUserDefaults
        pinSalt = defaults.stringForKey(KEY_PIN_SALT)?.hexToByteArray()
        pinVerification = defaults.stringForKey(KEY_PIN_VERIFICATION)?.hexToByteArray()
        pinIterations = defaults.stringForKey(KEY_PIN_ITERATIONS)?.toIntOrNull()
            ?: LEGACY_PIN_ITERATIONS
        biometricEnabled = defaults.boolForKey(KEY_BIOMETRIC_ENABLED)

        if (pinSalt == null || pinVerification == null) {
            pinSalt = null
            pinVerification = null
        }
    }

    private fun persistPinState() {
        val salt = pinSalt ?: return
        val verification = pinVerification ?: return
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.setObject(salt.toHexString(), KEY_PIN_SALT)
        defaults.setObject(verification.toHexString(), KEY_PIN_VERIFICATION)
        defaults.setObject(pinIterations.toString(), KEY_PIN_ITERATIONS)
    }

    private fun matchesPin(
        pin: String,
        salt: ByteArray,
        storedVerification: ByteArray,
        iterations: Int
    ): Boolean {
        val derivedKey = keyStore.deriveKeyFromPin(pin, salt, iterations)
        val verificationData = derivedKey.data.copyOf(16)
        return verificationData.contentEquals(storedVerification)
    }

    private inline fun <T> runStep(step: String, block: () -> T): T {
        return try {
            block()
        } catch (e: Throwable) {
            throw IllegalStateException(
                "iOS setPin failed at $step: ${e.message ?: e::class.simpleName ?: "unknown"}",
                e
            )
        }
    }
}

private fun ByteArray.toHexString(): String =
    joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }

private fun String.hexToByteArray(): ByteArray? {
    if (length % 2 != 0) return null
    return try {
        ByteArray(length / 2) { index ->
            substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    } catch (_: NumberFormatException) {
        null
    }
}
