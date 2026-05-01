package io.validation.core


import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MessageResolverTest {

    @Test
    fun `should resolve required error`() {
        val result = ValidationResult.Invalid(ValidationError.Required)
        assertEquals("Name is required", result.getMessage("Name"))
    }

    @Test
    fun `should resolve too short error`() {
        val result = ValidationResult.Invalid(ValidationError.TooShort(8))
        assertEquals("Password is too short (min 8 characters)", result.getMessage("Password"))
    }

    @Test
    fun `should resolve missing character errors`() {
        val digitError = ValidationResult.Invalid(ValidationError.MissingCharacter(CharacterType.DIGIT))
        assertEquals("Password must contain at least one digit", digitError.getMessage("Password"))
        
        val specialError = ValidationResult.Invalid(ValidationError.MissingCharacter(CharacterType.SPECIAL_CHARACTER))
        assertEquals("Password must contain at least one special character", specialError.getMessage("Password"))
    }

    @Test
    fun `should resolve numeric errors`() {
        val smallError = ValidationResult.Invalid(ValidationError.TooSmall(18))
        assertEquals("Age must be at least 18", smallError.getMessage("Age"))
    }

    @Test
    fun `should return null for valid result`() {
        val result = ValidationResult.Valid
        assertNull(result.getMessage("Any"))
    }
}
