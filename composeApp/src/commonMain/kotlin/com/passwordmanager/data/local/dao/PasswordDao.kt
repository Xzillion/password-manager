package com.passwordmanager.data.local.dao

import com.passwordmanager.db.PasswordDatabase
import com.passwordmanager.domain.model.PasswordEntry
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PasswordDao(private val database: PasswordDatabase) {

    fun getAllEntries(): Flow<List<PasswordEntry>> {
        return database.passwordsQueries.getAll(
            mapper = { id, title, username, encryptedPassword, encryptedPasswordIv,
                       url, notes, salt, category, createdAt, updatedAt ->
                PasswordEntry(
                    id = id,
                    title = title,
                    username = username,
                    encryptedPassword = encryptedPassword,
                    encryptedPasswordIv = encryptedPasswordIv,
                    url = url,
                    notes = notes,
                    salt = salt,
                    category = category,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            }
        ).asFlow().mapToList(Dispatchers.Default)
    }

    suspend fun getAllEntriesList(): List<PasswordEntry> = withContext(Dispatchers.Default) {
        database.passwordsQueries.getAll(
            mapper = { id, title, username, encryptedPassword, encryptedPasswordIv,
                       url, notes, salt, category, createdAt, updatedAt ->
                PasswordEntry(
                    id = id,
                    title = title,
                    username = username,
                    encryptedPassword = encryptedPassword,
                    encryptedPasswordIv = encryptedPasswordIv,
                    url = url,
                    notes = notes,
                    salt = salt,
                    category = category,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            }
        ).executeAsList()
    }

    suspend fun getById(id: String): PasswordEntry? = withContext(Dispatchers.Default) {
        database.passwordsQueries.getById(id,
            mapper = { entryId, title, username, encryptedPassword, encryptedPasswordIv,
                       url, notes, salt, category, createdAt, updatedAt ->
                PasswordEntry(
                    id = entryId,
                    title = title,
                    username = username,
                    encryptedPassword = encryptedPassword,
                    encryptedPasswordIv = encryptedPasswordIv,
                    url = url,
                    notes = notes,
                    salt = salt,
                    category = category,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            }
        ).executeAsOneOrNull()
    }

    suspend fun insertOrReplace(entry: PasswordEntry) = withContext(Dispatchers.Default) {
        database.passwordsQueries.insertOrReplace(
            id = entry.id,
            title = entry.title,
            username = entry.username,
            encrypted_password = entry.encryptedPassword,
            encrypted_password_iv = entry.encryptedPasswordIv,
            url = entry.url,
            notes = entry.notes,
            salt = entry.salt,
            category = entry.category,
            created_at = entry.createdAt,
            updated_at = entry.updatedAt
        )
    }

    suspend fun deleteById(id: String) = withContext(Dispatchers.Default) {
        database.passwordsQueries.deleteById(id)
    }

    suspend fun updateCategory(fromCategory: String, toCategory: String, updatedAt: Long) = withContext(Dispatchers.Default) {
        database.passwordsQueries.updateCategory(
            fromCategory = fromCategory,
            toCategory = toCategory,
            updatedAt = updatedAt
        )
    }

    suspend fun searchByKeyword(keyword: String): List<PasswordEntry> = withContext(Dispatchers.Default) {
        database.passwordsQueries.searchByKeyword(keyword,
            mapper = { id, title, username, encryptedPassword, encryptedPasswordIv,
                       url, notes, salt, category, createdAt, updatedAt ->
                PasswordEntry(
                    id = id,
                    title = title,
                    username = username,
                    encryptedPassword = encryptedPassword,
                    encryptedPasswordIv = encryptedPasswordIv,
                    url = url,
                    notes = notes,
                    salt = salt,
                    category = category,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            }
        ).executeAsList()
    }

    suspend fun deleteAll() = withContext(Dispatchers.Default) {
        database.passwordsQueries.deleteAll()
    }

    suspend fun getConfig(key: String): String? = withContext(Dispatchers.Default) {
        database.passwordsQueries.getConfig(key).executeAsOneOrNull()
    }

    suspend fun setConfig(key: String, value: String) = withContext(Dispatchers.Default) {
        database.passwordsQueries.setConfig(key, value)
    }

    suspend fun deleteConfig(key: String) = withContext(Dispatchers.Default) {
        database.passwordsQueries.deleteConfig(key)
    }
}
