package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.repository.AuthRepository

expect class AuthRepositoryImpl : AuthRepository {
    override suspend fun authenticateWithBiometric(): AuthState
    override suspend fun authenticateWithPin(pin: String): AuthState
    override suspend fun setPin(pin: String)
    override suspend fun hasPin(): Boolean
    override suspend fun verifyPin(pin: String): Boolean
    override suspend fun changePin(oldPin: String, newPin: String): Boolean
    override suspend fun isBiometricAvailable(): Boolean
    override suspend fun isBiometricEnabled(): Boolean
    override suspend fun setBiometricEnabled(enabled: Boolean)
    override fun getAuthState(): AuthState
    override fun setAuthState(state: AuthState)
    override suspend fun logout()
}
