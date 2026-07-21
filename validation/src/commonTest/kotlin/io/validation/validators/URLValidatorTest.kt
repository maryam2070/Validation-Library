package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class URLValidatorTest {

    // ========== Valid URL Tests ==========

    @Test
    fun `validate valid HTTPS URL returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com").isValid())
        assertTrue(validator.validate("https://www.example.com").isValid())
        assertTrue(validator.validate("https://subdomain.example.com").isValid())
        assertTrue(validator.validate("https://example.co.uk").isValid())
    }

    @Test
    fun `validate valid HTTP URL returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("http://example.com").isValid())
        assertTrue(validator.validate("http://www.example.com").isValid())
    }

    @Test
    fun `validate valid URL with path returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com/path").isValid())
        assertTrue(validator.validate("https://example.com/path/to/page").isValid())
        assertTrue(validator.validate("https://example.com/path/to/page.html").isValid())
    }

    @Test
    fun `validate valid URL with query parameters returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com?key=value").isValid())
        assertTrue(validator.validate("https://example.com?key1=value1&key2=value2").isValid())
        assertTrue(validator.validate("https://example.com/path?key=value").isValid())
    }

    @Test
    fun `validate valid URL with fragment returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com#section").isValid())
        assertTrue(validator.validate("https://example.com/path#section").isValid())
        assertTrue(validator.validate("https://example.com?key=value#section").isValid())
    }

    @Test
    fun `validate valid URL with port returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com:8080").isValid())
        assertTrue(validator.validate("https://example.com:8080/path").isValid())
    }

    @Test
    fun `validate valid URL with trimmed whitespace returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("  https://example.com  ").isValid())
        assertTrue(validator.validate("\thttps://example.com\t").isValid())
        assertTrue(validator.validate("\nhttps://example.com\n").isValid())
    }

    // ========== Required Validation Tests ==========

    @Test
    fun `validate empty URL returns Required error`() {
        val validator = URLValidator()
        val result = validator.validate("")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    @Test
    fun `validate blank URL returns Required error`() {
        val validator = URLValidator()
        val result = validator.validate("   ")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.Required)
    }

    // ========== Length Validation Tests ==========

    @Test
    fun `validate URL too long returns TooLong error`() {
        val validator = URLValidator(maxLength = 20)
        val result = validator.validate("https://verylongurl.com")
        
        assertFalse(result.isValid())
        assertTrue(result is ValidationResult.Invalid)
        
        val error = (result as ValidationResult.Invalid).error
        assertTrue(error is ValidationError.TooLong)
        assertTrue((error as ValidationError.TooLong).maxLength == 20)
    }

    @Test
    fun `validate URL at maximum length returns Valid`() {
        val validator = URLValidator(maxLength = 20)
        
        assertTrue(validator.validate("https://example.com").isValid()) // Exactly 20 chars
    }

    // ========== Format Validation Tests ==========

    @Test
    fun `validate URL without protocol returns InvalidFormat`() {
        val validator = URLValidator()
        
        assertFalse(validator.validate("example.com").isValid())
        assertFalse(validator.validate("www.example.com").isValid())
    }

    @Test
    fun `validate URL with invalid protocol returns InvalidFormat`() {
        val validator = URLValidator()
        
        assertFalse(validator.validate("ftp://example.com").isValid())
        assertFalse(validator.validate("file://example.com").isValid())
        assertFalse(validator.validate("mailto://example.com").isValid())
    }

    @Test
    fun `validate URL with invalid domain returns InvalidFormat`() {
        val validator = URLValidator()
        
        assertFalse(validator.validate("https://").isValid())
        assertFalse(validator.validate("https://.com").isValid())
        assertFalse(validator.validate("https://example").isValid())
        assertFalse(validator.validate("https://example.").isValid())
    }

    @Test
    fun `validate URL with spaces returns InvalidFormat`() {
        val validator = URLValidator()
        
        assertFalse(validator.validate("https://example .com").isValid())
        assertFalse(validator.validate("https://example.com/path with spaces").isValid())
    }

    // ========== HTTPS Only Tests ==========

    @Test
    fun `validate HTTP URL when requireHttps is true returns InvalidFormat`() {
        val validator = URLValidator(requireHttps = true)
        
        assertFalse(validator.validate("http://example.com").isValid())
        assertFalse(validator.validate("http://www.example.com").isValid())
    }

    @Test
    fun `validate HTTPS URL when requireHttps is true returns Valid`() {
        val validator = URLValidator(requireHttps = true)
        
        assertTrue(validator.validate("https://example.com").isValid())
        assertTrue(validator.validate("https://www.example.com").isValid())
    }

    @Test
    fun `validate HTTPS URL when requireHttps is false returns Valid`() {
        val validator = URLValidator(requireHttps = false)
        
        assertTrue(validator.validate("https://example.com").isValid())
        assertTrue(validator.validate("http://example.com").isValid())
    }

    // ========== Constructor Validation Tests ==========

    @Test
    fun `constructor with zero max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        URLValidator(maxLength = 0)
        }
    }

    @Test
    fun `constructor with negative max length throws exception`() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
        URLValidator(maxLength = -1)
        }
    }

    // ========== Edge Cases ==========

    @Test
    fun `validate URL with special characters in path returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com/path-with-hyphens").isValid())
        assertTrue(validator.validate("https://example.com/path_with_underscores").isValid())
        assertTrue(validator.validate("https://example.com/path.with.dots").isValid())
    }

    @Test
    fun `validate URL with encoded characters returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com/path%20with%20spaces").isValid())
        assertTrue(validator.validate("https://example.com/path?key=value%20with%20spaces").isValid())
    }

    @Test
    fun `validate URL with subdomain returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://sub.example.com").isValid())
        assertTrue(validator.validate("https://sub.sub.example.com").isValid())
        assertTrue(validator.validate("https://www.sub.example.com").isValid())
    }

    @Test
    fun `validate URL with top-level domain returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example.com").isValid())
        assertTrue(validator.validate("https://example.org").isValid())
        assertTrue(validator.validate("https://example.co.uk").isValid())
        assertTrue(validator.validate("https://example.io").isValid())
    }

    @Test
    fun `validate URL validation order - required first`() {
        val validator = URLValidator()
        
        // Empty string should fail at Required, not at length or format checks
        val result = validator.validate("")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.Required)
    }

    @Test
    fun `validate URL validation order - length before format`() {
        val validator = URLValidator(maxLength = 5)
        
        // Long URL should fail at length check, not format
        val result = validator.validate("https://verylongurl.com")
        assertTrue(result is ValidationResult.Invalid)
        assertTrue((result as ValidationResult.Invalid).error is ValidationError.TooLong)
    }

    @Test
    fun `validate URL with numbers in domain returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example123.com").isValid())
        assertTrue(validator.validate("https://123example.com").isValid())
    }

    @Test
    fun `validate URL with hyphens in domain returns Valid`() {
        val validator = URLValidator()
        
        assertTrue(validator.validate("https://example-site.com").isValid())
        assertTrue(validator.validate("https://my-example-site.com").isValid())
    }
}
