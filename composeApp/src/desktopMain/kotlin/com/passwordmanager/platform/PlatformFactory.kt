package com.passwordmanager.platform

import com.passwordmanager.data.repository.AuthRepositoryImpl
import com.passwordmanager.domain.repository.AuthRepository

actual fun createBiometricAuthenticator(): BiometricAuthenticator {
    return BiometricAuthenticator()
}

actual fun createSecureKeyStore(): SecureKeyStore {
    return SecureKeyStore()
}

actual fun createPlatformFileSystem(): PlatformFileSystem {
    return PlatformFileSystem()
}

actual fun createAuthRepository(biometricAuth: BiometricAuthenticator, keyStore: SecureKeyStore): AuthRepository {
    return AuthRepositoryImpl(biometricAuth, keyStore, createPlatformFileSystem())
}
