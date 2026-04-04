package com.passwordmanager.db

import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.passwordmanager.db.composeApp.newInstance
import com.passwordmanager.db.composeApp.schema
import kotlin.Unit

public interface PasswordDatabase : Transacter {
  public val passwordsQueries: PasswordsQueries

  public companion object {
    public val Schema: SqlSchema<QueryResult.Value<Unit>>
      get() = PasswordDatabase::class.schema

    public operator fun invoke(driver: SqlDriver): PasswordDatabase =
        PasswordDatabase::class.newInstance(driver)
  }
}
