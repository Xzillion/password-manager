@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.platform

import kotlinx.cinterop.*
import platform.Foundation.*

actual class PlatformFileSystem {

    actual fun getAppDataPath(): String {
        val paths = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory,
            NSUserDomainMask,
            true
        )
        return (paths.firstOrNull() as? String) ?: ""
    }

    actual fun getBackupPath(): String {
        val backupPath = "${getAppDataPath()}/backups"
        createDirectory(backupPath)
        return backupPath
    }

    actual fun writeFile(path: String, data: ByteArray) {
        val nsData = data.toNSData()
        nsData.writeToFile(path, true)
    }

    actual fun readFile(path: String): ByteArray {
        val nsData = NSData.dataWithContentsOfFile(path)
            ?: throw IllegalArgumentException("File not found: $path")
        return nsData.toByteArray()
    }

    actual fun listFiles(dir: String): List<String> {
        val fileManager = NSFileManager.defaultManager
        val contents = fileManager.contentsOfDirectoryAtPath(dir, null)
        return (contents as? List<*>)?.filterIsInstance<String>()?.map { "$dir/$it" } ?: emptyList()
    }

    actual fun createDirectory(path: String) {
        val fileManager = NSFileManager.defaultManager
        fileManager.createDirectoryAtPath(path, true, null, null)
    }
}

private fun ByteArray.toNSData(): NSData {
    return usePinned { pinned ->
        NSData.dataWithBytes(pinned.addressOf(0), this.size.toULong())
    }
}

private fun NSData.toByteArray(): ByteArray {
    val bytes = ByteArray(this.length.toInt())
    if (this.length > 0u) {
        bytes.usePinned { pinned ->
            this.getBytes(pinned.addressOf(0), this.length)
        }
    }
    return bytes
}
