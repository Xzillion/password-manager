package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.model.Category
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.data.local.dao.PasswordDao
import kotlinx.coroutines.flow.Flow

class PasswordRepositoryImpl(
    private val dao: PasswordDao
) : PasswordRepository {

    override fun observeAllEntries(): Flow<List<PasswordEntry>> {
        return dao.getAllEntries()
    }

    override suspend fun getAllEntries(): List<PasswordEntry> {
        return dao.getAllEntriesList()
    }

    override suspend fun getEntryById(id: String): PasswordEntry? {
        return dao.getById(id)
    }

    override suspend fun insertEntry(entry: PasswordEntry) {
        dao.insertOrReplace(entry)
    }

    override suspend fun updateEntry(entry: PasswordEntry) {
        dao.insertOrReplace(entry.copy(updatedAt = currentTimeMillis()))
    }

    override suspend fun deleteEntry(id: String) {
        dao.deleteById(id)
    }

    override suspend fun searchEntries(keyword: String): List<PasswordEntry> {
        return dao.searchByKeyword(keyword)
    }

    override suspend fun getEntriesByCategory(category: Category): List<PasswordEntry> {
        return dao.getAllEntriesList().filter { it.category == category }
    }

    override suspend fun restoreEntries(entries: List<PasswordEntry>) {
        entries.forEach { dao.insertOrReplace(it) }
    }

    private fun currentTimeMillis(): Long {
        return kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
    }
}
