package com.passwordmanager.domain.usecase

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
internal object PasswordQrPayload {
    private const val PREFIX = "password-manager:1:"
    private const val MAX_PASSWORD_BYTES = 1024
    private const val MAX_ENCODED_LENGTH = ((MAX_PASSWORD_BYTES + 2) / 3) * 4

    fun encode(password: String): String? {
        if (password.isBlank() || password.length > MAX_PASSWORD_BYTES) return null
        val bytes = runCatching { password.encodeToByteArray(throwOnInvalidSequence = true) }.getOrNull()
            ?: return null
        return try {
            if (bytes.size <= MAX_PASSWORD_BYTES) PREFIX + Base64.UrlSafe.encode(bytes) else null
        } finally {
            bytes.fill(0)
        }
    }

    fun decode(text: String): String? {
        if (!text.startsWith(PREFIX) || text.length > PREFIX.length + MAX_ENCODED_LENGTH) return null
        val encoded = text.substring(PREFIX.length)
        val bytes = try {
            Base64.UrlSafe.decode(encoded)
        } catch (_: IllegalArgumentException) {
            return null
        }
        return try {
            if (bytes.size > MAX_PASSWORD_BYTES || Base64.UrlSafe.encode(bytes) != encoded) return null
            runCatching { bytes.decodeToString(throwOnInvalidSequence = true) }.getOrNull()?.takeUnless { it.isBlank() }
        } finally {
            bytes.fill(0)
        }
    }
}
