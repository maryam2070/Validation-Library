package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class UsernameValidatorTest {

    // ========== Valid Username Tests ==========

    @Test
    fun `validate valid username with default settings`() {
        val validator = UsernameValidator()
        
        assertTrue(validator.validate("john_doe").isValid())
        assertTrue(validator.validate("user-123").isValid())
        assertTrue(validator.validate("username").isValid())
        assertTrue(validator.validate("user123").isValid())
        assertTrue(validator.validate("user_name").isValid())
        assertTrue(validator.validate("user-name").isValid())
    }

    @Test
    fun `validate valid username at minimum length`() {
        val validator = UsernameValidator(minLength = 3)
        
        assertTrue(validator.validate("abc").isValid()) // Exactly 3 characters
        assertTrue(validator.validate("a1_").isValid()) // Exactly 3 characters
    }

    @Test
    fun `validate valid username at maximum length`() {
        val validator = UsernameValidator(maxLength = 10)
        
        assertTrue(validator.validate("abcdefghij").isValid()) // Exactly 10 characters (letters)
    }

    @Test
    fun `validate valid username with trimmed whitespace`() {
        val validator = UsernameValidator()
        
        assertTrue(validator.validate("  john_doe  ").isValid())
        assertTrue(validator.validate("\tusername\t").isValid())
        assertTrue(validator.validate("\nuser123\n").isValid())
    }

    // ========== Required Validation Tests ==========

    @Test
    fun `validate empty username returns Required error`() {
        val validator = UsernameValidator()
        val result = validator.validate("")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank username returns Required error`() {
        val validator = UsernameValidator()
        val result = validator.validate("   ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    // ========== Length Validation Tests ==========

    @Test
    fun `validate username too short returns TooShort error`() {
        val validator = UsernameValidator(minLength = 5)
        val result = validator.validate("user")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate username too long returns TooLong error`() {
        val validator = UsernameValidator(maxLength = 5)
        val result = validator.validate("verylongusername")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 5)
    }

    // ========== Character Format Validation Tests ==========

    @Test
    fun `validate username with invalid characters returns InvalidFormat`() {
        val validator = UsernameValidator()
        
        // Special characters not allowed by default
        assertFalse(validator.validate("user@name").isValid())
        assertFalse(validator.validate("user#name").isValid())
        assertFalse(validator.validate("user\$name").isValid())  // Escape $ to avoid string interpolation
        assertFalse(validator.validate("user%name").isValid())
        assertFalse(validator.validate("user.name").isValid())
        assertFalse(validator.validate("user!name").isValid())
    }

    @Test
    fun `validate username starting with number when mustStartWithLetter is true returns InvalidFormat`() {
        val validator = UsernameValidator(mustStartWithLetter = true)
        
        assertFalse(validator.validate("123user").isValid())
        assertFalse(validator.validate("0username").isValid())
    }

    @Test
    fun `validate username starting with number when mustStartWithLetter is false returns Valid`() {
        val validator = UsernameValidator(mustStartWithLetter = false)
        
        assertTrue(validator.validate("123user").isValid())
        assertTrue(validator.validate("0username").isValid())
    }

    // ========== Custom Configuration Tests ==========

    @Test
    fun `validate username with numbers disabled`() {
        val validator = UsernameValidator(allowNumbers = false)
        
        assertTrue(validator.validate("username").isValid())
        assertFalse(validator.validate("user123").isValid())
        assertFalse(validator.validate("123user").isValid())
    }

    @Test
    fun `validate username with underscores disabled`() {
        val validator = UsernameValidator(allowUnderscores = false)
        
        assertTrue(validator.validate("username").isValid())
        assertTrue(validator.validate("user-name").isValid())
        assertFalse(validator.validate("user_name").isValid())
    }

    @Test
    fun `validate username with hyphens disabled`() {
        val validator = UsernameValidator(allowHyphens = false)
        
        assertTrue(validator.validate("username").isValid())
        assertTrue(validator.validate("user_name").isValid())
        assertFalse(validator.validate("user-name").isValid())
    }

    @Test
    fun `validate username with spaces enabled`() {
        val validator = UsernameValidator(allowSpaces = true)
        
        assertTrue(validator.validate("john doe").isValid())
        assertTrue(validator.validate("user name").isValid())
    }

    @Test
    fun `validate username with spaces disabled`() {
        val validator = UsernameValidator(allowSpaces = false)
        
        assertTrue(validator.validate("username").isValid())
        assertFalse(validator.validate("user name").isValid())
    }

    @Test
    fun `validate username with only letters allowed`() {
        val validator = UsernameValidator(
            allowNumbers = false,
            allowUnderscores = false,
            allowHyphens = false,
            allowSpaces = false
        )
        
        assertTrue(validator.validate("username").isValid())
        assertTrue(validator.validate("JohnDoe").isValid())
        assertFalse(validator.validate("user123").isValid())
        assertFalse(validator.validate("user_name").isValid())
        assertFalse(validator.validate("user-name").isValid())
        assertFalse(validator.validate("user name").isValid())
    }

    // ========== Constructor Validation Tests ==========

    @Test
    fun `constructor with zero min length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        UsernameValidator(minLength = 0)
        }
    }

    @Test
    fun `constructor with negative min length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        UsernameValidator(minLength = -1)
        }
    }

    @Test
    fun `constructor with zero max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        UsernameValidator(maxLength = 0)
        }
    }

    @Test
    fun `constructor with negative max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        UsernameValidator(maxLength = -1)
        }
    }

    @Test
    fun `constructor with min greater than max throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        UsernameValidator(minLength = 20, maxLength = 10)
        }
    }

    @Test
    fun `constructor with min equal to max is valid`() {
        val validator = UsernameValidator(minLength = 5, maxLength = 5)
        assertTrue(validator.validate("abcde").isValid())
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate single character username at minimum length`() {
        val validator = UsernameValidator(minLength = 1)
        
        assertTrue(validator.validate("a").isValid())
        assertTrue(validator.validate("A").isValid())
    }

    @Test
    fun `validate username with all allowed characters`() {
        val validator = UsernameValidator(
            allowNumbers = true,
            allowUnderscores = true,
            allowHyphens = true,
            allowSpaces = true,
            mustStartWithLetter = false
        )
        
        assertTrue(validator.validate("a1_- ").isValid())
    }

    @Test
    fun `validate username validation order - required first`() {
        val validator = UsernameValidator()
        
        // Empty string should fail at Required, not at length or format checks
        val result = validator.validate("")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.Required)
    }

    @Test
    fun `validate username validation order - length before format`() {
        val validator = UsernameValidator(minLength = 5)
        
        // Short username should fail at length check, not format
        val result = validator.validate("ab")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.TooShort)
    }

    @Test
    fun `validate username with unicode characters`() {
        val validator = UsernameValidator()
        
        // Unicode characters should fail format check
        assertFalse(validator.validate("userñame").isValid())
        assertFalse(validator.validate("用户名").isValid())
    }

    @Test
    fun `validate username case sensitivity`() {
        val validator = UsernameValidator()
        
        // Username validation is case-sensitive (accepts both)
        assertTrue(validator.validate("Username").isValid())
        assertTrue(validator.validate("USERNAME").isValid())
        assertTrue(validator.validate("userName").isValid())
    }
}
