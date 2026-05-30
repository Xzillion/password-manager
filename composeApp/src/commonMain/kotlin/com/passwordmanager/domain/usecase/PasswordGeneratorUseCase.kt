package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.PasswordStrength
import kotlin.random.Random

class PasswordGeneratorUseCase {

    data class Config(
        val length: Int = 16,
        val includeUppercase: Boolean = true,
        val includeLowercase: Boolean = true,
        val includeDigits: Boolean = true,
        val includeSymbols: Boolean = true,
        val customSalt: String = "",
        val excludeAmbiguous: Boolean = false
    )

    fun generate(config: Config): String {
        val salt = config.customSalt.ifEmpty {
            generateRandomSalt()
        }

        var charset = ""
        if (config.includeUppercase) {
            charset += if (config.excludeAmbiguous) "ABCDEFGHJKLMNPQRSTUVWXYZ"
            else "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        }
        if (config.includeLowercase) {
            charset += if (config.excludeAmbiguous) "abcdefghjkmnpqrstuvwxyz"
            else "abcdefghijklmnopqrstuvwxyz"
        }
        if (config.includeDigits) {
            charset += if (config.excludeAmbiguous) "23456789"
            else "0123456789"
        }
        if (config.includeSymbols) {
            charset += "!@#$%^&*()-_=+[]{}|;:,.<>?"
        }

        if (charset.isEmpty()) {
            charset = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        }

        val seed = (salt + currentTimeMillis().toString()).hashCode()
        val random = Random(seed)

        return buildString(config.length) {
            repeat(config.length) {
                append(charset[random.nextInt(charset.length)])
            }
        }
    }

    fun checkStrength(password: String): PasswordStrength {
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++

        return when {
            score <= 2 -> PasswordStrength.WEAK
            score <= 3 -> PasswordStrength.MEDIUM
            score <= 4 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
    }

    private fun generateRandomSalt(): String {
        val bytes = ByteArray(16)
        Random.nextBytes(bytes)
        return bytes.joinToString("") { it.toString(16).padStart(2, '0') }
    }

    private fun currentTimeMillis(): Long {
        return kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
    }
}
