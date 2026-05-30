package com.passwordmanager.platform

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.sql.DriverManager

internal fun createDesktopSqlDriver(dbPath: File): SqlDriver {
    val url = "jdbc:sqlite:${dbPath.absolutePath}"
    ensureDesktopSchema(url)
    return JdbcSqliteDriver(url)
}

private fun ensureDesktopSchema(url: String) {
    DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS password_entries (
                    id TEXT PRIMARY KEY NOT NULL,
                    title TEXT NOT NULL,
                    username TEXT NOT NULL,
                    encrypted_password BLOB NOT NULL,
                    encrypted_password_iv BLOB NOT NULL,
                    url TEXT,
                    notes TEXT,
                    salt BLOB NOT NULL,
                    category TEXT NOT NULL DEFAULT 'OTHER',
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS app_config (
                    key TEXT PRIMARY KEY NOT NULL,
                    value TEXT NOT NULL
                )
                """.trimIndent()
            )
        }
    }
}
