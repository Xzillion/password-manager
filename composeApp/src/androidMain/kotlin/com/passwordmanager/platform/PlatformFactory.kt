package com.passwordmanager.platform

import android.content.Context
import com.passwordmanager.data.repository.AuthRepositoryImpl
import com.passwordmanager.domain.repository.AuthRepository
import org.koin.java.KoinJavaComponent.getKoin

actual fun createBiometricAuthenticator(): BiometricAuthenticator {
    val context: Context = getKoin().get()
    return BiometricAuthenticator(context)
}

actual fun createSecureKeyStore(): SecureKeyStore {
    return SecureKeyStore()
}

actual fun createPlatformFileSystem(): PlatformFileSystem {
    val context: Context = getKoin().get()
    return PlatformFileSystem(context)
}

actual fun createAuthRepository(biometricAuth: BiometricAuthenticator, keyStore: SecureKeyStore): AuthRepository {
    val context: Context = getKoin().get()
    return AuthRepositoryImpl(context, biometricAuth, keyStore)
}
