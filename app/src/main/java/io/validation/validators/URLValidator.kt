package io.validation.validators

import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator
import io.validation.wrappers.CompositeValidator
import io.validation.wrappers.PreprocessingValidator
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator for URLs (Uniform Resource Locators).
 * 
 * This validator performs comprehensive URL validation including:
 * - Required field check (not blank)
 * - Maximum length validation (default: 2048 characters)
 * - URL format validation using regex pattern
 * - Automatic whitespace trimming
 * 
 * **Validation Rules:**
 * 1. The URL is trimmed (leading/trailing whitespace removed)
 * 2. The URL must not be blank
 * 3. The URL length must not exceed `maxLength` (default: 2048)
 * 4. The URL must match a standard URL format pattern:
 *    - Must start with `http://` or `https://`
 *    - Valid domain format (e.g., `example.com`, `subdomain.example.com`)
 *    - Optional port number (e.g., `:8080`, `:443`)
 *    - Optional path, query parameters, and fragments
 *    - Valid characters for each URL component
 * 
 * **URL Format Pattern:**
 * The validator uses a regex pattern that accepts:
 * - Protocol: `http://` or `https://`
 * - Domain: letters, numbers, hyphens, dots (e.g., `example.com`, `sub.example.com`)
 * - Port: optional port number (e.g., `:8080`, `:443`)
 * - Path: letters, numbers, and common URL-safe characters
 * - Query parameters: `?key=value&key2=value2`
 * - Fragments: `#section`
 * 
 * **Note:** This validator checks URL format, not whether the URL is accessible.
 * 
 * @param maxLength The maximum allowed length for the URL (default: 2048)
 * @param requireHttps Whether only HTTPS URLs are allowed (default: false)
 * 
 * @throws IllegalArgumentException if `maxLength` is not positive
 * 
 * Example:
 * ```
 * // Default validation (max 2048 characters, http/https allowed)
 * val validator = URLValidator()
 * validator.validate("https://example.com")           // Returns Valid
 * validator.validate("http://example.com/path")      // Returns Valid
 * validator.validate("https://sub.example.com/path?q=1") // Returns Valid
 * validator.validate("invalid-url")                  // Returns Invalid(InvalidFormat)
 * validator.validate("")                             // Returns Invalid(Required)
 * 
 * // HTTPS only
 * val validator = URLValidator(requireHttps = true)
 * validator.validate("https://example.com")          // Returns Valid
 * validator.validate("http://example.com")           // Returns Invalid(InvalidFormat)
 * 
 * // Custom max length
 * val validator = URLValidator(maxLength = 100)
 * validator.validate("https://example.com")         // Returns Valid
 * validator.validate("https://verylongurl...")      // May return Invalid(TooLong) if exceeds 100
 * 
 * // Error handling
 * val result = validator.validate("invalid-url")
 * when (result) {
 *     is ValidationResult.Valid -> println("URL is valid")
 *     is ValidationResult.Invalid -> {
 *         when (result.error) {
 *             is ValidationError.Required -> println("URL is required")
 *             is ValidationError.TooLong -> println("URL is too long")
 *             is ValidationError.InvalidFormat -> println("URL format is invalid")
 *             else -> println("Unknown error")
 *         }
 *     }
 * }
 * ```
 * 
 * @see ValidationError.Required
 * @see ValidationError.TooLong
 * @see ValidationError.InvalidFormat
 * 
 * @since 1.0.0
 */
class URLValidator(
    private val maxLength: Int = 2048,
    private val requireHttps: Boolean = false
) : Validator<String> {
    
    init {
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
    }
    
    private val urlRegex = buildUrlPattern()
    
    private fun buildUrlPattern(): Regex {
        // Protocol: http:// or https://
        val protocol = if (requireHttps) "https://" else "https?://"
        
        // Domain: alphanumeric segments separated by dots, hyphens allowed in middle
        // Pattern ensures segments start and end with alphanumeric (hyphens only in middle)
        val domainSegment = "[a-zA-Z0-9]([a-zA-Z0-9\\-]*[a-zA-Z0-9])*"
        val domain = "($domainSegment\\.)+$domainSegment"
        
        // Port: optional port number (1-65535, simplified to 1-5 digits)
        val port = "(:[0-9]{1,5})?"
        
        // URL-safe characters (excluding ? and # which are delimiters)
        val urlSafeChars = "a-zA-Z0-9\\-._~:/\\[\\]@!$&'()*+,;=%"
        
        // Path, query, and fragment (all optional)
        val path = "(/[$urlSafeChars]*)?"
        val query = "(\\?[$urlSafeChars]*)?"
        val fragment = "(#[$urlSafeChars]*)?"
        
        // Combine all parts
        val pattern = "^$protocol$domain$port$path$query$fragment$"
        
        return Regex(pattern)
    }
    
    private val compositeValidator = PreprocessingValidator(
        transform = { it.trim() },
        validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(max = maxLength),
                RegexValidator(pattern = urlRegex)
            )
        )
    )
    
    /**
     * Validates a URL.
     * 
     * The validation process involves:
     * 1. Trimming leading/trailing whitespace.
     * 2. Checking if the URL is not blank.
     * 3. Checking if the URL length does not exceed the configured maximum length.
     * 4. Checking if the URL matches the standard URL format pattern.
     * 
     * @param value The URL string to validate
     * @return [ValidationResult.Valid] if the URL is valid,
     *         [ValidationResult.Invalid] with the appropriate error otherwise
     */
    override fun validate(value: String): ValidationResult {
        return compositeValidator.validate(value)
    }
}
