package com.passwordmanager.platform

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

actual class SecureKeyStore {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    actual fun generateKey(alias: String): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val builder = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)

        keyGenerator.init(builder.build())
        return SecretKey(keyGenerator.generateKey())
    }

    actual fun getKey(alias: String): SecretKey? {
        val entry = keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry
        return entry?.secretKey?.let { SecretKey(it) }
    }

    actual fun deleteKey(alias: String) {
        keyStore.deleteEntry(alias)
    }

    actual fun storeKey(alias: String, key: SecretKey) {
        val entry = KeyStore.SecretKeyEntry(key.key)
        keyStore.setEntry(alias, entry, null)
    }

    actual fun deriveKeyFromPin(pin: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(pin.toCharArray(), salt, 100_000, 256)
        val tmp = factory.generateSecret(spec)
        val keyBytes = ByteArray(32)
        System.arraycopy(tmp.encoded, 0, keyBytes, 0, 32)
        return SecretKey(SecretKeySpec(keyBytes, "AES"))
    }
}
