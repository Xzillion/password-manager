package com.passwordmanager.domain.usecase

import com.passwordmanager.platform.SecretKey

expect class CryptoUseCase {
    fun encrypt(plainText: String, key: SecretKey): EncryptedData
    fun decrypt(data: EncryptedData, key: SecretKey): String
    fun deriveMasterKey(password: String, salt: ByteArray): SecretKey
    fun deriveEntryKey(masterKey: SecretKey, entrySalt: ByteArray): SecretKey
    fun generateSalt(length: Int = 32): ByteArray
}

data class EncryptedData(val data: ByteArray, val iv: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as EncryptedData
        return data.contentEquals(other.data) && iv.contentEquals(other.iv)
    }

    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + iv.contentHashCode()
        return result
    }
}
