package com.passwordmanager.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Category {
    CREDIT_CARD,
    SOCIAL,
    EMAIL,
    BANKING,
    OTHER
}
