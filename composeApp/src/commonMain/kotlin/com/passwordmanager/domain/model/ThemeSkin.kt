package com.passwordmanager.domain.model

/**
 * 应用界面皮肤。明暗不是独立设置，而是皮肤模式的一种：
 * 经典皮肤保留浅色/深色两个变体，动森皮肤为纯亮色设计。
 */
enum class ThemeSkin(val isDark: Boolean) {
    CLASSIC_LIGHT(false),
    CLASSIC_DARK(true),
    ANIMAL_ISLAND(false);

    companion object {
        fun fromName(value: String?): ThemeSkin? = entries.firstOrNull { it.name == value }
    }
}
