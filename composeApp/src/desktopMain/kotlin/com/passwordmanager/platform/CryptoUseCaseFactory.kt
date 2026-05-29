package com.passwordmanager.platform

import com.passwordmanager.domain.usecase.CryptoUseCase
import com.passwordmanager.platform.SecureKeyStore

actual fun createCryptoUseCase(keyStore: SecureKeyStore): CryptoUseCase {
    return CryptoUseCase(keyStore)
}
