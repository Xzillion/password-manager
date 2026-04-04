package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.repository.AuthRepository

class AuthenticateUseCase(private val authRepository: AuthRepository) {

    suspend fun authenticateWithBiometric(): AuthState {
        if (!authRepository.isBiometricAvailable()) {
            return AuthState.Failed(com.passwordmanager.domain.model.AuthError.BIOMETRIC_UNAVAILABLE)
        }
        return authRepository.authenticateWithBiometric()
    }

    suspend fun authenticateWithPin(pin: String): AuthState {
        return authRepository.authenticateWithPin(pin)
    }

    suspend fun isBiometricAvailable(): Boolean {
        return authRepository.isBiometricAvailable()
    }

    suspend fun isBiometricEnabled(): Boolean {
        return authRepository.isBiometricEnabled()
    }

    suspend fun hasPin(): Boolean {
        return authRepository.hasPin()
    }

    suspend fun setPin(pin: String) {
        authRepository.setPin(pin)
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        authRepository.setBiometricEnabled(enabled)
    }

    suspend fun verifyPin(pin: String): Boolean {
        return authRepository.verifyPin(pin)
    }

    suspend fun changePin(oldPin: String, newPin: String): Boolean {
        return authRepository.changePin(oldPin, newPin)
    }

    suspend fun logout() {
        authRepository.logout()
    }
}
