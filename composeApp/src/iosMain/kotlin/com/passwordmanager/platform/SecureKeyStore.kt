@file:OptIn(ExperimentalForeignApi::class)

package com.passwordmanager.platform

import kotlinx.cinterop.*
import platform.CoreFoundation.CFDictionaryRef
import platform.Foundation.*
import platform.Security.*

actual class SecureKeyStore {

    actual fun generateKey(alias: String): SecretKey {
        val keyData = ByteArray(32)
        keyData.usePinned { pinned ->
            SecRandomCopyBytes(kSecRandomDefault, 32.toULong(), pinned.addressOf(0))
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

        val result = SecItemCopyMatching(query as CFDictionaryRef, null)
        if (result != null) {
            val data = result as? NSData
            if (data != null) {
                val bytes = ByteArray(data.length.toInt())
                bytes.usePinned { pinned ->
                    data.getBytes(pinned.addressOf(0), data.length)
                }
                return SecretKey(bytes)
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

    actual fun deriveKeyFromPin(pin: String, salt: ByteArray): SecretKey {
        val derivedKey = pbkdf2HmacSha256(pin.encodeToByteArray(), salt, 100_000, 32)
        return SecretKey(derivedKey)
    }

    private fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        val hmac = HmacSha256(password)
        val hashLen = 32
        val blocks = (keyLength + hashLen - 1) / hashLen
        val result = ByteArray(keyLength)

        for (i in 1..blocks) {
            val intBlock = byteArrayOf(
                (i shr 24).toByte(),
                (i shr 16).toByte(),
                (i shr 8).toByte(),
                i.toByte()
            )
            var u = hmac.doFinal(salt + intBlock)
            val t = u.copyOf()

            repeat(iterations - 1) {
                u = hmac.doFinal(u)
                for (k in t.indices) {
                    t[k] = (t[k].toInt() xor u[k].toInt()).toByte()
                }
            }

            val offset = (i - 1) * hashLen
            val len = minOf(hashLen, keyLength - offset)
            t.copyInto(result, offset, 0, len)
        }

        return result
    }
}

private fun ByteArray.toNSData(): NSData {
    return usePinned { pinned ->
        NSData.dataWithBytes(pinned.addressOf(0), this.size.toULong())
    }
}

private class HmacSha256(private val key: ByteArray) {
    private val ipad: ByteArray
    private val opad: ByteArray

    init {
        val k = if (key.size > 64) sha256(key) else key.copyOf()
        if (k.size < 64) {
            for (i in k.size until 64) {
                k[i] = 0
            }
        }

        ipad = ByteArray(64)
        opad = ByteArray(64)
        for (i in 0 until 64) {
            ipad[i] = (k[i].toInt() xor 0x36).toByte()
            opad[i] = (k[i].toInt() xor 0x5c).toByte()
        }
    }

    fun doFinal(data: ByteArray): ByteArray {
        val innerHash = sha256(ipad + data)
        return sha256(opad + innerHash)
    }
}

private fun sha256(data: ByteArray): ByteArray {
    return Sha256().digest(data)
}

private class Sha256 {
    private val h = intArrayOf(
        0x6a09e667.toInt(), 0xbb67ae85.toInt(), 0x3c6ef372.toInt(), 0xa54ff53a.toInt(),
        0x510e527f.toInt(), 0x9b05688c.toInt(), 0x1f83d9ab.toInt(), 0x5be0cd19.toInt()
    )

    private val k = intArrayOf(
        0x428a2f98.toInt(), 0x71374491.toInt(), 0xb5c0fbcf.toInt(), 0xe9b5dba5.toInt(),
        0x3956c25b.toInt(), 0x59f111f1.toInt(), 0x923f82a4.toInt(), 0xab1c5ed5.toInt(),
        0xd807aa98.toInt(), 0x12835b01.toInt(), 0x243185be.toInt(), 0x550c7dc3.toInt(),
        0x72be5d74.toInt(), 0x80deb1fe.toInt(), 0x9bdc06a7.toInt(), 0xc19bf174.toInt(),
        0xe49b69c1.toInt(), 0xefbe4786.toInt(), 0x0fc19dc6.toInt(), 0x240ca1cc.toInt(),
        0x2de92c6f.toInt(), 0x4a7484aa.toInt(), 0x5cb0a9dc.toInt(), 0x76f988da.toInt(),
        0x983e5152.toInt(), 0xa831c66d.toInt(), 0xb00327c8.toInt(), 0xbf597fc7.toInt(),
        0xc6e00bf3.toInt(), 0xd5a79147.toInt(), 0x06ca6351.toInt(), 0x14292967.toInt(),
        0x27b70a85.toInt(), 0x2e1b2138.toInt(), 0x4d2c6dfc.toInt(), 0x53380d13.toInt(),
        0x650a7354.toInt(), 0x766a0abb.toInt(), 0x81c2c92e.toInt(), 0x92722c85.toInt(),
        0xa2bfe8a1.toInt(), 0xa81a664b.toInt(), 0xc24b8b70.toInt(), 0xc76c51a3.toInt(),
        0xd192e819.toInt(), 0xd6990624.toInt(), 0xf40e3585.toInt(), 0x106aa070.toInt(),
        0x19a4c116.toInt(), 0x1e376c08.toInt(), 0x2748774c.toInt(), 0x34b0bcb5.toInt(),
        0x391c0cb3.toInt(), 0x4ed8aa4a.toInt(), 0x5b9cca4f.toInt(), 0x682e6ff3.toInt(),
        0x748f82ee.toInt(), 0x78a5636f.toInt(), 0x84c87814.toInt(), 0x8cc70208.toInt(),
        0x90befffa.toInt(), 0xa4506ceb.toInt(), 0xbef9a3f7.toInt(), 0xc67178f2.toInt()
    )

    fun digest(data: ByteArray): ByteArray {
        val padded = pad(data)
        val blocks = padded.size / 64

        for (i in 0 until blocks) {
            val block = IntArray(16)
            for (j in 0 until 16) {
                val offset = i * 64 + j * 4
                block[j] = ((padded[offset].toInt() and 0xFF) shl 24) or
                    ((padded[offset + 1].toInt() and 0xFF) shl 16) or
                    ((padded[offset + 2].toInt() and 0xFF) shl 8) or
                    (padded[offset + 3].toInt() and 0xFF)
            }
            processBlock(block)
        }

        val result = ByteArray(32)
        for (i in 0 until 8) {
            result[i * 4] = (h[i] ushr 24).toByte()
            result[i * 4 + 1] = (h[i] ushr 16).toByte()
            result[i * 4 + 2] = (h[i] ushr 8).toByte()
            result[i * 4 + 3] = h[i].toByte()
        }
        return result
    }

    private fun pad(data: ByteArray): ByteArray {
        val bitLen = data.size.toLong() * 8
        val padLen = if ((data.size + 1) % 64 < 56) {
            64 - (data.size % 64)
        } else {
            128 - (data.size % 64)
        }

        val padded = ByteArray(data.size + padLen)
        data.copyInto(padded)
        padded[data.size] = 0x80.toByte()

        val lenOffset = padded.size - 8
        for (i in 0 until 8) {
            padded[lenOffset + i] = (bitLen ushr (56 - i * 8)).toByte()
        }

        return padded
    }

    private fun processBlock(block: IntArray) {
        val w = IntArray(64)
        for (i in 0 until 16) w[i] = block[i]

        for (i in 16 until 64) {
            val s0 = rotr(w[i - 15], 7) xor rotr(w[i - 15], 18) xor (w[i - 15] ushr 3)
            val s1 = rotr(w[i - 2], 17) xor rotr(w[i - 2], 19) xor (w[i - 2] ushr 10)
            w[i] = w[i - 16] + s0 + w[i - 7] + s1
        }

        var a = h[0]
        var b = h[1]
        var c = h[2]
        var d = h[3]
        var e = h[4]
        var f = h[5]
        var g = h[6]
        var hh = h[7]

        for (i in 0 until 64) {
            val S1 = rotr(e, 6) xor rotr(e, 11) xor rotr(e, 25)
            val ch = (e and f) xor (e.inv() and g)
            val temp1 = hh + S1 + ch + k[i] + w[i]
            val S0 = rotr(a, 2) xor rotr(a, 13) xor rotr(a, 22)
            val maj = (a and b) xor (a and c) xor (b and c)
            val temp2 = S0 + maj

            hh = g
            g = f
            f = e
            e = d + temp1
            d = c
            c = b
            b = a
            a = temp1 + temp2
        }

        h[0] += a
        h[1] += b
        h[2] += c
        h[3] += d
        h[4] += e
        h[5] += f
        h[6] += g
        h[7] += hh
    }

    private fun rotr(x: Int, n: Int): Int = (x ushr n) or (x shl (32 - n))
}
