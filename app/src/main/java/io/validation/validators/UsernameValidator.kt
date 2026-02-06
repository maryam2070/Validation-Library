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
 * Validator for usernames with configurable character restrictions.
 * 
 * This validator performs comprehensive username validation including:
 * - Required field check (not blank)
 * - Length validation (configurable min/max)
 * - Character format validation using regex pattern
 * - Automatic whitespace trimming
 * 
 * **Validation Rules:**
 * 1. The username is trimmed (leading/trailing whitespace removed)
 * 2. The username must not be blank
 * 3. The username length must be within `minLength` and `maxLength` bounds
 * 4. The username must match the configured character pattern:
 *    - Letters (a-z, A-Z) are always allowed
 *    - Numbers (0-9) if `allowNumbers = true`
 *    - Underscores (_) if `allowUnderscores = true`
 *    - Hyphens (-) if `allowHyphens = true`
 *    - Spaces if `allowSpaces = true`
 *    - Must start with a letter if `mustStartWithLetter = true`
 * 
 * **Default Configuration:**
 * - Minimum length: 3 characters
 * - Maximum length: 30 characters
 * - Allows: letters, numbers, underscores, hyphens
 * - Does not allow: spaces
 * - Must start with a letter
 * 
 * @param minLength The minimum required username length (default: 3)
 * @param maxLength The maximum allowed username length (default: 30)
 * @param allowNumbers Whether numbers (0-9) are allowed (default: true)
 * @param allowUnderscores Whether underscores (_) are allowed (default: true)
 * @param allowHyphens Whether hyphens (-) are allowed (default: true)
 * @param allowSpaces Whether spaces are allowed (default: false)
 * @param mustStartWithLetter Whether the username must start with a letter (default: true)
 * 
 * @throws IllegalArgumentException if minLength <= 0, maxLength <= 0, or minLength > maxLength
 * 
 * Example:
 * ```
 * // Default validation (3-30 chars, alphanumeric with underscores/hyphens)
 * val validator = UsernameValidator()
 * validator.validate("john_doe")      // Returns Valid
 * validator.validate("user-123")      // Returns Valid
 * validator.validate("ab")            // Returns Invalid(TooShort(3))
 * validator.validate("  john_doe  ")  // Returns Valid (whitespace trimmed)
 * 
 * // Strict validation (letters only, no numbers, no special chars)
 * val validator = UsernameValidator(
 *     minLength = 5,
 *     maxLength = 20,
 *     allowNumbers = false,
 *     allowUnderscores = false,
 *     allowHyphens = false
 * )
 * validator.validate("username")      // Returns Valid
 * validator.validate("user123")       // Returns Invalid(InvalidFormat)
 * 
 * // Allow spaces
 * val validator = UsernameValidator(allowSpaces = true)
 * validator.validate("john doe")      // Returns Valid
 * 
 * // Don't require starting with letter
 * val validator = UsernameValidator(mustStartWithLetter = false)
 * validator.validate("123user")       // Returns Valid
 * 
 * // Error handling
 * val result = validator.validate("ab")
 * when (result) {
 *     is ValidationResult.Valid -> println("Username is valid")
 *     is ValidationResult.Invalid -> {
 *         when (result.error) {
 *             is ValidationError.Required -> println("Username is required")
 *             is ValidationError.TooShort -> println("Username is too short")
 *             is ValidationError.TooLong -> println("Username is too long")
 *             is ValidationError.InvalidFormat -> println("Username contains invalid characters")
 *             else -> println("Unknown error")
 *         }
 *     }
 * }
 * ```
 * 
 * @see ValidationError.Required
 * @see ValidationError.TooShort
 * @see ValidationError.TooLong
 * @see ValidationError.InvalidFormat
 * 
 * @since 1.0.0
 */
class UsernameValidator(
    private val minLength: Int = 3,
    private val maxLength: Int = 30,
    private val allowNumbers: Boolean = true,
    private val allowUnderscores: Boolean = true,
    private val allowHyphens: Boolean = true,
    private val allowSpaces: Boolean = false,
    private val mustStartWithLetter: Boolean = true
) : Validator<String> {
    
    init {
        require(minLength > 0) { "minLength must be positive, got $minLength" }
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
        require(minLength <= maxLength) {
            "minLength ($minLength) must be less than or equal to maxLength ($maxLength)"
        }
    }
    
    private val usernamePattern = buildUsernamePattern()
    
    private fun buildUsernamePattern(): Regex {
        // Build character class parts separately to avoid regex range issues
        // Order matters: hyphen must be escaped and placed appropriately
        val charClassParts = buildList {
            add("a-zA-Z")
            if (allowNumbers) add("0-9")
            if (allowUnderscores) add("_")
            if (allowSpaces) add("\\s")
            // Hyphen must be escaped to avoid being interpreted as range operator
            if (allowHyphens) add("\\-")
        }
        
        val allowedChars = charClassParts.joinToString("")
        
        // Optimize pattern: if mustStartWithLetter and only letters allowed, simplify
        val pattern = when {
            mustStartWithLetter && allowedChars == "a-zA-Z" -> {
                "^[a-zA-Z]+$"
            }
            mustStartWithLetter -> {
                "^[a-zA-Z][$allowedChars]*$"
            }
            else -> {
                "^[$allowedChars]+$"
            }
        }
        
        return Regex(pattern)
    }
    
    private val compositeValidator = PreprocessingValidator(
        transform = { it.trim() },
        validator = CompositeValidator(
            listOf(
                RequiredValidator,
                LengthValidator(min = minLength, max = maxLength),
                RegexValidator(pattern = usernamePattern)
            )
        )
    )
    
    /**
     * Validates a username.
     * 
     * The validation process involves:
     * 1. Trimming leading/trailing whitespace.
     * 2. Checking if the username is not blank.
     * 3. Checking if the username length is within the configured bounds.
     * 4. Checking if the username matches the configured character pattern.
     * 
     * @param value The username string to validate
     * @return [ValidationResult.Valid] if the username is valid,
     *         [ValidationResult.Invalid] with the appropriate error otherwise
     */
    override fun validate(value: String): ValidationResult {
        return compositeValidator.validate(value)
    }
}
