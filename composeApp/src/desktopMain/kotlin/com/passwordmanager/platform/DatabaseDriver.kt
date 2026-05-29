package com.passwordmanager.platform

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.passwordmanager.db.PasswordDatabase
import java.io.File

actual fun createDatabaseDriver(): PasswordDatabase {
    val dbPath = File(System.getProperty("user.home"), ".password_manager/passwords.db")
    dbPath.parentFile?.mkdirs()
    val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:${dbPath.absolutePath}")
    PasswordDatabase.Schema.create(driver)
    return PasswordDatabase(driver)
}
