package com.passwordmanager.db.composeApp

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.passwordmanager.db.PasswordDatabase
import com.passwordmanager.db.PasswordsQueries
import kotlin.Long
import kotlin.Unit
import kotlin.reflect.KClass

internal val KClass<PasswordDatabase>.schema: SqlSchema<QueryResult.Value<Unit>>
  get() = PasswordDatabaseImpl.Schema

internal fun KClass<PasswordDatabase>.newInstance(driver: SqlDriver): PasswordDatabase =
    PasswordDatabaseImpl(driver)

private class PasswordDatabaseImpl(
  driver: SqlDriver,
) : TransacterImpl(driver), PasswordDatabase {
  override val passwordsQueries: PasswordsQueries = PasswordsQueries(driver)

  public object Schema : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long
      get() = 1

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
      driver.execute(null, """
          |CREATE TABLE password_entries (
          |    id TEXT PRIMARY KEY NOT NULL,
          |    title TEXT NOT NULL,
          |    username TEXT NOT NULL,
          |    encrypted_password BLOB NOT NULL,
          |    encrypted_password_iv BLOB NOT NULL,
          |    url TEXT,
          |    notes TEXT,
          |    salt BLOB NOT NULL,
          |    category TEXT NOT NULL DEFAULT 'OTHER',
          |    created_at INTEGER NOT NULL,
          |    updated_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE app_config (
          |    key TEXT PRIMARY KEY NOT NULL,
          |    value TEXT NOT NULL
          |)
          """.trimMargin(), 0)
      return QueryResult.Unit
    }

    override fun migrate(
      driver: SqlDriver,
      oldVersion: Long,
      newVersion: Long,
      vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
  }
}
