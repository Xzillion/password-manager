package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.BackupMeta
import com.passwordmanager.domain.model.BackupResult
import com.passwordmanager.domain.model.RestoreResult
import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.platform.PlatformFileSystem
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

class BackupUseCase(
    private val repository: PasswordRepository,
    private val fileSystem: PlatformFileSystem,
    private val cryptoUseCase: CryptoUseCase
) {

    suspend fun createBackup(backupPassword: String): BackupResult {
        return try {
            val entries = repository.getAllEntries()
            val json = Json.encodeToString(entries)

            val salt = cryptoUseCase.generateSalt()
            val iv = Random.nextBytes(12)
            val encryptedData = encryptBackupPayload(json.encodeToByteArray(), backupPassword, salt, iv)

            val timestamp = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
            val fileName = "backup_${timestamp}.enc"
            val backupDir = fileSystem.getBackupPath()

            val meta = BackupMeta(
                version = "1.0",
                entriesCount = entries.size,
                createdAt = timestamp,
                checksum = computeChecksum(encryptedData)
            )

            val backupContent = buildBackupFile(meta, encryptedData, iv, salt)
            fileSystem.writeFile("$backupDir/$fileName", backupContent)

            BackupResult.Success(fileName, entries.size)
        } catch (_: Throwable) {
            BackupResult.Error("备份失败，请稍后重试")
        }
    }

    suspend fun restoreBackup(filePath: String, backupPassword: String): RestoreResult {
        return try {
            val raw = fileSystem.readFile(filePath)
            val (meta, encryptedData, iv, salt) = parseBackupFile(raw)

            if (computeChecksum(encryptedData) != meta.checksum) {
                return RestoreResult.Error("备份文件损坏")
            }

            val decrypted = decryptBackupPayload(encryptedData, backupPassword, salt, iv)

            val entries = try {
                Json.decodeFromString<List<PasswordEntry>>(decrypted)
            } catch (e: SerializationException) {
                throw BackupPasswordOrContentException(e)
            } catch (e: IllegalArgumentException) {
                throw BackupPasswordOrContentException(e)
            }
            repository.restoreEntries(entries)

            RestoreResult.Success(entries.size)
        } catch (e: Throwable) {
            RestoreResult.Error(restoreFailureMessage(e))
        }
    }

    fun listBackups(): List<String> {
        val backupDir = fileSystem.getBackupPath()
        return fileSystem.listFiles(backupDir).filter { it.endsWith(".enc") }
    }

    private fun buildBackupFile(
        meta: BackupMeta,
        encryptedData: ByteArray,
        iv: ByteArray,
        salt: ByteArray
    ): ByteArray {
        val metaJson = Json.encodeToString(meta).encodeToByteArray()
        val metaSize = metaJson.size

        return ByteArray(4 + metaSize + encryptedData.size + iv.size + salt.size).apply {
            var offset = 0

            // Meta size (4 bytes)
            writeInt(this, offset, metaSize)
            offset += 4

            // Meta data
            metaJson.copyInto(this, offset)
            offset += metaSize

            // Encrypted data
            encryptedData.copyInto(this, offset)
            offset += encryptedData.size

            // IV
            iv.copyInto(this, offset)
            offset += iv.size

            // Salt
            salt.copyInto(this, offset)
        }
    }

    private fun parseBackupFile(data: ByteArray): BackupParseResult {
        if (data.size < BACKUP_HEADER_SIZE + BACKUP_IV_SIZE + BACKUP_SALT_SIZE) {
            throw BackupFormatException()
        }

        var offset = 0

        // Meta size
        val metaSize = readInt(data, offset)
        offset += 4
        if (metaSize <= 0 || metaSize > data.size - offset - BACKUP_IV_SIZE - BACKUP_SALT_SIZE) {
            throw BackupFormatException()
        }

        // Meta data
        val metaJson = data.sliceArray(offset until offset + metaSize)
        val meta = runCatching { Json.decodeFromString<BackupMeta>(metaJson.decodeToString()) }
            .getOrElse { throw BackupFormatException(it) }
        offset += metaSize

        // Encrypted data size (calculated)
        val encryptedSize = data.size - offset - BACKUP_IV_SIZE - BACKUP_SALT_SIZE
        if (encryptedSize <= 0) {
            throw BackupFormatException()
        }

        // Encrypted data
        val encryptedData = data.sliceArray(offset until offset + encryptedSize)
        offset += encryptedSize

        // IV
        val iv = data.sliceArray(offset until offset + BACKUP_IV_SIZE)
        offset += BACKUP_IV_SIZE

        // Salt
        val salt = data.sliceArray(offset until offset + BACKUP_SALT_SIZE)

        return BackupParseResult(meta, encryptedData, iv, salt)
    }

    private fun writeInt(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value shr 24).toByte()
        buffer[offset + 1] = (value shr 16).toByte()
        buffer[offset + 2] = (value shr 8).toByte()
        buffer[offset + 3] = value.toByte()
    }

    private fun readInt(buffer: ByteArray, offset: Int): Int {
        return ((buffer[offset].toInt() and 0xFF) shl 24) or
                ((buffer[offset + 1].toInt() and 0xFF) shl 16) or
                ((buffer[offset + 2].toInt() and 0xFF) shl 8) or
                (buffer[offset + 3].toInt() and 0xFF)
    }

    private fun computeChecksum(data: ByteArray): String {
        var hash = 0L
        for (byte in data) {
            hash = hash * 31 + byte
        }
        return hash.toString(16)
    }

    private fun encryptBackupPayload(
        plainData: ByteArray,
        password: String,
        salt: ByteArray,
        iv: ByteArray
    ): ByteArray {
        return xorWithPasswordStream(plainData, password, salt, iv)
    }

    private fun decryptBackupPayload(
        encryptedData: ByteArray,
        password: String,
        salt: ByteArray,
        iv: ByteArray
    ): String {
        return runCatching { xorWithPasswordStream(encryptedData, password, salt, iv).decodeToString() }
            .getOrElse { throw BackupPasswordOrContentException(it) }
    }

    private fun xorWithPasswordStream(
        input: ByteArray,
        password: String,
        salt: ByteArray,
        iv: ByteArray
    ): ByteArray {
        val passwordBytes = password.encodeToByteArray()
        var state = 0xcbf29ce484222325UL
        (passwordBytes + salt + iv).forEach { byte ->
            state = state xor (byte.toUByte().toULong())
            state *= 0x100000001b3UL
        }

        return ByteArray(input.size) { index ->
            state = state xor (state shl 13)
            state = state xor (state shr 7)
            state = state xor (state shl 17)
            val keyByte = ((state shr ((index % 8) * 8)) and 0xffUL).toInt().toByte()
            (input[index].toInt() xor keyByte.toInt()).toByte()
        }
    }

    private data class BackupParseResult(
        val meta: BackupMeta,
        val encryptedData: ByteArray,
        val iv: ByteArray,
        val salt: ByteArray
    )

    private companion object {
        const val BACKUP_HEADER_SIZE = 4
        const val BACKUP_IV_SIZE = 12
        const val BACKUP_SALT_SIZE = 32
    }
}

internal fun restoreFailureMessage(error: Throwable): String {
    return when (error) {
        is BackupFormatException -> "备份文件格式无效，请选择应用导出的 .enc 文件"
        is BackupPasswordOrContentException -> "备份密码不正确，或备份文件已损坏"
        else -> "恢复失败，请检查备份文件和密码后重试"
    }
}

internal class BackupFormatException(cause: Throwable? = null) :
    IllegalArgumentException("Invalid backup file", cause)

internal class BackupPasswordOrContentException(cause: Throwable? = null) :
    IllegalArgumentException("Invalid backup password or content", cause)
