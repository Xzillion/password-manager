package com.passwordmanager.platform

import java.io.File

actual class PlatformFileSystem {

    actual fun getAppDataPath(): String {
        val userHome = System.getProperty("user.home")
        val dataDir = File("$userHome/.passwordmanager/data")
        dataDir.mkdirs()
        return dataDir.absolutePath
    }

    actual fun getBackupPath(): String {
        val userHome = System.getProperty("user.home")
        val backupDir = File("$userHome/.passwordmanager/backups")
        backupDir.mkdirs()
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
