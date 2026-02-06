package io.validation.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationResultTest {

    @Test
    fun `isValid returns true for Valid`() {
        val result = ValidationResult.Valid
        
        assertTrue(result.isValid())
    }

    @Test
    fun `isValid returns false for Invalid`() {
        val result = ValidationResult.Invalid(ValidationError.Required)
        
        assertFalse(result.isValid())
    }

    @Test
    fun `validationError returns null for Valid`() {
        val result = ValidationResult.Valid
        
        assertNull(result.validationError())
    }

    @Test
    fun `validationError returns error for Invalid`() {
        val error = ValidationError.Required
        val result = ValidationResult.Invalid(error)
        
        val returnedError = result.validationError()
        assertTrue(returnedError is ValidationError.Required)
    }

    @Test
    fun `validationError returns correct error type`() {
        val tooShortError = ValidationError.TooShort(minLength = 5)
        val result = ValidationResult.Invalid(tooShortError)
        
        val returnedError = result.validationError()
        assertTrue(returnedError is ValidationError.TooShort)
        assertTrue((returnedError as ValidationError.TooShort).minLength == 5)
    }

    @Test
    fun `validationError returns TooLong error with properties`() {
        val tooLongError = ValidationError.TooLong(maxLength = 10, exactLength = true)
        val result = ValidationResult.Invalid(tooLongError)
        
        val returnedError = result.validationError()
        assertTrue(returnedError is ValidationError.TooLong)
        assertTrue((returnedError as ValidationError.TooLong).maxLength == 10)
        assertTrue((returnedError as ValidationError.TooLong).exactLength)
    }

    @Test
    fun `validationError returns InvalidFormat error`() {
        val result = ValidationResult.Invalid(ValidationError.InvalidFormat)
        
        val returnedError = result.validationError()
        assertTrue(returnedError is ValidationError.InvalidFormat)
    }
}
