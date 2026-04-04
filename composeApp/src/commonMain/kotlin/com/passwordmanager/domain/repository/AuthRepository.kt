package com.passwordmanager.domain.repository

import com.passwordmanager.domain.model.AuthState

interface AuthRepository {
    suspend fun authenticateWithBiometric(): AuthState
    suspend fun authenticateWithPin(pin: String): AuthState
    suspend fun setPin(pin: String)
    suspend fun hasPin(): Boolean
    suspend fun verifyPin(pin: String): Boolean
    suspend fun changePin(oldPin: String, newPin: String): Boolean
    suspend fun isBiometricAvailable(): Boolean
    suspend fun isBiometricEnabled(): Boolean
    suspend fun setBiometricEnabled(enabled: Boolean)
    fun getAuthState(): AuthState
    fun setAuthState(state: AuthState)
    suspend fun logout()
}
