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
 * Validator for email addresses.
 * 
 * This validator performs comprehensive email validation including:
 * - Required field check (not blank)
 * - Maximum length validation (default: 255 characters)
 * - Email format validation using regex pattern
 * - Automatic whitespace trimming
 * 
 * **Validation Rules:**
 * 1. The email is trimmed (leading/trailing whitespace removed)
 * 2. The email must not be blank
 * 3. The email length must not exceed `maxLength` (default: 255)
 * 4. The email must match a standard email format pattern
 * 
 * **Email Format Pattern:**
 * The validator uses a regex pattern that accepts:
 * - Letters, numbers, and special characters (`+`, `.`, `_`, `%`, `-`) in the local part
 * - Standard domain format with TLD
 * - Multiple subdomains (e.g., `user@mail.example.com`)
 * 
 * @param maxLength The maximum allowed length for the email address (default: 255)
 * 
 * @throws IllegalArgumentException if `maxLength` is not positive
 * 
 * Example:
 * ```
 * // Default validation (max 255 characters)
 * val validator = EmailValidator()
 * validator.validate("user@example.com")        // Returns Valid
 * validator.validate("  user@example.com  ")     // Returns Valid (whitespace trimmed)
 * validator.validate("invalid")                  // Returns Invalid(InvalidFormat)
 * validator.validate("")                         // Returns Invalid(Required)
 * 
 * // Custom max length
 * val validator = EmailValidator(maxLength = 100)
 * validator.validate("user@example.com")         // Returns Valid
 * validator.validate("verylongemail@example.com") // May return Invalid(TooLong) if exceeds 100
 * 
 * // Error handling
 * val result = validator.validate("invalid-email")
 * when (result) {
 *     is ValidationResult.Valid -> println("Email is valid")
 *     is ValidationResult.Invalid -> {
 *         when (result.error) {
 *             is ValidationError.Required -> println("Email is required")
 *             is ValidationError.TooLong -> println("Email is too long")
 *             is ValidationError.InvalidFormat -> println("Email format is invalid")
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
class EmailValidator(
    private val maxLength: Int = 255
) : Validator<String> {
    
    init {
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
    }
    
    private val emailRegex = Regex(
        "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )
    
    private val compositeValidator = PreprocessingValidator(
        transform = { it.trim() },
        validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(max = maxLength),
                RegexValidator(
                    pattern = emailRegex
                )
            )
        )
    )
    
    /**
     * Validates an email address.
     * 
     * @param value The email address string to validate
     * @return [ValidationResult.Valid] if the email is valid,
     *         [ValidationResult.Invalid] with the appropriate error otherwise
     */
    override fun validate(value: String): ValidationResult {
        return compositeValidator.validate(value)
    }
}
