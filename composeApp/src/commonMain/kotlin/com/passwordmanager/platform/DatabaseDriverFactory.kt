package com.passwordmanager.platform

import com.passwordmanager.db.PasswordDatabase
import app.cash.sqldelight.db.SqlDriver

expect class DatabaseDriverFactory {
    fun create(): SqlDriver
}

fun createDatabase(driverFactory: DatabaseDriverFactory): PasswordDatabase {
    return PasswordDatabase(driverFactory.create())
}
