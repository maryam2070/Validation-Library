package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RequiredValidatorTest {

    @Test
    fun `validate empty string returns Required error`() {
        val result = RequiredValidator.validate("")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank string with spaces returns Required error`() {
        val result = RequiredValidator.validate("   ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank string with tabs returns Required error`() {
        val result = RequiredValidator.validate("\t\t")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank string with newlines returns Required error`() {
        val result = RequiredValidator.validate("\n\n")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank string with mixed whitespace returns Required error`() {
        val result = RequiredValidator.validate(" \t\n ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate non-blank string returns Valid`() {
        val result = RequiredValidator.validate("text")
        
        assertTrue(result.isValid())
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `validate string with leading whitespace returns Valid`() {
        val result = RequiredValidator.validate("  text")
        
        assertTrue(result.isValid())
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `validate string with trailing whitespace returns Valid`() {
        val result = RequiredValidator.validate("text  ")
        
        assertTrue(result.isValid())
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `validate string with surrounding whitespace returns Valid`() {
        val result = RequiredValidator.validate("  text  ")
        
        assertTrue(result.isValid())
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `validate single character returns Valid`() {
        val result = RequiredValidator.validate("a")
        
        assertTrue(result.isValid())
        assertTrue(result is ValidationResult.Valid)
    }
}
