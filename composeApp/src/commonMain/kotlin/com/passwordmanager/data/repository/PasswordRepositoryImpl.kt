package com.passwordmanager.data.repository

import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.data.local.dao.PasswordDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PasswordRepositoryImpl(
    private val dao: PasswordDao
) : PasswordRepository {
    private val changes = MutableStateFlow(0)
    private val json = Json { ignoreUnknownKeys = true }

    override fun observeAllEntries(): Flow<List<PasswordEntry>> {
        return changes.map { dao.getAllEntriesList() }
    }

    override suspend fun getAllEntries(): List<PasswordEntry> {
        return dao.getAllEntriesList()
    }

    override suspend fun getEntryById(id: String): PasswordEntry? {
        return dao.getById(id)
    }

    override suspend fun insertEntry(entry: PasswordEntry) {
        dao.insertOrReplace(entry)
        changes.value += 1
    }

    override suspend fun updateEntry(entry: PasswordEntry) {
        dao.insertOrReplace(entry.copy(updatedAt = currentTimeMillis()))
        changes.value += 1
    }

    override suspend fun deleteEntry(id: String) {
        dao.deleteById(id)
        changes.value += 1
    }

    override suspend fun deleteAllEntries() {
        dao.deleteAll()
        changes.value += 1
    }

    override suspend fun searchEntries(keyword: String): List<PasswordEntry> {
        return dao.searchByKeyword(keyword)
    }

    override suspend fun getEntriesByCategory(category: String): List<PasswordEntry> {
        return dao.getAllEntriesList().filter { it.category == category }
    }

    override suspend fun moveEntriesCategory(fromCategory: String, toCategory: String) {
        dao.updateCategory(fromCategory, toCategory, currentTimeMillis())
        changes.value += 1
    }

    override suspend fun restoreEntries(entries: List<PasswordEntry>) {
        entries.forEach { dao.insertOrReplace(it) }
        changes.value += 1
    }

    override suspend fun getCategories(): List<CategoryDefinition> {
        val raw = dao.getConfig(KEY_CATEGORIES) ?: return CategoryDefaults.definitions
        return runCatching {
            CategoryDefaults.normalize(json.decodeFromString<List<CategoryDefinition>>(raw))
        }.getOrDefault(CategoryDefaults.definitions)
    }

    override suspend fun saveCategories(categories: List<CategoryDefinition>) {
        dao.setConfig(KEY_CATEGORIES, json.encodeToString(CategoryDefaults.normalize(categories)))
        changes.value += 1
    }

    override suspend fun getConfig(key: String): String? {
        return dao.getConfig(key)
    }

    override suspend fun setConfig(key: String, value: String) {
        dao.setConfig(key, value)
        changes.value += 1
    }

    private fun currentTimeMillis(): Long {
        return kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
    }

    private companion object {
        const val KEY_CATEGORIES = "categories"
    }
}
