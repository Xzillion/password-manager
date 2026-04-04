package com.passwordmanager.db

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import kotlin.Any
import kotlin.ByteArray
import kotlin.Long
import kotlin.String

public class PasswordsQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> getAll(mapper: (
    id: String,
    title: String,
    username: String,
    encrypted_password: ByteArray,
    encrypted_password_iv: ByteArray,
    url: String?,
    notes: String?,
    salt: ByteArray,
    category: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = Query(-475_917_698, arrayOf("password_entries"), driver, "Passwords.sq",
      "getAll",
      "SELECT password_entries.id, password_entries.title, password_entries.username, password_entries.encrypted_password, password_entries.encrypted_password_iv, password_entries.url, password_entries.notes, password_entries.salt, password_entries.category, password_entries.created_at, password_entries.updated_at FROM password_entries ORDER BY updated_at DESC") {
      cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getBytes(3)!!,
      cursor.getBytes(4)!!,
      cursor.getString(5),
      cursor.getString(6),
      cursor.getBytes(7)!!,
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun getAll(): Query<Password_entries> = getAll { id, title, username, encrypted_password,
      encrypted_password_iv, url, notes, salt, category, created_at, updated_at ->
    Password_entries(
      id,
      title,
      username,
      encrypted_password,
      encrypted_password_iv,
      url,
      notes,
      salt,
      category,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> getById(id: String, mapper: (
    id: String,
    title: String,
    username: String,
    encrypted_password: ByteArray,
    encrypted_password_iv: ByteArray,
    url: String?,
    notes: String?,
    salt: ByteArray,
    category: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = GetByIdQuery(id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getBytes(3)!!,
      cursor.getBytes(4)!!,
      cursor.getString(5),
      cursor.getString(6),
      cursor.getBytes(7)!!,
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun getById(id: String): Query<Password_entries> = getById(id) { id_, title, username,
      encrypted_password, encrypted_password_iv, url, notes, salt, category, created_at,
      updated_at ->
    Password_entries(
      id_,
      title,
      username,
      encrypted_password,
      encrypted_password_iv,
      url,
      notes,
      salt,
      category,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> searchByKeyword(keyword: String, mapper: (
    id: String,
    title: String,
    username: String,
    encrypted_password: ByteArray,
    encrypted_password_iv: ByteArray,
    url: String?,
    notes: String?,
    salt: ByteArray,
    category: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = SearchByKeywordQuery(keyword) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getBytes(3)!!,
      cursor.getBytes(4)!!,
      cursor.getString(5),
      cursor.getString(6),
      cursor.getBytes(7)!!,
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun searchByKeyword(keyword: String): Query<Password_entries> = searchByKeyword(keyword) {
      id, title, username, encrypted_password, encrypted_password_iv, url, notes, salt, category,
      created_at, updated_at ->
    Password_entries(
      id,
      title,
      username,
      encrypted_password,
      encrypted_password_iv,
      url,
      notes,
      salt,
      category,
      created_at,
      updated_at
    )
  }

  public fun <T : Any> getByCategory(category: String, mapper: (
    id: String,
    title: String,
    username: String,
    encrypted_password: ByteArray,
    encrypted_password_iv: ByteArray,
    url: String?,
    notes: String?,
    salt: ByteArray,
    category: String,
    created_at: Long,
    updated_at: Long,
  ) -> T): Query<T> = GetByCategoryQuery(category) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getBytes(3)!!,
      cursor.getBytes(4)!!,
      cursor.getString(5),
      cursor.getString(6),
      cursor.getBytes(7)!!,
      cursor.getString(8)!!,
      cursor.getLong(9)!!,
      cursor.getLong(10)!!
    )
  }

  public fun getByCategory(category: String): Query<Password_entries> = getByCategory(category) {
      id, title, username, encrypted_password, encrypted_password_iv, url, notes, salt, category_,
      created_at, updated_at ->
    Password_entries(
      id,
      title,
      username,
      encrypted_password,
      encrypted_password_iv,
      url,
      notes,
      salt,
      category_,
      created_at,
      updated_at
    )
  }

  public fun getConfig(key: String): Query<String> = GetConfigQuery(key) { cursor ->
    cursor.getString(0)!!
  }

  public fun insertOrReplace(
    id: String,
    title: String,
    username: String,
    encrypted_password: ByteArray,
    encrypted_password_iv: ByteArray,
    url: String?,
    notes: String?,
    salt: ByteArray,
    category: String,
    created_at: Long,
    updated_at: Long,
  ) {
    driver.execute(187_974_117, """
        |INSERT OR REPLACE INTO password_entries 
        |VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 11) {
          bindString(0, id)
          bindString(1, title)
          bindString(2, username)
          bindBytes(3, encrypted_password)
          bindBytes(4, encrypted_password_iv)
          bindString(5, url)
          bindString(6, notes)
          bindBytes(7, salt)
          bindString(8, category)
          bindLong(9, created_at)
          bindLong(10, updated_at)
        }
    notifyQueries(187_974_117) { emit ->
      emit("password_entries")
    }
  }

  public fun deleteById(id: String) {
    driver.execute(-1_458_098_512, """DELETE FROM password_entries WHERE id = ?""", 1) {
          bindString(0, id)
        }
    notifyQueries(-1_458_098_512) { emit ->
      emit("password_entries")
    }
  }

  public fun deleteAll() {
    driver.execute(-1_016_868_093, """DELETE FROM password_entries""", 0)
    notifyQueries(-1_016_868_093) { emit ->
      emit("password_entries")
    }
  }

  public fun setConfig(key: String, `value`: String) {
    driver.execute(-531_524_271, """INSERT OR REPLACE INTO app_config (key, value) VALUES (?, ?)""",
        2) {
          bindString(0, key)
          bindString(1, value)
        }
    notifyQueries(-531_524_271) { emit ->
      emit("app_config")
    }
  }

  public fun deleteConfig(key: String) {
    driver.execute(-1_052_830_048, """DELETE FROM app_config WHERE key = ?""", 1) {
          bindString(0, key)
        }
    notifyQueries(-1_052_830_048) { emit ->
      emit("app_config")
    }
  }

  private inner class GetByIdQuery<out T : Any>(
    public val id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("password_entries", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("password_entries", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-1_868_505_451,
        """SELECT password_entries.id, password_entries.title, password_entries.username, password_entries.encrypted_password, password_entries.encrypted_password_iv, password_entries.url, password_entries.notes, password_entries.salt, password_entries.category, password_entries.created_at, password_entries.updated_at FROM password_entries WHERE id = ?""",
        mapper, 1) {
      bindString(0, id)
    }

    override fun toString(): String = "Passwords.sq:getById"
  }

  private inner class SearchByKeywordQuery<out T : Any>(
    public val keyword: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("password_entries", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("password_entries", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-321_356_265, """
    |SELECT password_entries.id, password_entries.title, password_entries.username, password_entries.encrypted_password, password_entries.encrypted_password_iv, password_entries.url, password_entries.notes, password_entries.salt, password_entries.category, password_entries.created_at, password_entries.updated_at FROM password_entries 
    |WHERE title LIKE '%' || ? || '%' 
    |   OR username LIKE '%' || ? || '%'
    |   OR url LIKE '%' || ? || '%'
    """.trimMargin(), mapper, 3) {
      bindString(0, keyword)
      bindString(1, keyword)
      bindString(2, keyword)
    }

    override fun toString(): String = "Passwords.sq:searchByKeyword"
  }

  private inner class GetByCategoryQuery<out T : Any>(
    public val category: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("password_entries", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("password_entries", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-944_043_272,
        """SELECT password_entries.id, password_entries.title, password_entries.username, password_entries.encrypted_password, password_entries.encrypted_password_iv, password_entries.url, password_entries.notes, password_entries.salt, password_entries.category, password_entries.created_at, password_entries.updated_at FROM password_entries WHERE category = ? ORDER BY updated_at DESC""",
        mapper, 1) {
      bindString(0, category)
    }

    override fun toString(): String = "Passwords.sq:getByCategory"
  }

  private inner class GetConfigQuery<out T : Any>(
    public val key: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("app_config", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("app_config", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> =
        driver.executeQuery(-316_907_195, """SELECT value FROM app_config WHERE key = ?""", mapper,
        1) {
      bindString(0, key)
    }

    override fun toString(): String = "Passwords.sq:getConfig"
  }
}
