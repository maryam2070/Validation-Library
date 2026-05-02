package io.validation.wrappers

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreprocessingValidatorTest {

    @Test
    fun `validate with trim transformation - valid`() {
        val validator = PreprocessingValidator(
            transform = { it.trim() },
            validator = LengthValidator(min = 5, max = 10)
        )
        
        assertTrue(validator.validate("  hello  ").isValid())
        assertTrue(validator.validate("hello").isValid())
    }

    @Test
    fun `validate with trim transformation - invalid after trim`() {
        val validator = PreprocessingValidator(
            transform = { it.trim() },
            validator = LengthValidator(min = 5, max = 10)
        )
        
        val result = validator.validate("  hi  ")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validate with uppercase transformation - valid`() {
        val validator = PreprocessingValidator(
            transform = { it.uppercase() },
            validator = RegexValidator(pattern = Regex("^[A-Z]+$"))
        )
        
        assertTrue(validator.validate("hello").isValid())
        assertTrue(validator.validate("WORLD").isValid())
    }

    @Test
    fun `validate with uppercase transformation - invalid`() {
        val validator = PreprocessingValidator(
            transform = { it.uppercase() },
            validator = RegexValidator(pattern = Regex("^[A-Z]+$"))
        )
        
        // Even after uppercase, if it contains numbers, it fails
        val result = validator.validate("hello123")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    @Test
    fun `validate with remove characters transformation - valid`() {
        val validator = PreprocessingValidator(
            transform = { it.replace("-", "").replace(" ", "") },
            validator = LengthValidator(min = 10, max = 15)
        )
        
        assertTrue(validator.validate("123-456-7890").isValid())
        assertTrue(validator.validate("123 456 7890").isValid())
    }

    @Test
    fun `validate with remove characters transformation - invalid`() {
        val validator = PreprocessingValidator(
            transform = { it.replace("-", "").replace(" ", "") },
            validator = LengthValidator(min = 10, max = 15)
        )
        
        val result = validator.validate("123-45")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
    }

    @Test
    fun `validate with multiple transformations`() {
        val validator = PreprocessingValidator(
            transform = { 
                it.trim()
                    .uppercase()
                    .replace(" ", "")
            },
            validator = RegexValidator(pattern = Regex("^[A-Z0-9]+$"))
        )
        
        assertTrue(validator.validate("  hello world 123  ").isValid())
    }

    @Test
    fun `validate transformation preserves original value for wrapped validator`() {
        var transformedValue: String? = null
        
        val wrappedValidator = object : io.validation.core.Validator<String> {
            override fun validate(value: String): ValidationResult {
                transformedValue = value
                return ValidationResult.Valid
            }
        }
        
        val validator = PreprocessingValidator(
            transform = { it.trim() },
            validator = wrappedValidator
        )
        
        validator.validate("  test  ")
        
        assertTrue(transformedValue == "test")
    }

    @Test
    fun `validate with RequiredValidator wrapped`() {
        val validator = PreprocessingValidator(
            transform = { it.trim() },
            validator = RequiredValidator
        )
        
        assertTrue(validator.validate("  text  ").isValid())
        
        val result = validator.validate("     ")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate with CompositeValidator wrapped`() {
        val validator = PreprocessingValidator(
            transform = { it.trim() },
            validator = CompositeValidator(
                listOf(
                    RequiredValidator,
                    LengthValidator(min = 5, max = 10)
                )
            )
        )
        
        assertTrue(validator.validate("  hello  ").isValid())
        
        val result = validator.validate("  hi  ")
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
    }
}
