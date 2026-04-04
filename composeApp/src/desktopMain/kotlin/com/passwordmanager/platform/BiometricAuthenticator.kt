package com.passwordmanager.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual class BiometricAuthenticator {

    actual suspend fun isAvailable(): Boolean {
        // Desktop platforms don't have standard biometric support
        // Could integrate with Windows Hello or macOS Touch ID via JNI/JNA
        return false
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        // Desktop fallback: return success for PIN-based auth
        // In production, this would show a PIN dialog
        return AuthResult.Success
    }
}
