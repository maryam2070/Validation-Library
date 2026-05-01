package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.primitives.EqualityValidator
import io.validation.primitives.RequiredValidator
import io.validation.validators.EmailValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntRangeValidatorTest {

    @Test
    fun `should be valid when within range`() {
        val validator = IntRangeValidator(min = 10.0, max = 20.0)
        assertTrue(validator.validate(15).isValid())
        assertTrue(validator.validate(10).isValid())
        assertTrue(validator.validate(20).isValid())
    }

    @Test
    fun `should be invalid when below minimum`() {
        val validator = IntRangeValidator(min = 10.0)
        val result = validator.validate(5)
        
        assertFalse(result.isValid())
        assertEquals(ValidationError.TooSmall(10), result.validationError())
    }

    @Test
    fun `should be invalid when above maximum`() {
        val validator = IntRangeValidator(max = 100.0)
        val result = validator.validate(150)
        
        assertFalse(result.isValid())
        assertEquals(ValidationError.TooLarge(100), result.validationError())
    }

    @Test
    fun `should handle different numeric types`() {
        val validator = IntRangeValidator(min = 0.0, max = 1.0)
        assertTrue(validator.validate(0.5).isValid())
        assertTrue(validator.validate(1L).isValid())
        assertTrue(validator.validate(0.1f).isValid())
    }
}
