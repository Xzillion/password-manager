@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.platform

import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import kotlinx.cinterop.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual class BiometricAuthenticator {

    actual suspend fun isAvailable(): Boolean {
        val context = LAContext()
        return context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, null)
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            val context = LAContext()

            context.evaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                localizedReason = reason
            ) { success, error ->
                if (success) {
                    continuation.resume(AuthResult.Success)
                } else {
                    val errorMessage = error?.localizedDescription ?: "Authentication failed"
                    continuation.resume(AuthResult.Failed(-1, errorMessage))
                }
            }
        }
    }
}
