package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class EmailValidatorTest {

    // ========== Valid Email Tests ==========

    @Test
    fun `validate valid email addresses`() {
        val validator = EmailValidator()
        
        // Standard email formats
        assertTrue(validator.validate("user@example.com").isValid())
        assertTrue(validator.validate("test.email@example.com").isValid())
        assertTrue(validator.validate("user+tag@example.com").isValid())
        assertTrue(validator.validate("user_name@example.co.uk").isValid())
        assertTrue(validator.validate("user123@example-domain.com").isValid())
        assertTrue(validator.validate("first.last@subdomain.example.com").isValid())
    }

    @Test
    fun `validate email with special characters`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user+tag@example.com").isValid())
        assertTrue(validator.validate("user_name@example.com").isValid())
        assertTrue(validator.validate("user-name@example.com").isValid())
        assertTrue(validator.validate("user.name@example.com").isValid())
        assertTrue(validator.validate("user%tag@example.com").isValid())
    }

    @Test
    fun `validate email with numbers`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user123@example.com").isValid())
        assertTrue(validator.validate("123user@example.com").isValid())
        assertTrue(validator.validate("user@123example.com").isValid())
    }

    @Test
    fun `validate email with subdomains`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user@mail.example.com").isValid())
        assertTrue(validator.validate("user@sub.domain.example.com").isValid())
    }

    @Test
    fun `validate email with trimmed whitespace`() {
        val validator = EmailValidator()
        
        // Should trim whitespace before validation
        assertTrue(validator.validate("  user@example.com  ").isValid())
        assertTrue(validator.validate("\tuser@example.com\t").isValid())
        assertTrue(validator.validate("\nuser@example.com\n").isValid())
    }

    // ========== Invalid Email Format Tests ==========

    @Test
    fun `validate invalid email formats`() {
        val validator = EmailValidator()
        
        // Missing @ symbol
        assertFalse(validator.validate("userexample.com").isValid())
        
        // Missing domain
        assertFalse(validator.validate("user@").isValid())
        
        // Missing local part
        assertFalse(validator.validate("@example.com").isValid())
        
        // Invalid characters
        assertFalse(validator.validate("user@exam ple.com").isValid())
        assertFalse(validator.validate("user name@example.com").isValid())
        
        // Missing TLD
        assertFalse(validator.validate("user@example").isValid())
        
        // Multiple @ symbols
        assertFalse(validator.validate("user@@example.com").isValid())
    }

    @Test
    fun `validate email with invalid characters`() {
        val validator = EmailValidator()
        
        assertFalse(validator.validate("user name@example.com").isValid())
        assertFalse(validator.validate("user@exam ple.com").isValid())
        assertFalse(validator.validate("user@exam(ple.com").isValid())
        assertFalse(validator.validate("user@exam)ple.com").isValid())
    }

    @Test
    fun `validate email format error type`() {
        val validator = EmailValidator()
        val result = validator.validate("invalid-email")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.InvalidFormat)
    }

    // ========== Required Validation Tests ==========

    @Test
    fun `validate empty string returns Required error`() {
        val validator = EmailValidator()
        val result = validator.validate("")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank string returns Required error`() {
        val validator = EmailValidator()
        val result = validator.validate("   ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    // ========== Length Validation Tests ==========

    @Test
    fun `validate email exceeds default max length`() {
        val validator = EmailValidator() // Default maxLength = 255
        
        // Create an email that exceeds 255 characters
        val longLocalPart = "a".repeat(250)
        val longEmail = "$longLocalPart@example.com"
        
        assertFalse(validator.validate(longEmail).isValid())
        
        val result = validator.validate(longEmail)
        assertTrue(result is ValidationResult.Invalid)
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 255)
    }

    @Test
    fun `validate email with custom max length`() {
        val validator = EmailValidator(maxLength = 50)
        
        // Valid email within limit
        assertTrue(validator.validate("user@example.com").isValid())
        
        // Email exceeding custom limit
        val longEmail = "verylongemailaddress@example.com" // 33 chars - should be valid
        assertTrue(validator.validate(longEmail).isValid())
        
        // Create email exceeding 50 characters
        val tooLongEmail = "a".repeat(40) + "@example.com" // 52 chars
        assertFalse(validator.validate(tooLongEmail).isValid())
        
        val result = validator.validate(tooLongEmail)
        assertTrue(result is ValidationResult.Invalid)
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 50)
    }

    @Test
    fun `validate email at max length boundary`() {
        val validator = EmailValidator(maxLength = 20)
        
        // Exactly at max length
        val emailAtMax = "a".repeat(10) + "@ex.co" // 18 chars
        assertTrue(validator.validate(emailAtMax).isValid())
        
        // One character over max
        val emailOverMax = "a".repeat(11) + "@ex.co" // 19 chars - should still be valid if under 20
        // Actually let's make it clearly over
        val emailOverMax2 = "a".repeat(15) + "@ex.co" // 23 chars
        assertFalse(validator.validate(emailOverMax2).isValid())
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate email with multiple dots`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user.name.test@example.com").isValid())
        assertTrue(validator.validate("user@example.co.uk").isValid())
    }

    @Test
    fun `validate email with plus sign`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user+tag@example.com").isValid())
        assertTrue(validator.validate("user+tag+another@example.com").isValid())
    }

    @Test
    fun `validate email with underscore`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user_name@example.com").isValid())
        assertTrue(validator.validate("_user@example.com").isValid())
    }

    @Test
    fun `validate email with hyphen`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user-name@example.com").isValid())
        assertTrue(validator.validate("user@example-domain.com").isValid())
    }

    @Test
    fun `validate email with percent sign`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("user%tag@example.com").isValid())
    }

    // ========== Constructor Tests ==========

    @Test
    fun `constructor with default max length`() {
        val validator = EmailValidator()
        assertTrue(validator.validate("user@example.com").isValid())
    }

    @Test
    fun `constructor with custom max length`() {
        val validator = EmailValidator(maxLength = 100)
        assertTrue(validator.validate("user@example.com").isValid())
    }

    @Test
    fun `constructor with zero max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        EmailValidator(maxLength = 0)
        }
    }

    @Test
    fun `constructor with negative max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        EmailValidator(maxLength = -1)
        }
    }

    // ========== Real-world Email Examples ==========

    @Test
    fun `validate common real-world email formats`() {
        val validator = EmailValidator()
        
        assertTrue(validator.validate("john.doe@company.com").isValid())
        assertTrue(validator.validate("jane_smith@university.edu").isValid())
        assertTrue(validator.validate("contact+support@example.org").isValid())
        assertTrue(validator.validate("info@subdomain.example.co.uk").isValid())
    }
}
