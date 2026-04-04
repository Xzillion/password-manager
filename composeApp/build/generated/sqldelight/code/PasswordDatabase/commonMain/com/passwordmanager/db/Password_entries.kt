package com.passwordmanager.db

import kotlin.ByteArray
import kotlin.Long
import kotlin.String

public data class Password_entries(
  public val id: String,
  public val title: String,
  public val username: String,
  public val encrypted_password: ByteArray,
  public val encrypted_password_iv: ByteArray,
  public val url: String?,
  public val notes: String?,
  public val salt: ByteArray,
  public val category: String,
  public val created_at: Long,
  public val updated_at: Long,
)
