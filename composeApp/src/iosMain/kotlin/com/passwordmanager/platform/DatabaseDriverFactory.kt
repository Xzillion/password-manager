package com.passwordmanager.platform

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.passwordmanager.db.PasswordDatabase

actual class DatabaseDriverFactory {
    actual fun create(): SqlDriver {
        return NativeSqliteDriver(PasswordDatabase.Schema, "passwords.db")
    }
}

actual fun createDatabaseDriver(): PasswordDatabase {
    val driver = NativeSqliteDriver(PasswordDatabase.Schema, "passwords.db")
    return PasswordDatabase(driver)
}
