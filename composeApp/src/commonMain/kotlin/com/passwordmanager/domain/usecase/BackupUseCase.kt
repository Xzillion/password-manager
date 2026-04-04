package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.BackupMeta
import com.passwordmanager.domain.model.BackupResult
import com.passwordmanager.domain.model.RestoreResult
import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.platform.PlatformFileSystem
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
            val key = cryptoUseCase.deriveMasterKey(backupPassword, salt)
            val encrypted = cryptoUseCase.encrypt(json, key)

            val timestamp = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
            val fileName = "backup_${timestamp}.enc"
            val backupDir = fileSystem.getBackupPath()

            val meta = BackupMeta(
                version = "1.0",
                entriesCount = entries.size,
                createdAt = timestamp,
                checksum = computeChecksum(encrypted.data)
            )

            val backupContent = buildBackupFile(meta, encrypted.data, encrypted.iv, salt)
            fileSystem.writeFile("$backupDir/$fileName", backupContent)

            BackupResult.Success(fileName, entries.size)
        } catch (e: Exception) {
            BackupResult.Error("备份失败: ${e.message}")
        }
    }

    suspend fun restoreBackup(filePath: String, backupPassword: String): RestoreResult {
        return try {
            val raw = fileSystem.readFile(filePath)
            val (meta, encryptedData, iv, salt) = parseBackupFile(raw)

            if (computeChecksum(encryptedData) != meta.checksum) {
                return RestoreResult.Error("备份文件损坏")
            }

            val key = cryptoUseCase.deriveMasterKey(backupPassword, salt)
            val decrypted = try {
                cryptoUseCase.decrypt(EncryptedData(encryptedData, iv), key)
            } catch (e: Exception) {
                return RestoreResult.Error("密码错误")
            }

            val entries = Json.decodeFromString<List<PasswordEntry>>(decrypted)
            repository.restoreEntries(entries)

            RestoreResult.Success(entries.size)
        } catch (e: Exception) {
            RestoreResult.Error("恢复失败: ${e.message}")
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
        val metaJson = Json.encodeToString(meta).toByteArray()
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
        var offset = 0

        // Meta size
        val metaSize = readInt(data, offset)
        offset += 4

        // Meta data
        val metaJson = data.sliceArray(offset until offset + metaSize)
        val meta = Json.decodeFromString<BackupMeta>(String(metaJson))
        offset += metaSize

        // Encrypted data size (calculated)
        val ivSize = 12
        val saltSize = 32
        val encryptedSize = data.size - offset - ivSize - saltSize

        // Encrypted data
        val encryptedData = data.sliceArray(offset until offset + encryptedSize)
        offset += encryptedSize

        // IV
        val iv = data.sliceArray(offset until offset + ivSize)
        offset += ivSize

        // Salt
        val salt = data.sliceArray(offset until offset + saltSize)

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

    private data class BackupParseResult(
        val meta: BackupMeta,
        val encryptedData: ByteArray,
        val iv: ByteArray,
        val salt: ByteArray
    )
}
