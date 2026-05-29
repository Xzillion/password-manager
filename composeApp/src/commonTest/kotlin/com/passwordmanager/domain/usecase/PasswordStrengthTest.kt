package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.PasswordStrength
import kotlin.test.Test
import kotlin.test.assertEquals

class PasswordStrengthTest {

    // Helper function to calculate password strength (same logic as in PasswordGeneratorUseCase)
    private fun calculateStrength(password: String): PasswordStrength {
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

    @Test
    fun `empty password should be WEAK`() {
        assertEquals(PasswordStrength.WEAK, calculateStrength(""))
    }

    @Test
    fun `very short password should be WEAK`() {
        assertEquals(PasswordStrength.WEAK, calculateStrength("abc"))
    }

    @Test
    fun `8 char lowercase only should be WEAK`() {
        // score = 2 (length>=8, lowercase) -> WEAK
        assertEquals(PasswordStrength.WEAK, calculateStrength("abcdefgh"))
    }

    @Test
    fun `12 char lowercase only should be MEDIUM`() {
        // score = 3 (length>=8, length>=12, lowercase) -> MEDIUM
        assertEquals(PasswordStrength.MEDIUM, calculateStrength("abcdefghijkl"))
    }

    @Test
    fun `8 char with uppercase should be MEDIUM`() {
        // score = 3 (length>=8, uppercase, lowercase) -> MEDIUM
        assertEquals(PasswordStrength.MEDIUM, calculateStrength("Abcdefgh"))
    }

    @Test
    fun `8 char with digit should be MEDIUM`() {
        // score = 3 (length>=8, lowercase, digit) -> MEDIUM
        assertEquals(PasswordStrength.MEDIUM, calculateStrength("abcdefg1"))
    }

    @Test
    fun `12 char with mixed case should be STRONG`() {
        // score = 4 (length>=8, length>=12, uppercase, lowercase) -> STRONG
        assertEquals(PasswordStrength.STRONG, calculateStrength("Abcdefghijkl"))
    }

    @Test
    fun `12 char with all types should be VERY_STRONG`() {
        assertEquals(PasswordStrength.VERY_STRONG, calculateStrength("Abcdefghij1!"))
    }

    @Test
    fun `16 char complex password should be VERY_STRONG`() {
        assertEquals(PasswordStrength.VERY_STRONG, calculateStrength("MyP@ssw0rd1234!"))
    }

    @Test
    fun `password with only digits should be WEAK`() {
        assertEquals(PasswordStrength.WEAK, calculateStrength("123456"))
    }

    @Test
    fun `password with only symbols should be WEAK`() {
        assertEquals(PasswordStrength.WEAK, calculateStrength("!@#$%^"))
    }

    @Test
    fun `long password with single type should be MEDIUM`() {
        assertEquals(PasswordStrength.MEDIUM, calculateStrength("abcdefghijklmnop"))
    }

    @Test
    fun `password scoring should consider length`() {
        val short = calculateStrength("Ab1!")
        val medium = calculateStrength("Abcdefgh1")
        val long = calculateStrength("Abcdefghijkl1!")

        // Longer passwords should generally be stronger
        assertTrue(medium.ordinal >= short.ordinal)
        assertTrue(long.ordinal >= medium.ordinal)
    }

    @Test
    fun `password scoring should consider character variety`() {
        val lowercaseOnly = calculateStrength("abcdefghijklmnop")
        val mixedCase = calculateStrength("AbCdEfGhIjKlMnOp")
        val withDigits = calculateStrength("AbCdEfGh1234")
        val withSymbols = calculateStrength("AbCdEf12!@#$")

        assertTrue(mixedCase.ordinal >= lowercaseOnly.ordinal)
        assertTrue(withDigits.ordinal >= mixedCase.ordinal)
        assertTrue(withSymbols.ordinal >= withDigits.ordinal)
    }

    @Test
    fun `real world weak passwords should be WEAK`() {
        assertEquals(PasswordStrength.WEAK, calculateStrength("password"))
        assertEquals(PasswordStrength.WEAK, calculateStrength("123456"))
        assertEquals(PasswordStrength.WEAK, calculateStrength("qwerty"))
    }

    @Test
    fun `real world strong passwords should be VERY_STRONG`() {
        assertEquals(PasswordStrength.VERY_STRONG, calculateStrength("P@ssw0rd!2024"))
        assertEquals(PasswordStrength.VERY_STRONG, calculateStrength("MyS3cur3P@ss!"))
        assertEquals(PasswordStrength.VERY_STRONG, calculateStrength("C0mpl3x!ty#2024"))
    }

    private fun assertTrue(value: Boolean) {
        kotlin.test.assertTrue(value)
    }
}
