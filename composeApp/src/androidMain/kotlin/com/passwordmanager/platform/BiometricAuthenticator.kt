package com.passwordmanager.platform

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual class BiometricAuthenticator(private val context: Context) {

    actual suspend fun isAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        
        // 支持多种生物识别类型
        val result = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        
        Log.d("BiometricAuth", "canAuthenticate result: $result")
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    actual suspend fun authenticate(reason: String): AuthResult {
        return suspendCancellableCoroutine { continuation ->
            val activity = context as? FragmentActivity
                ?: return@suspendCancellableCoroutine continuation.resume(
                    AuthResult.Failed(-1, "Activity not available")
                )

            val executor = ContextCompat.getMainExecutor(context)
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    Log.d("BiometricAuth", "Authentication succeeded")
                    continuation.resume(AuthResult.Success)
                }

                override fun onAuthenticationError(code: Int, msg: CharSequence) {
                    Log.d("BiometricAuth", "Authentication error: $code - $msg")
                    continuation.resume(AuthResult.Failed(code, msg.toString()))
                }

                override fun onAuthenticationFailed() {
                    Log.d("BiometricAuth", "Authentication failed")
                    // Authentication failed, but can retry
                }
            }

            val biometricPrompt = BiometricPrompt(activity, executor, callback)

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("身份验证")
                .setSubtitle(reason)
                .setNegativeButtonText("取消")
                .setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
                )
                .build()

            biometricPrompt.authenticate(promptInfo)
        }
    }
}
