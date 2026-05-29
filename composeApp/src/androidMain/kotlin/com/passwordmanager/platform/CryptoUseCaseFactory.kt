package com.passwordmanager.platform

import android.content.Context
import com.passwordmanager.domain.usecase.CryptoUseCase
import com.passwordmanager.platform.SecureKeyStore
import org.koin.core.context.GlobalContext

actual fun createCryptoUseCase(keyStore: SecureKeyStore): CryptoUseCase {
    return CryptoUseCase(keyStore)
}
