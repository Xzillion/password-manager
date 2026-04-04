package com.passwordmanager.domain.repository

import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface PasswordRepository {
    fun observeAllEntries(): Flow<List<PasswordEntry>>
    suspend fun getAllEntries(): List<PasswordEntry>
    suspend fun getEntryById(id: String): PasswordEntry?
    suspend fun insertEntry(entry: PasswordEntry)
    suspend fun updateEntry(entry: PasswordEntry)
    suspend fun deleteEntry(id: String)
    suspend fun searchEntries(keyword: String): List<PasswordEntry>
    suspend fun getEntriesByCategory(category: Category): List<PasswordEntry>
    suspend fun restoreEntries(entries: List<PasswordEntry>)
}
