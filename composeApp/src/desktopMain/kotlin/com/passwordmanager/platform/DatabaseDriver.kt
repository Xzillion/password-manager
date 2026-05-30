package com.passwordmanager.platform

import app.cash.sqldelight.db.SqlDriver
import com.passwordmanager.db.PasswordDatabase
import java.io.File

actual fun createDatabaseDriver(): PasswordDatabase {
    val dbPath = File(System.getProperty("user.home"), ".password_manager/passwords.db")
    dbPath.parentFile?.mkdirs()
    val driver: SqlDriver = createDesktopSqlDriver(dbPath)
    return PasswordDatabase(driver)
}
