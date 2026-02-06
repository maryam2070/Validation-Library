package io.validation.wrappers

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompositeValidatorTest {

    @Test
    fun `validate with empty list returns Valid`() {
        val validator = CompositeValidator<String>(emptyList())
        
        assertTrue(validator.validate("any").isValid())
        assertTrue(validator.validate("").isValid())
    }

    @Test
    fun `validate with single validator - passes`() {
        val validator = CompositeValidator(
            listOf(RequiredValidator)
        )
        
        assertTrue(validator.validate("text").isValid())
    }

    @Test
    fun `validate with single validator - fails`() {
        val validator = CompositeValidator(
            listOf(RequiredValidator)
        )
        
        val result = validator.validate("")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate with multiple validators - all pass`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = 3, max = 10),
                RegexValidator(pattern = Regex("^[a-z]+$"))
            )
        )
        
        assertTrue(validator.validate("hello").isValid())
    }

    @Test
    fun `validate with multiple validators - fails at first`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = 3, max = 10),
                RegexValidator(pattern = Regex("^[a-z]+$"))
            )
        )
        
        val result = validator.validate("")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate with multiple validators - fails at second`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = 5, max = 10),
                RegexValidator(pattern = Regex("^[a-z]+$"))
            )
        )
        
        val result = validator.validate("hi")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate with multiple validators - fails at third`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = 3, max = 10),
                RegexValidator(pattern = Regex("^[a-z]+$"))
            )
        )
        
        val result = validator.validate("HELLO")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    @Test
    fun `validate short-circuit evaluation - stops at first failure`() {
        var firstValidatorCalled = false
        var secondValidatorCalled = false
        
        val firstValidator = object : io.validation.core.Validator<String> {
            override fun validate(value: String): ValidationResult {
                firstValidatorCalled = true
                return ValidationResult.Invalid(ValidationError.Required)
            }
        }
        
        val secondValidator = object : io.validation.core.Validator<String> {
            override fun validate(value: String): ValidationResult {
                secondValidatorCalled = true
                return ValidationResult.Valid
            }
        }
        
        val validator = CompositeValidator(
            listOf(firstValidator, secondValidator)
        )
        
        val result = validator.validate("test")
        assertFalse(result.isValid())
        assertTrue(firstValidatorCalled)
        assertFalse(secondValidatorCalled) // Should not be called due to short-circuit
    }

    @Test
    fun `validate order matters - RequiredValidator first`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = 5)
            )
        )
        
        // Empty string should fail at RequiredValidator, not LengthValidator
        val result = validator.validate("")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate with PreprocessingValidator in chain`() {
        val validator = CompositeValidator(
            listOf(
                RequiredValidator,
                PreprocessingValidator(
                    transform = { it.trim() },
                    validator = LengthValidator(min = 5, max = 10)
                )
            )
        )
        
        assertTrue(validator.validate("  hello  ").isValid())
    }
}
