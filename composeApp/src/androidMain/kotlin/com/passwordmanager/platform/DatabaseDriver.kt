package com.passwordmanager.platform

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.passwordmanager.db.PasswordDatabase
import org.koin.core.context.GlobalContext

actual fun createDatabaseDriver(): PasswordDatabase {
    val context = GlobalContext.get().get<Context>()
    val driver: SqlDriver = AndroidSqliteDriver(PasswordDatabase.Schema, context, "passwords.db")
    return PasswordDatabase(driver)
}
