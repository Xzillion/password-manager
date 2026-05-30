package com.passwordmanager.domain.repository

import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.model.CategoryDefinition
import kotlinx.coroutines.flow.Flow

interface PasswordRepository {
    fun observeAllEntries(): Flow<List<PasswordEntry>>
    suspend fun getAllEntries(): List<PasswordEntry>
    suspend fun getEntryById(id: String): PasswordEntry?
    suspend fun insertEntry(entry: PasswordEntry)
    suspend fun updateEntry(entry: PasswordEntry)
    suspend fun deleteEntry(id: String)
    suspend fun deleteAllEntries()
    suspend fun searchEntries(keyword: String): List<PasswordEntry>
    suspend fun getEntriesByCategory(category: String): List<PasswordEntry>
    suspend fun moveEntriesCategory(fromCategory: String, toCategory: String)
    suspend fun restoreEntries(entries: List<PasswordEntry>)
    suspend fun getCategories(): List<CategoryDefinition>
    suspend fun saveCategories(categories: List<CategoryDefinition>)
    suspend fun getConfig(key: String): String?
    suspend fun setConfig(key: String, value: String)
}
