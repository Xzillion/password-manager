package com.passwordmanager.platform

import platform.Security.*
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes
import kotlinx.cinterop.*

actual class SecureKeyStore {

    actual fun generateKey(alias: String): SecretKey {
        val keyData = ByteArray(32).also {
            SecRandomCopyBytes(kSecRandomDefault, 32.toULong(), it.refTo(0).getPointer(this))
        }
        
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to alias,
            kSecValueData to keyData.toNSData(),
            kSecAttrAccessible to kSecAttrAccessibleWhenUnlockedThisDeviceOnly
        )
        
        SecItemDelete(query as CFDictionaryRef)
        SecItemAdd(query as CFDictionaryRef, null)
        
        return SecretKey(keyData)
    }

    actual fun getKey(alias: String): SecretKey? {
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to alias,
            kSecReturnData to true
        )
        
        memScoped {
            val result = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query as CFDictionaryRef, result.ptr)
            
            if (status == errSecSuccess) {
                val data = result.value as? NSData
                if (data != null) {
                    val bytes = ByteArray(data.length.toInt())
                    data.getBytes(bytes.refTo(0).getPointer(this), data.length)
                    return SecretKey(bytes)
                }
            }
        }
        
        return null
    }

    actual fun deleteKey(alias: String) {
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to alias
        )
        SecItemDelete(query as CFDictionaryRef)
    }

    actual fun storeKey(alias: String, key: SecretKey) {
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to alias,
            kSecValueData to key.data.toNSData(),
            kSecAttrAccessible to kSecAttrAccessibleWhenUnlockedThisDeviceOnly
        )
        
        SecItemDelete(query as CFDictionaryRef)
        SecItemAdd(query as CFDictionaryRef, null)
    }
}

private fun ByteArray.toNSData(): NSData {
    return NSData.dataWithBytes(this.refTo(0), this.size.toULong())
}
