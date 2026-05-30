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
        return id == other.id &&
            title == other.title &&
            username == other.username &&
            encryptedPassword.contentEquals(other.encryptedPassword) &&
            encryptedPasswordIv.contentEquals(other.encryptedPasswordIv) &&
            url == other.url &&
            notes == other.notes &&
            salt.contentEquals(other.salt) &&
            category == other.category &&
            createdAt == other.createdAt &&
            updatedAt == other.updatedAt
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + username.hashCode()
        result = 31 * result + encryptedPassword.contentHashCode()
        result = 31 * result + encryptedPasswordIv.contentHashCode()
        result = 31 * result + (url?.hashCode() ?: 0)
        result = 31 * result + (notes?.hashCode() ?: 0)
        result = 31 * result + salt.contentHashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + updatedAt.hashCode()
        return result
    }
}
