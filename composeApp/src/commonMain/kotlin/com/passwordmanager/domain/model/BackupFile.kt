package com.passwordmanager.domain.model

import kotlinx.serialization.Serializable

data class BackupFile(
    val fileName: String,
    val encryptedData: ByteArray,
    val iv: ByteArray,
    val salt: ByteArray,
    val createdAt: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as BackupFile
        return fileName == other.fileName
    }

    override fun hashCode(): Int = fileName.hashCode()
}

@Serializable
data class BackupMeta(
    val version: String,
    val entriesCount: Int,
    val createdAt: Long,
    val checksum: String
)

sealed class BackupResult {
    data class Success(val fileName: String, val entriesCount: Int) : BackupResult()
    data class Error(val message: String) : BackupResult()
}

sealed class RestoreResult {
    data class Success(val entriesCount: Int) : RestoreResult()
    data class Error(val message: String) : RestoreResult()
}

enum class PasswordStrength {
    WEAK,
    MEDIUM,
    STRONG,
    VERY_STRONG
}
