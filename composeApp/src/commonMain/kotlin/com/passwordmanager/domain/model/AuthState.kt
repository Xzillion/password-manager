package com.passwordmanager.domain.model

sealed class AuthState {
    data object Idle : AuthState()
    data object Authenticating : AuthState()
    data class Authenticated(val token: String) : AuthState()
    data class Failed(val error: AuthError) : AuthState()
}

enum class AuthError {
    BIOMETRIC_UNAVAILABLE,
    BIOMETRIC_FAILED,
    WRONG_PIN,
    LOCKED
}
