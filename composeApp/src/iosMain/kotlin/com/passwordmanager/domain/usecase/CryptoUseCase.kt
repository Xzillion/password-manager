@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.domain.usecase

import com.passwordmanager.platform.SecretKey
import kotlinx.cinterop.*
import platform.Foundation.*
import platform.Security.*

actual class CryptoUseCase(private val keyStore: com.passwordmanager.platform.SecureKeyStore) {

    actual fun encrypt(plainText: String, key: SecretKey): EncryptedData {
        val plainData = plainText.encodeToByteArray()
        val iv = generateRandomBytes(12)
        val (encrypted, tag) = aesGcmEncrypt(plainData, key.data, iv)
        return EncryptedData(encrypted + tag, iv)
    }

    actual fun decrypt(data: EncryptedData, key: SecretKey): String {
        val ciphertext = data.data.copyOf(data.data.size - 16)
        val tag = data.data.copyOfRange(data.data.size - 16, data.data.size)
        val decrypted = aesGcmDecrypt(ciphertext, tag, key.data, data.iv)
        return decrypted.decodeToString()
    }

    actual fun deriveMasterKey(password: String, salt: ByteArray): SecretKey {
        val derivedKey = pbkdf2HmacSha256(password.encodeToByteArray(), salt, 100_000, 32)
        return SecretKey(derivedKey)
    }

    actual fun deriveEntryKey(masterKey: SecretKey, entrySalt: ByteArray): SecretKey {
        val hmac = HmacSha256(masterKey.data)
        val result = hmac.doFinal(entrySalt)
        return SecretKey(result)
    }

    actual fun generateSalt(length: Int): ByteArray {
        return generateRandomBytes(length)
    }

    private fun generateRandomBytes(length: Int): ByteArray {
        val bytes = ByteArray(length)
        bytes.usePinned { pinned ->
            SecRandomCopyBytes(kSecRandomDefault, length.toULong(), pinned.addressOf(0))
        }
        return bytes
    }

    private fun xorBytes(a: ByteArray, b: ByteArray): ByteArray {
        val result = ByteArray(a.size)
        for (i in a.indices) {
            result[i] = (a[i].toInt() xor b[i].toInt()).toByte()
        }
        return result
    }

    private fun aesGcmEncrypt(plaintext: ByteArray, key: ByteArray, iv: ByteArray): Pair<ByteArray, ByteArray> {
        val aes = Aes(key)
        val counter = iv.copyOf(16)
        counter[15] = 1

        val ciphertext = ByteArray(plaintext.size)
        var ghash = ByteArray(16)

        for (i in plaintext.indices step 16) {
            incCounter(counter)
            val keyStream = aes.encryptBlock(counter)
            val blockLen = minOf(16, plaintext.size - i)
            for (j in 0 until blockLen) {
                ciphertext[i + j] = (plaintext[i + j].toInt() xor keyStream[j].toInt()).toByte()
            }
            val paddedBlock = ciphertext.copyOfRange(i, i + blockLen) + ByteArray(16 - blockLen)
            ghash = ghashMultiply(xorBytes(ghash, paddedBlock), aes.h)
        }

        val lenBlock = ByteArray(16)
        lenBlock[12] = (iv.size.toLong() * 8 ushr 24).toByte()
        lenBlock[13] = (iv.size.toLong() * 8 ushr 16).toByte()
        lenBlock[14] = (iv.size.toLong() * 8 ushr 8).toByte()
        lenBlock[15] = (iv.size.toLong() * 8).toByte()

        incCounter(counter)
        val tagKey = aes.encryptBlock(counter)
        val tag = ghashMultiply(xorBytes(ghash, lenBlock), aes.h)
        val authTag = ByteArray(16)
        for (i in 0 until 16) {
            authTag[i] = (tag[i].toInt() xor tagKey[i].toInt()).toByte()
        }

        return ciphertext to authTag
    }

    private fun aesGcmDecrypt(ciphertext: ByteArray, tag: ByteArray, key: ByteArray, iv: ByteArray): ByteArray {
        val aes = Aes(key)
        val counter = iv.copyOf(16)
        counter[15] = 1

        val plaintext = ByteArray(ciphertext.size)
        var ghash = ByteArray(16)

        for (i in ciphertext.indices step 16) {
            incCounter(counter)
            val keyStream = aes.encryptBlock(counter)
            val blockLen = minOf(16, ciphertext.size - i)
            for (j in 0 until blockLen) {
                plaintext[i + j] = (ciphertext[i + j].toInt() xor keyStream[j].toInt()).toByte()
            }
            val paddedBlock = ciphertext.copyOfRange(i, i + blockLen) + ByteArray(16 - blockLen)
            ghash = ghashMultiply(xorBytes(ghash, paddedBlock), aes.h)
        }

        val lenBlock = ByteArray(16)
        lenBlock[12] = (iv.size.toLong() * 8 ushr 24).toByte()
        lenBlock[13] = (iv.size.toLong() * 8 ushr 16).toByte()
        lenBlock[14] = (iv.size.toLong() * 8 ushr 8).toByte()
        lenBlock[15] = (iv.size.toLong() * 8).toByte()

        incCounter(counter)
        val tagKey = aes.encryptBlock(counter)
        val computedTag = ghashMultiply(xorBytes(ghash, lenBlock), aes.h)
        for (i in 0 until 16) {
            if (computedTag[i] != (tag[i].toInt() xor tagKey[i].toInt()).toByte()) {
                throw RuntimeException("Authentication tag mismatch")
            }
        }

        return plaintext
    }

    private fun incCounter(counter: ByteArray) {
        for (i in 15 downTo 0) {
            counter[i] = (counter[i].toInt() + 1).toByte()
            if (counter[i] != 0.toByte()) break
        }
    }

    private fun ghashMultiply(x: ByteArray, y: ByteArray): ByteArray {
        var z = ByteArray(16)
        var v = y.copyOf()

        for (i in 0 until 128) {
            if ((x[i / 8].toInt() and (0x80 ushr (i % 8))) != 0) {
                z = xorBytes(z, v)
            }
            val bit = v[15].toInt() and 0x01
            v = shiftRight(v)
            if (bit != 0) {
                v[0] = (v[0].toInt() xor 0xe1).toByte()
            }
        }

        return z
    }

    private fun shiftRight(block: ByteArray): ByteArray {
        val result = ByteArray(16)
        var carry = 0
        for (i in 15 downTo 0) {
            result[i] = ((block[i].toInt() ushr 1) or carry).toByte()
            carry = (block[i].toInt() and 0x01) shl 7
        }
        return result
    }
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

private class HmacSha256(private val key: ByteArray) {
    private val ipad: ByteArray
    private val opad: ByteArray

    init {
        val k = if (key.size > 64) sha256(key) else key.copyOf()
        if (k.size < 64) {
            for (i in k.size until 64) k[i] = 0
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

private class Aes(private val key: ByteArray) {
    val h: ByteArray
    private val roundKeys: Array<IntArray>

    init {
        val nk = key.size / 4
        val nr = when (nk) {
            4 -> 10
            6 -> 12
            8 -> 14
            else -> throw IllegalArgumentException("Invalid key size")
        }

        roundKeys = Array(nr + 1) { IntArray(4) }
        val w = Array(nk * (nr + 1)) { IntArray(4) }

        for (i in 0 until nk) {
            w[i][0] = key[4 * i].toInt() and 0xFF
            w[i][1] = key[4 * i + 1].toInt() and 0xFF
            w[i][2] = key[4 * i + 2].toInt() and 0xFF
            w[i][3] = key[4 * i + 3].toInt() and 0xFF
        }

        for (i in nk until nk * (nr + 1)) {
            val temp = w[i - 1].copyOf()
            if (i % nk == 0) {
                val t0 = temp[0]
                temp[0] = temp[1]
                temp[1] = temp[2]
                temp[2] = temp[3]
                temp[3] = t0
                temp[0] = sbox[temp[0]]
                temp[1] = sbox[temp[1]]
                temp[2] = sbox[temp[2]]
                temp[3] = sbox[temp[3]]
                temp[0] = temp[0] xor rcon[i / nk]
            } else if (nk > 6 && i % nk == 4) {
                temp[0] = sbox[temp[0]]
                temp[1] = sbox[temp[1]]
                temp[2] = sbox[temp[2]]
                temp[3] = sbox[temp[3]]
            }
            for (j in 0 until 4) {
                w[i][j] = w[i - nk][j] xor temp[j]
            }
        }

        for (r in 0..nr) {
            for (c in 0 until 4) {
                roundKeys[r][c] = (w[r * 4 + c][0] shl 24) or
                    (w[r * 4 + c][1] shl 16) or
                    (w[r * 4 + c][2] shl 8) or
                    w[r * 4 + c][3]
            }
        }

        val zeroBlock = ByteArray(16)
        h = encryptBlock(zeroBlock)
    }

    fun encryptBlock(input: ByteArray): ByteArray {
        val state = Array(4) { IntArray(4) }
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                state[r][c] = input[c * 4 + r].toInt() and 0xFF
            }
        }

        addRoundKey(state, 0)

        for (round in 1 until roundKeys.size - 1) {
            subBytes(state)
            shiftRows(state)
            mixColumns(state)
            addRoundKey(state, round)
        }

        subBytes(state)
        shiftRows(state)
        addRoundKey(state, roundKeys.size - 1)

        val output = ByteArray(16)
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                output[c * 4 + r] = state[r][c].toByte()
            }
        }
        return output
    }

    private fun addRoundKey(state: Array<IntArray>, round: Int) {
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                state[r][c] = state[r][c] xor ((roundKeys[round][c] ushr (24 - r * 8)) and 0xFF)
            }
        }
    }

    private fun subBytes(state: Array<IntArray>) {
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                state[r][c] = sbox[state[r][c]]
            }
        }
    }

    private fun shiftRows(state: Array<IntArray>) {
        val temp = state[1].copyOf()
        state[1][0] = temp[1]
        state[1][1] = temp[2]
        state[1][2] = temp[3]
        state[1][3] = temp[0]

        val t0 = state[2][0]
        val t1 = state[2][1]
        state[2][0] = state[2][2]
        state[2][1] = state[2][3]
        state[2][2] = t0
        state[2][3] = t1

        val t = state[3][0]
        state[3][0] = state[3][3]
        state[3][3] = state[3][2]
        state[3][2] = state[3][1]
        state[3][1] = t
    }

    private fun mixColumns(state: Array<IntArray>) {
        for (c in 0 until 4) {
            val s0 = state[0][c]
            val s1 = state[1][c]
            val s2 = state[2][c]
            val s3 = state[3][c]

            state[0][c] = gmul2(s0) xor gmul3(s1) xor s2 xor s3
            state[1][c] = s0 xor gmul2(s1) xor gmul3(s2) xor s3
            state[2][c] = s0 xor s1 xor gmul2(s2) xor gmul3(s3)
            state[3][c] = gmul3(s0) xor s1 xor s2 xor gmul2(s3)
        }
    }

    private fun gmul2(a: Int): Int {
        val result = a shl 1
        return if (a and 0x80 != 0) result xor 0x1b else result
    }

    private fun gmul3(a: Int): Int = gmul2(a) xor a

    companion object {
        val sbox = intArrayOf(
            0x63, 0x7c, 0x77, 0x7b, 0xf2, 0x6b, 0x6f, 0xc5, 0x30, 0x01, 0x67, 0x2b, 0xfe, 0xd7, 0xab, 0x76,
            0xca, 0x82, 0xc9, 0x7d, 0xfa, 0x59, 0x47, 0xf0, 0xad, 0xd4, 0xa2, 0xaf, 0x9c, 0xa4, 0x72, 0xc0,
            0xb7, 0xfd, 0x93, 0x26, 0x36, 0x3f, 0xf7, 0xcc, 0x34, 0xa5, 0xe5, 0xf1, 0x71, 0xd8, 0x31, 0x15,
            0x04, 0xc7, 0x23, 0xc3, 0x18, 0x96, 0x05, 0x9a, 0x07, 0x12, 0x80, 0xe2, 0xeb, 0x27, 0xb2, 0x75,
            0x09, 0x83, 0x2c, 0x1a, 0x1b, 0x6e, 0x5a, 0xa0, 0x52, 0x3b, 0xd6, 0xb3, 0x29, 0xe3, 0x2f, 0x84,
            0x53, 0xd1, 0x00, 0xed, 0x20, 0xfc, 0xb1, 0x5b, 0x6a, 0xcb, 0xbe, 0x39, 0x4a, 0x4c, 0x58, 0xcf,
            0xd0, 0xef, 0xaa, 0xfb, 0x43, 0x4d, 0x33, 0x85, 0x45, 0xf9, 0x02, 0x7f, 0x50, 0x3c, 0x9f, 0xa8,
            0x51, 0xa3, 0x40, 0x8f, 0x92, 0x9d, 0x38, 0xf5, 0xbc, 0xb6, 0xda, 0x21, 0x10, 0xff, 0xf3, 0xd2,
            0xcd, 0x0c, 0x13, 0xec, 0x5f, 0x97, 0x44, 0x17, 0xc4, 0xa7, 0x7e, 0x3d, 0x64, 0x5d, 0x19, 0x73,
            0x60, 0x81, 0x4f, 0xdc, 0x22, 0x2a, 0x90, 0x88, 0x46, 0xee, 0xb8, 0x14, 0xde, 0x5e, 0x0b, 0xdb,
            0xe0, 0x32, 0x3a, 0x0a, 0x49, 0x06, 0x24, 0x5c, 0xc2, 0xd3, 0xac, 0x62, 0x91, 0x95, 0xe4, 0x79,
            0xe7, 0xc8, 0x37, 0x6d, 0x8d, 0xd5, 0x4e, 0xa9, 0x6c, 0x56, 0xf4, 0xea, 0x65, 0x7a, 0xae, 0x08,
            0xba, 0x78, 0x25, 0x2e, 0x1c, 0xa6, 0xb4, 0xc6, 0xe8, 0xdd, 0x74, 0x1f, 0x4b, 0xbd, 0x8b, 0x8a,
            0x70, 0x3e, 0xb5, 0x66, 0x48, 0x03, 0xf6, 0x0e, 0x61, 0x35, 0x57, 0xb9, 0x86, 0xc1, 0x1d, 0x9e,
            0xe1, 0xf8, 0x98, 0x11, 0x69, 0xd9, 0x8e, 0x94, 0x9b, 0x1e, 0x87, 0xe9, 0xce, 0x55, 0x28, 0xdf,
            0x8c, 0xa1, 0x89, 0x0d, 0xbf, 0xe6, 0x42, 0x68, 0x41, 0x99, 0x2d, 0x0f, 0xb0, 0x54, 0xbb, 0x16
        )

        val rcon = intArrayOf(
            0x00, 0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40, 0x80, 0x1b, 0x36
        )
    }
}
