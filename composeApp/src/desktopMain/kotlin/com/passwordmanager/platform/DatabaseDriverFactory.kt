package com.passwordmanager.platform

import app.cash.sqldelight.db.SqlDriver
import java.io.File

actual class DatabaseDriverFactory {
    actual fun create(): SqlDriver {
        val dbPath = File(System.getProperty("user.home"), ".password_manager/passwords.db")
        dbPath.parentFile?.mkdirs()
        return createDesktopSqlDriver(dbPath)
    }
}
