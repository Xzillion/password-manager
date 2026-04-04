package com.passwordmanager.platform

import android.content.Context
import java.io.File

actual class PlatformFileSystem(private val context: Context) {

    actual fun getAppDataPath(): String {
        return context.filesDir.absolutePath
    }

    actual fun getBackupPath(): String {
        val backupDir = File(context.filesDir, "backups")
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
        return backupDir.absolutePath
    }

    actual fun writeFile(path: String, data: ByteArray) {
        File(path).writeBytes(data)
    }

    actual fun readFile(path: String): ByteArray {
        return File(path).readBytes()
    }

    actual fun listFiles(dir: String): List<String> {
        val directory = File(dir)
        return directory.listFiles()?.map { it.absolutePath } ?: emptyList()
    }

    actual fun createDirectory(path: String) {
        File(path).mkdirs()
    }
}
