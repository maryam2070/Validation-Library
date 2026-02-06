package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegexValidatorTest {

    // ========== Basic Pattern Matching Tests ==========

    @Test
    fun `validate with simple pattern - matches`() {
        val validator = RegexValidator(pattern = Regex("^[a-z]+$"))
        
        assertTrue(validator.validate("hello").isValid())
        assertTrue(validator.validate("world").isValid())
        assertTrue(validator.validate("abc").isValid())
    }

    @Test
    fun `validate with simple pattern - does not match`() {
        val validator = RegexValidator(pattern = Regex("^[a-z]+$"))
        
        assertFalse(validator.validate("Hello").isValid())
        assertFalse(validator.validate("123").isValid())
        assertFalse(validator.validate("hello123").isValid())
        assertFalse(validator.validate("hello world").isValid())
    }

    @Test
    fun `validate with digits pattern - matches`() {
        val validator = RegexValidator(pattern = Regex("^[0-9]+$"))
        
        assertTrue(validator.validate("123").isValid())
        assertTrue(validator.validate("456789").isValid())
        assertTrue(validator.validate("0").isValid())
    }

    @Test
    fun `validate with digits pattern - does not match`() {
        val validator = RegexValidator(pattern = Regex("^[0-9]+$"))
        
        assertFalse(validator.validate("abc").isValid())
        assertFalse(validator.validate("12a").isValid())
        assertFalse(validator.validate(" 123").isValid())
    }

    @Test
    fun `validate with alphanumeric pattern - matches`() {
        val validator = RegexValidator(pattern = Regex("^[a-zA-Z0-9]+$"))
        
        assertTrue(validator.validate("hello123").isValid())
        assertTrue(validator.validate("WORLD456").isValid())
        assertTrue(validator.validate("abc123XYZ").isValid())
    }

    @Test
    fun `validate with alphanumeric pattern - does not match`() {
        val validator = RegexValidator(pattern = Regex("^[a-zA-Z0-9]+$"))
        
        assertFalse(validator.validate("hello-world").isValid())
        assertFalse(validator.validate("hello world").isValid())
        assertFalse(validator.validate("hello@world").isValid())
    }

    // ========== Error Type Tests ==========

    @Test
    fun `validate with default error - returns InvalidFormat`() {
        val validator = RegexValidator(pattern = Regex("^[a-z]+$"))
        val result = validator.validate("Hello")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    @Test
    fun `validate with custom error - returns custom error`() {
        val customError = ValidationError.InvalidFormat
        val validator = RegexValidator(
            pattern = Regex("^[0-9]+$"),
            error = customError
        )
        
        val result = validator.validate("abc")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    @Test
    fun `validate with null error - uses default InvalidFormat`() {
        val validator = RegexValidator(
            pattern = Regex("^[a-z]+$"),
            error = null
        )
        
        val result = validator.validate("123")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate empty string - pattern dependent`() {
        val validator = RegexValidator(pattern = Regex("^$"))
        
        assertTrue(validator.validate("").isValid())
    }

    @Test
    fun `validate empty string - pattern requires content`() {
        val validator = RegexValidator(pattern = Regex("^[a-z]+$"))
        
        assertFalse(validator.validate("").isValid())
    }

    @Test
    fun `validate with anchors - full string match`() {
        val validator = RegexValidator(pattern = Regex("^hello$"))
        
        assertTrue(validator.validate("hello").isValid())
        assertFalse(validator.validate("hello world").isValid())
        assertFalse(validator.validate("say hello").isValid())
    }

    @Test
    fun `validate without anchors - full string match still required`() {
        // Regex.matches() requires full string match even without anchors
        val validator = RegexValidator(pattern = Regex("hello"))
        
        assertTrue(validator.validate("hello").isValid())
        assertFalse(validator.validate("hello world").isValid())
    }

    @Test
    fun `validate with complex pattern - email-like`() {
        val validator = RegexValidator(
            pattern = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
        )
        
        assertTrue(validator.validate("user@example.com").isValid())
        assertTrue(validator.validate("test.email@domain.co.uk").isValid())
        assertFalse(validator.validate("invalid").isValid())
        assertFalse(validator.validate("@example.com").isValid())
    }

    @Test
    fun `validate with special characters in pattern`() {
        val validator = RegexValidator(pattern = Regex("^[a-z]+-[0-9]+$"))
        
        assertTrue(validator.validate("hello-123").isValid())
        assertFalse(validator.validate("hello123").isValid())
        assertFalse(validator.validate("hello-").isValid())
    }
}
