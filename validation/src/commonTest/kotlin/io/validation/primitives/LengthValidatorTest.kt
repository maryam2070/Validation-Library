package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class LengthValidatorTest {

    // ========== Minimum Length Only Tests ==========

    @Test
    fun `validate with min length only - valid`() {
        val validator = LengthValidator(min = 5)
        
        assertTrue(validator.validate("hello").isValid())
        assertTrue(validator.validate("world").isValid())
        assertTrue(validator.validate("hello world").isValid())
    }

    @Test
    fun `validate with min length only - too short`() {
        val validator = LengthValidator(min = 5)
        val result = validator.validate("hi")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate with min length only - exactly at minimum`() {
        val validator = LengthValidator(min = 5)
        
        assertTrue(validator.validate("hello").isValid())
    }

    // ========== Maximum Length Only Tests ==========

    @Test
    fun `validate with max length only - valid`() {
        val validator = LengthValidator(max = 10)
        
        assertTrue(validator.validate("short").isValid())
        assertTrue(validator.validate("").isValid())
        assertTrue(validator.validate("1234567890").isValid()) // Exactly 10
    }

    @Test
    fun `validate with max length only - too long`() {
        val validator = LengthValidator(max = 10)
        val result = validator.validate("this is too long")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 10)
        assertFalse((error as ValidationError.TooLong).exactLength)
    }

    @Test
    fun `validate with max length only - exactly at maximum`() {
        val validator = LengthValidator(max = 10)
        
        assertTrue(validator.validate("1234567890").isValid())
    }

    // ========== Both Min and Max Tests ==========

    @Test
    fun `validate with both min and max - valid`() {
        val validator = LengthValidator(min = 5, max = 10)
        
        assertTrue(validator.validate("hello").isValid())
        assertTrue(validator.validate("world").isValid())
        assertTrue(validator.validate("1234567890").isValid())
    }

    @Test
    fun `validate with both min and max - too short`() {
        val validator = LengthValidator(min = 5, max = 10)
        val result = validator.validate("hi")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate with both min and max - too long`() {
        val validator = LengthValidator(min = 5, max = 10)
        val result = validator.validate("this is too long")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 10)
        assertFalse((error as ValidationError.TooLong).exactLength)
    }

    // ========== Exact Length Tests ==========

    @Test
    fun `validate with exact length - valid`() {
        val validator = LengthValidator(min = 5, max = 5)
        
        assertTrue(validator.validate("hello").isValid())
    }

    @Test
    fun `validate with exact length - too short`() {
        val validator = LengthValidator(min = 5, max = 5)
        val result = validator.validate("hi")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate with exact length - too long`() {
        val validator = LengthValidator(min = 5, max = 5)
        val result = validator.validate("world!")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 5)
        assertTrue((error as ValidationError.TooLong).exactLength)
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate with min zero`() {
        val validator = LengthValidator(min = 0)
        
        assertTrue(validator.validate("").isValid())
        assertTrue(validator.validate("a").isValid())
    }

    @Test
    fun `validate with max zero`() {
        val validator = LengthValidator(max = 0)
        
        assertTrue(validator.validate("").isValid())
        
        val result = validator.validate("a")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 0)
    }

    @Test
    fun `validate with both null`() {
        val validator = LengthValidator()
        
        assertTrue(validator.validate("").isValid())
        assertTrue(validator.validate("any string").isValid())
    }

    // ========== Constructor Validation Tests ==========

    @Test
    fun `constructor with negative min throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        LengthValidator(min = -1)
        }
    }

    @Test
    fun `constructor with negative max throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        LengthValidator(max = -1)
        }
    }

    @Test
    fun `constructor with min greater than max throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        LengthValidator(min = 10, max = 5)
        }
    }

    @Test
    fun `constructor with min equal to max is valid`() {
        val validator = LengthValidator(min = 5, max = 5)
        assertTrue(validator.validate("hello").isValid())
    }

    @Test
    fun `constructor with min zero and max zero is valid`() {
        val validator = LengthValidator(min = 0, max = 0)
        assertTrue(validator.validate("").isValid())
    }
}
