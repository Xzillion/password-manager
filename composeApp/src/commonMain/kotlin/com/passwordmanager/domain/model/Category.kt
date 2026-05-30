package com.passwordmanager.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDefinition(
    val id: String,
    val name: String,
    val icon: String,
    val colorHex: Long,
    val builtIn: Boolean = false
)

@Serializable
enum class Category {
    CREDIT_CARD,
    SOCIAL,
    EMAIL,
    BANKING,
    OTHER
}

object CategoryDefaults {
    const val OTHER_ID = "OTHER"

    val definitions = listOf(
        CategoryDefinition("SOCIAL", "社交", "👥", 0xFFA855F7, true),
        CategoryDefinition("BANKING", "金融", "🏦", 0xFFF59E0B, true),
        CategoryDefinition("CREDIT_CARD", "购物", "💳", 0xFFEC4899, true),
        CategoryDefinition("EMAIL", "邮箱", "📧", 0xFF3B82F6, true),
        CategoryDefinition(OTHER_ID, "其他", "📁", 0xFF6B7280, true)
    )

    fun normalize(categories: List<CategoryDefinition>): List<CategoryDefinition> {
        val merged = (categories + definitions)
            .distinctBy { it.id }
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
        return if (merged.any { it.id == OTHER_ID }) merged else merged + definitions.last()
    }
}
