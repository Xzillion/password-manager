package com.passwordmanager.di

import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.domain.repository.AuthRepository
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.domain.usecase.PasswordGeneratorUseCase
import com.passwordmanager.domain.usecase.BackupUseCase
import com.passwordmanager.data.repository.PasswordRepositoryImpl
import com.passwordmanager.data.repository.AuthRepositoryImpl
import com.passwordmanager.data.local.dao.PasswordDao
import com.passwordmanager.platform.createBiometricAuthenticator
import com.passwordmanager.platform.createSecureKeyStore
import com.passwordmanager.platform.createPlatformFileSystem
import com.passwordmanager.platform.createAuthRepository
import com.passwordmanager.platform.createCryptoUseCase
import com.passwordmanager.platform.createScreenCaptureProtection
import com.passwordmanager.platform.createClipboardManager
import com.passwordmanager.platform.createDatabaseDriver
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    // Platform
    single { createBiometricAuthenticator() }
    single { createSecureKeyStore() }
    single { createPlatformFileSystem() }
    single { createScreenCaptureProtection() }
    single { createClipboardManager() }
    single { createDatabaseDriver() }

    // Data Sources
    singleOf(::PasswordDao)

    // Repositories
    single<PasswordRepository> { PasswordRepositoryImpl(get()) }
    single<AuthRepository> { createAuthRepository(get(), get()) }

    // UseCases
    single { createCryptoUseCase(get()) }
    singleOf(::AuthenticateUseCase)
    singleOf(::PasswordGeneratorUseCase)
    single { BackupUseCase(get(), get(), get()) }
}
