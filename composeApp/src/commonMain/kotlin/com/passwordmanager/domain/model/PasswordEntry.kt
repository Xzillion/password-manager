package com.passwordmanager.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PasswordEntry(
    val id: String,
    val title: String,
    val username: String,
    val encryptedPassword: ByteArray,
    val encryptedPasswordIv: ByteArray,
    val url: String?,
    val notes: String?,
    val salt: ByteArray,
    val category: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as PasswordEntry
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
