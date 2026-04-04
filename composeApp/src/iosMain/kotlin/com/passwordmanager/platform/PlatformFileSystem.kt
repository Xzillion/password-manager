package com.passwordmanager.platform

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
        val contents = fileManager.contentsOfDirectoryAtPath(dir, error = null)
        return (contents as? List<*>)?.filterIsInstance<String>()?.map { "$dir/$it" } ?: emptyList()
    }

    actual fun createDirectory(path: String) {
        val fileManager = NSFileManager.defaultManager
        fileManager.createDirectoryAtPath(path, true, null, null)
    }
}

private fun ByteArray.toNSData(): NSData {
    return NSMutableData().apply {
        this@toNSData.forEach { appendBytes(byteArrayOf(it), 1u) }
    }
}

private fun NSData.toByteArray(): ByteArray {
    val bytes = ByteArray(this.length.toInt())
    if (this.length > 0u) {
        this.getBytes(bytes.refTo(0).getPointer(EmptyScope), this.length)
    }
    return bytes
}

private object EmptyScope : kotlinx.cinterop.Scope
