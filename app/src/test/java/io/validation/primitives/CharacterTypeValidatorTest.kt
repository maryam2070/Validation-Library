package io.validation.primitives

import io.validation.core.CharacterType
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterTypeValidatorTest {

    // ========== DIGIT Tests ==========

    @Test
    fun `validate string with digits returns Valid for DIGIT`() {
        val validator = CharacterTypeValidator(CharacterType.DIGIT)
        
        assertTrue(validator.validate("password123").isValid())
        assertTrue(validator.validate("123").isValid())
        assertTrue(validator.validate("abc123def").isValid())
        assertTrue(validator.validate("0").isValid())
        assertTrue(validator.validate("9").isValid())
    }

    @Test
    fun `validate string without digits returns MissingCharacter DIGIT`() {
        val validator = CharacterTypeValidator(CharacterType.DIGIT)
        val result = validator.validate("password")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.MissingCharacter)
        assertTrue((error as ValidationError.MissingCharacter).characterType == CharacterType.DIGIT)
    }

    // ========== UPPERCASE Tests ==========

    @Test
    fun `validate string with uppercase letters returns Valid for UPPERCASE`() {
        val validator = CharacterTypeValidator(CharacterType.UPPERCASE)
        
        assertTrue(validator.validate("Password").isValid())
        assertTrue(validator.validate("PASSWORD").isValid())
        assertTrue(validator.validate("ABC").isValid())
        assertTrue(validator.validate("A").isValid())
        assertTrue(validator.validate("passwordP").isValid())
    }

    @Test
    fun `validate string without uppercase letters returns MissingCharacter UPPERCASE`() {
        val validator = CharacterTypeValidator(CharacterType.UPPERCASE)
        val result = validator.validate("password")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.MissingCharacter)
        assertTrue((error as ValidationError.MissingCharacter).characterType == CharacterType.UPPERCASE)
    }

    // ========== LOWERCASE Tests ==========

    @Test
    fun `validate string with lowercase letters returns Valid for LOWERCASE`() {
        val validator = CharacterTypeValidator(CharacterType.LOWERCASE)
        
        assertTrue(validator.validate("password").isValid())
        assertTrue(validator.validate("Password").isValid())
        assertTrue(validator.validate("abc").isValid())
        assertTrue(validator.validate("a").isValid())
        assertTrue(validator.validate("PASSWORDp").isValid())
    }

    @Test
    fun `validate string without lowercase letters returns MissingCharacter LOWERCASE`() {
        val validator = CharacterTypeValidator(CharacterType.LOWERCASE)
        val result = validator.validate("PASSWORD")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.MissingCharacter)
        assertTrue((error as ValidationError.MissingCharacter).characterType == CharacterType.LOWERCASE)
    }

    // ========== SPECIAL_CHARACTER Tests ==========

    @Test
    fun `validate string with special characters returns Valid for SPECIAL_CHARACTER`() {
        val validator = CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER)
        
        assertTrue(validator.validate("password!").isValid())
        assertTrue(validator.validate("pass@word").isValid())
        assertTrue(validator.validate("pass#word").isValid())
        assertTrue(validator.validate("pass$ word").isValid())
        assertTrue(validator.validate("pass%word").isValid())
        assertTrue(validator.validate("pass&word").isValid())
        assertTrue(validator.validate("pass*word").isValid())
        assertTrue(validator.validate("pass+word").isValid())
        assertTrue(validator.validate("pass-word").isValid())
        assertTrue(validator.validate("pass_word").isValid())
    }

    @Test
    fun `validate string without special characters returns MissingCharacter SPECIAL_CHARACTER`() {
        val validator = CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER)
        val result = validator.validate("password")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.MissingCharacter)
        assertTrue((error as ValidationError.MissingCharacter).characterType == CharacterType.SPECIAL_CHARACTER)
    }

    @Test
    fun `validate string with whitespace but no special characters returns MissingCharacter SPECIAL_CHARACTER`() {
        val validator = CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER)
        val result = validator.validate("password 123")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.MissingCharacter)
        assertTrue((error as ValidationError.MissingCharacter).characterType == CharacterType.SPECIAL_CHARACTER)
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate empty string returns MissingCharacter for all types`() {
        val digitValidator = CharacterTypeValidator(CharacterType.DIGIT)
        val upperValidator = CharacterTypeValidator(CharacterType.UPPERCASE)
        val lowerValidator = CharacterTypeValidator(CharacterType.LOWERCASE)
        val specialValidator = CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER)
        
        assertFalse(digitValidator.validate("").isValid())
        assertFalse(upperValidator.validate("").isValid())
        assertFalse(lowerValidator.validate("").isValid())
        assertFalse(specialValidator.validate("").isValid())
    }

}
