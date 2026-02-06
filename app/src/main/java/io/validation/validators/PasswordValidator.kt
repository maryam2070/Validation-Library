package io.validation.validators

import io.validation.core.CharacterType
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator
import io.validation.primitives.CharacterTypeValidator
import io.validation.primitives.LengthValidator
import io.validation.primitives.RequiredValidator
import io.validation.wrappers.CompositeValidator

/**
 * Validator for passwords with configurable requirements.
 * 
 * This validator performs comprehensive password validation including:
 * - Required field check (not blank)
 * - Length validation (configurable min/max)
 * - Character type requirements (digits, uppercase, lowercase, special characters)
 * 
 * **Validation Rules:**
 * 1. The password must not be blank ([RequiredValidator])
 * 2. The password length must be within `minLength` and `maxLength` bounds ([LengthValidator])
 * 3. The password must contain required character types based on configuration:
 *    - Digit (0-9) if `requireDigit = true`
 *    - Uppercase letter (A-Z) if `requireUpperCase = true`
 *    - Lowercase letter (a-z) if `requireLowerCase = true`
 *    - Special character if `requireSpecialCharacter = true`
 * 
 * **Important Security Note:**
 * Passwords are NOT trimmed before validation. This is intentional to preserve
 * leading/trailing spaces if they are part of the password, which is a security best practice.
 * 
 * @param minLength The minimum required password length (default: 8)
 * @param maxLength The maximum allowed password length (default: 128)
 * @param requireDigit Whether the password must contain at least one digit (default: true)
 * @param requireUpperCase Whether the password must contain at least one uppercase letter (default: true)
 * @param requireLowerCase Whether the password must contain at least one lowercase letter (default: true)
 * @param requireSpecialCharacter Whether the password must contain at least one special character (default: true)
 * 
 * @throws IllegalArgumentException if minLength <= 0, maxLength <= 0, or minLength > maxLength
 * 
 * Example:
 * ```
 * // Default validation (8-128 chars, all character types required)
 * val validator = PasswordValidator()
 * validator.validate("Password123!")  // Returns Valid
 * validator.validate("weak")          // Returns Invalid(TooShort(8))
 * validator.validate("password")      // Returns Invalid(MissingCharacter(UPPERCASE))
 * 
 * // Custom requirements
 * val validator = PasswordValidator(
 *     minLength = 12,
 *     maxLength = 64,
 *     requireDigit = true,
 *     requireUpperCase = true,
 *     requireLowerCase = true,
 *     requireSpecialCharacter = false  // No special character required
 * )
 * validator.validate("StrongPass123")  // Returns Valid
 * 
 * // Error handling
 * val result = validator.validate("weak")
 * when (result) {
 *     is ValidationResult.Valid -> println("Password is valid")
 *     is ValidationResult.Invalid -> {
 *         when (result.error) {
 *             is ValidationError.Required -> println("Password is required")
 *             is ValidationError.TooShort -> println("Password is too short")
 *             is ValidationError.TooLong -> println("Password is too long")
 *             is ValidationError.MissingCharacter -> {
 *                 println("Missing: ${result.error.characterType}")
 *             }
 *             else -> println("Validation failed")
 *         }
 *     }
 * }
 * ```
 * 
 * @see ValidationError.Required
 * @see ValidationError.TooShort
 * @see ValidationError.TooLong
 * @see ValidationError.MissingCharacter
 * 
 * @since 1.0.0
 */
class PasswordValidator(
    private val minLength: Int = 8,
    private val maxLength: Int = 128,
    private val requireDigit: Boolean = true,
    private val requireUpperCase: Boolean = true,
    private val requireLowerCase: Boolean = true,
    private val requireSpecialCharacter: Boolean = true
) : Validator<String> {
    
    init {
        require(minLength > 0) { "minLength must be positive, got $minLength" }
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
        require(minLength <= maxLength) {
            "minLength ($minLength) must be less than or equal to maxLength ($maxLength)"
        }
    }
    
    private val basicValidators = CompositeValidator(
        listOf(
            RequiredValidator,
            LengthValidator(min = minLength, max = maxLength)
        )
    )
    
    private val characterValidators = CompositeValidator(
        buildList {
            if (requireDigit) add(CharacterTypeValidator(CharacterType.DIGIT))
            if (requireUpperCase) add(CharacterTypeValidator(CharacterType.UPPERCASE))
            if (requireLowerCase) add(CharacterTypeValidator(CharacterType.LOWERCASE))
            if (requireSpecialCharacter) add(CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER))
        }
    )
    
    private val allValidators = CompositeValidator(
        listOf(
            basicValidators,
            characterValidators
        )
    )
    
    /**
     * Validates a password.
     * 
     * The validation process involves:
     * 1. Checking if the password is not blank.
     * 2. Checking if the password length is within the configured bounds.
     * 3. Checking if the password contains all required character types.
     * 
     * **Note:** The password is NOT trimmed before validation to preserve
     * leading/trailing spaces if they are intentionally part of the password.
     * 
     * @param value The password string to validate
     * @return [ValidationResult.Valid] if the password is valid,
     *         [ValidationResult.Invalid] with a specific [ValidationError] otherwise
     */
    override fun validate(value: String): ValidationResult {
        return allValidators.validate(value)
    }
}
