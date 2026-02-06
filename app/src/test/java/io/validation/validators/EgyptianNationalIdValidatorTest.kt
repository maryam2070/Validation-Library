package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EgyptianNationalIdValidatorTest {

    // ========== Valid National ID Tests ==========

    @Test
    fun `validate valid National ID returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        // Valid date: 95/01/23 (January 23, 1995)
        assertTrue(validator.validate("95012312345678").isValid())
        // Valid date: 00/12/31 (December 31, 2000)
        assertTrue(validator.validate("00123112345678").isValid())
        // Valid date: 99/01/01 (January 1, 1999)
        assertTrue(validator.validate("99010112345678").isValid())
    }

    @Test
    fun `validate valid National ID with trimmed whitespace returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        assertTrue(validator.validate("  95012312345678  ").isValid())
        assertTrue(validator.validate("\t95012312345678\t").isValid())
        assertTrue(validator.validate("\n95012312345678\n").isValid())
    }

    // ========== Required Validation Tests ==========

    @Test
    fun `validate empty National ID returns Required error`() {
        val validator = EgyptianNationalIdValidator()
        val result = validator.validate("")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank National ID returns Required error`() {
        val validator = EgyptianNationalIdValidator()
        val result = validator.validate("   ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    // ========== Length Validation Tests ==========

    @Test
    fun `validate National ID too short returns TooShort error`() {
        val validator = EgyptianNationalIdValidator()
        val result = validator.validate("9501231234567") // 13 digits
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooShort)
        assertTrue((error as ValidationError.TooShort).minLength == 14)
    }

    @Test
    fun `validate National ID too long returns TooLong error`() {
        val validator = EgyptianNationalIdValidator()
        val result = validator.validate("950123123456789") // 15 digits
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 14)
    }

    // ========== Format Validation Tests ==========

    @Test
    fun `validate National ID with non-digits returns InvalidFormat`() {
        val validator = EgyptianNationalIdValidator()
        
        assertFalse(validator.validate("9501231234567a").isValid())
        assertFalse(validator.validate("9501231234567-").isValid())
        assertFalse(validator.validate("9501231234567 ").isValid())
        assertFalse(validator.validate("abc12312345678").isValid())
    }

    @Test
    fun `validate National ID with invalid date returns InvalidFormat`() {
        val validator = EgyptianNationalIdValidator()
        
        // Invalid month: 00
        assertFalse(validator.validate("95002312345678").isValid())
        // Invalid month: 13
        assertFalse(validator.validate("95132312345678").isValid())
        // Invalid day: 00
        assertFalse(validator.validate("95010012345678").isValid())
        // Invalid day: 32
        assertFalse(validator.validate("95013212345678").isValid())
    }

    @Test
    fun `validate National ID with invalid governorate returns InvalidFormat`() {
        val validator = EgyptianNationalIdValidator()
        
        // Governorate code 000 (invalid)
        assertFalse(validator.validate("95012300012345").isValid())
    }

    @Test
    fun `validate National ID with valid governorate codes returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        // Valid governorate codes: 001-999
        assertTrue(validator.validate("95012300112345").isValid()) // 001
        assertTrue(validator.validate("95012312312345").isValid()) // 123
        assertTrue(validator.validate("95012399912345").isValid()) // 999
    }

    // ========== Date Validation Tests ==========

    @Test
    fun `validate National ID with valid dates returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        // Valid dates
        assertTrue(validator.validate("95010112345678").isValid()) // Jan 1
        assertTrue(validator.validate("95123112345678").isValid()) // Dec 31
        assertTrue(validator.validate("95021512345678").isValid()) // Feb 15
        assertTrue(validator.validate("95043012345678").isValid()) // Apr 30
    }

    @Test
    fun `validate National ID with invalid month returns InvalidFormat`() {
        val validator = EgyptianNationalIdValidator()
        
        // Month 00
        assertFalse(validator.validate("95002312345678").isValid())
        // Month 13
        assertFalse(validator.validate("95132312345678").isValid())
        // Month 20
        assertFalse(validator.validate("95202312345678").isValid())
    }

    @Test
    fun `validate National ID with invalid day returns InvalidFormat`() {
        val validator = EgyptianNationalIdValidator()
        
        // Day 00
        assertFalse(validator.validate("95010012345678").isValid())
        // Day 32
        assertFalse(validator.validate("95013212345678").isValid())
        // Day 40
        assertFalse(validator.validate("95014012345678").isValid())
    }


    // ========== Edge Cases ==========

    @Test
    fun `validate National ID validation order - required first`() {
        val validator = EgyptianNationalIdValidator()
        
        // Empty string should fail at Required, not at length or format checks
        val result = validator.validate("")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.Required)
    }

    @Test
    fun `validate National ID validation order - length before format`() {
        val validator = EgyptianNationalIdValidator()
        
        // Short ID should fail at length check, not format
        val result = validator.validate("950123")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.TooShort)
    }


    @Test
    fun `validate National ID with minimum valid values returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        // Minimum valid date: 00/01/01, minimum governorate: 001
        assertTrue(validator.validate("00010100112345").isValid())
    }

    @Test
    fun `validate National ID with maximum valid values returns Valid`() {
        val validator = EgyptianNationalIdValidator()
        
        // Maximum valid date: 99/12/31, maximum governorate: 999
        assertTrue(validator.validate("99123199912345").isValid())
    }
}
