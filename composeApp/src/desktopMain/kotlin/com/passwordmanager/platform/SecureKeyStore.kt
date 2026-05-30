package com.passwordmanager.platform

import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

actual class SecureKeyStore {

    private val keyStore = KeyStore.getInstance("JCEKS").apply {
        val keyStoreFile = java.io.File(getKeyStorePath())
        if (keyStoreFile.exists()) {
            keyStoreFile.inputStream().use { load(it, "passwordmanager".toCharArray()) }
        } else {
            load(null, "passwordmanager".toCharArray())
        }
    }

    actual fun generateKey(alias: String): SecretKey {
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(256)
        val key = SecretKey(keyGenerator.generateKey())
        storeKey(alias, key)
        return key
    }

    actual fun getKey(alias: String): SecretKey? {
        val entry = keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry
        return entry?.secretKey?.let { SecretKey(it) }
    }

    actual fun deleteKey(alias: String) {
        keyStore.deleteEntry(alias)
        saveKeyStore()
    }

    actual fun storeKey(alias: String, key: SecretKey) {
        val entry = KeyStore.SecretKeyEntry(key.key)
        keyStore.setEntry(alias, entry, null)
        saveKeyStore()
    }

    actual fun deriveKeyFromPin(pin: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(pin.toCharArray(), salt, 100_000, 256)
        val tmp = factory.generateSecret(spec)
        val keyBytes = ByteArray(32)
        System.arraycopy(tmp.encoded, 0, keyBytes, 0, 32)
        return SecretKey(SecretKeySpec(keyBytes, "AES"))
    }

    private fun saveKeyStore() {
        val keyStoreFile = java.io.File(getKeyStorePath())
        keyStoreFile.parentFile?.mkdirs()
        keyStoreFile.outputStream().use {
            keyStore.store(it, "passwordmanager".toCharArray())
        }
    }

    private fun getKeyStorePath(): String {
        val userHome = System.getProperty("user.home")
        return "$userHome/.passwordmanager/keystore.jceks"
    }
}
