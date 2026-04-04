package com.passwordmanager.domain.usecase

import com.passwordmanager.platform.SecretKey
import com.passwordmanager.platform.SecureKeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey as JavaSecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

actual class CryptoUseCase(private val keyStore: SecureKeyStore) {

    private companion object {
        const val ALGORITHM = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE = 128
        const val PBKDF2_ITERATIONS = 100_000
        const val KEY_SIZE = 256
    }

    actual fun encrypt(plainText: String, key: SecretKey): EncryptedData {
        val cipher = Cipher.getInstance(ALGORITHM)
        val iv = ByteArray(IV_SIZE).also { SecureRandom().nextBytes(it) }
        val spec = GCMParameterSpec(TAG_SIZE, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key.key, spec)
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return EncryptedData(encrypted, iv)
    }

    actual fun decrypt(data: EncryptedData, key: SecretKey): String {
        val cipher = Cipher.getInstance(ALGORITHM)
        val spec = GCMParameterSpec(TAG_SIZE, data.iv)
        cipher.init(Cipher.DECRYPT_MODE, key.key, spec)
        val decrypted = cipher.doFinal(data.data)
        return String(decrypted, Charsets.UTF_8)
    }

    actual fun deriveMasterKey(password: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_SIZE)
        val tmp = factory.generateSecret(spec)
        return SecretKey(SecretKeySpec(tmp.encoded, "AES"))
    }

    actual fun deriveEntryKey(masterKey: SecretKey, entrySalt: ByteArray): SecretKey {
        val mac = javax.crypto.Mac.getInstance("HmacSHA256")
        mac.init(masterKey.key)
        return SecretKey(SecretKeySpec(mac.doFinal(entrySalt), "AES"))
    }

    actual fun generateSalt(length: Int): ByteArray {
        return ByteArray(length).also { SecureRandom().nextBytes(it) }
    }
}
