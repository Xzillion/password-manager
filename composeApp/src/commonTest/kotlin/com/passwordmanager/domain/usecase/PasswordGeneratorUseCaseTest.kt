package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.PasswordStrength
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

class PasswordGeneratorUseCaseTest {

    private val useCase = PasswordGeneratorUseCase()

    @Test
    fun `generate password with default config should return 16 char password`() {
        val config = PasswordGeneratorUseCase.Config()
        val password = useCase.generate(config)

        assertEquals(16, password.length)
    }

    @Test
    fun `generate password with custom length should respect length`() {
        val config = PasswordGeneratorUseCase.Config(length = 24)
        val password = useCase.generate(config)

        assertEquals(24, password.length)
    }

    @Test
    fun `generate password with uppercase only should contain only uppercase`() {
        val config = PasswordGeneratorUseCase.Config(
            length = 20,
            includeUppercase = true,
            includeLowercase = false,
            includeDigits = false,
            includeSymbols = false
        )
        val password = useCase.generate(config)

        assertEquals(20, password.length)
        assertTrue(password.all { it.isUpperCase() })
    }

    @Test
    fun `generate password with lowercase only should contain only lowercase`() {
        val config = PasswordGeneratorUseCase.Config(
            length = 20,
            includeUppercase = false,
            includeLowercase = true,
            includeDigits = false,
            includeSymbols = false
        )
        val password = useCase.generate(config)

        assertEquals(20, password.length)
        assertTrue(password.all { it.isLowerCase() })
    }

    @Test
    fun `generate password with digits only should contain only digits`() {
        val config = PasswordGeneratorUseCase.Config(
            length = 20,
            includeUppercase = false,
            includeLowercase = false,
            includeDigits = true,
            includeSymbols = false
        )
        val password = useCase.generate(config)

        assertEquals(20, password.length)
        assertTrue(password.all { it.isDigit() })
    }

    @Test
    fun `generate password should include all enabled character types`() {
        val config = PasswordGeneratorUseCase.Config(
            length = 100,  // Use long password to ensure all types are included
            includeUppercase = true,
            includeLowercase = true,
            includeDigits = true,
            includeSymbols = true
        )
        val password = useCase.generate(config)

        assertTrue(password.any { it.isUpperCase() })
        assertTrue(password.any { it.isLowerCase() })
        assertTrue(password.any { it.isDigit() })
        assertTrue(password.any { !it.isLetterOrDigit() })
    }

    @Test
    fun `generate password with exclude ambiguous should not contain ambiguous chars`() {
        val config = PasswordGeneratorUseCase.Config(
            length = 100,
            includeUppercase = true,
            includeLowercase = true,
            includeDigits = true,
            includeSymbols = false,
            excludeAmbiguous = true
        )
        val password = useCase.generate(config)
        val ambiguousChars = "0OIl1"

        assertFalse(password.any { it in ambiguousChars })
    }

    @Test
    fun `generate password should produce different passwords`() {
        val config = PasswordGeneratorUseCase.Config()
        val password1 = useCase.generate(config)
        val password2 = useCase.generate(config)

        // While theoretically possible to be equal, it's extremely unlikely
        assertNotEquals(password1, password2)
    }

    // Password Strength Tests

    @Test
    fun `checkStrength should return WEAK for short password`() {
        val strength = useCase.checkStrength("abc")
        assertEquals(PasswordStrength.WEAK, strength)
    }

    @Test
    fun `checkStrength should return MEDIUM for medium password`() {
        // 8 chars, lowercase + digit = score 3 (length>=8, lowercase, digit) -> MEDIUM
        val strength = useCase.checkStrength("abcdefgh1")
        assertEquals(PasswordStrength.MEDIUM, strength)
    }

    @Test
    fun `checkStrength should return STRONG for strong password`() {
        // 10 chars, mixed case + digit = score 4 (length>=8, uppercase, lowercase, digit) -> STRONG
        val strength = useCase.checkStrength("Abcdefgh12")
        assertEquals(PasswordStrength.STRONG, strength)
    }

    @Test
    fun `checkStrength should return VERY_STRONG for very strong password`() {
        // 12 chars, all types = score 6 (length>=8, length>=12, uppercase, lowercase, digit, symbol) -> VERY_STRONG
        val strength = useCase.checkStrength("Abcdefgh12!@")
        assertEquals(PasswordStrength.VERY_STRONG, strength)
    }

    @Test
    fun `checkStrength should consider uppercase as strength factor`() {
        val withoutUpper = useCase.checkStrength("abcdefghij12")
        val withUpper = useCase.checkStrength("Abcdefghij12")

        assertTrue(withUpper.ordinal >= withoutUpper.ordinal)
    }

    @Test
    fun `checkStrength should consider digits as strength factor`() {
        val withoutDigit = useCase.checkStrength("abcdefghij")
        val withDigit = useCase.checkStrength("abcdefghij12")

        assertTrue(withDigit.ordinal >= withoutDigit.ordinal)
    }

    @Test
    fun `checkStrength should consider symbols as strength factor`() {
        val withoutSymbol = useCase.checkStrength("Abcdefghij12")
        val withSymbol = useCase.checkStrength("Abcdefghij12!")

        assertTrue(withSymbol.ordinal >= withoutSymbol.ordinal)
    }

    @Test
    fun `checkStrength should consider length as strength factor`() {
        val short = useCase.checkStrength("Ab1!")
        val long = useCase.checkStrength("Abcdefghij12!")

        assertTrue(long.ordinal >= short.ordinal)
    }
}
