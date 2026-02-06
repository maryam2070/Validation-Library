package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validates that a string matches a regular expression pattern.
 * 
 * This validator checks if the entire string matches the provided regex pattern.
 * If a custom error is specified, it will be used instead of the default [ValidationError.InvalidFormat].
 * 
 * **Pattern Matching:**
 * - Uses [Regex.matches()] which requires the entire string to match
 * - For partial matching, use anchors in your regex (e.g., `^pattern$`)
 * 
 * @param pattern The regular expression pattern to match against
 * @param error Optional custom error to use when validation fails.
 *             If `null`, uses [ValidationError.InvalidFormat]
 * 
 * Example:
 * ```
 * // Basic usage with default error
 * val validator = RegexValidator(pattern = Regex("^[a-z]+$"))
 * validator.validate("hello")  // Returns Valid
 * validator.validate("Hello")  // Returns Invalid(InvalidFormat)
 * validator.validate("123")   // Returns Invalid(InvalidFormat)
 * 
 * // With custom error
 * val customValidator = RegexValidator(
 *     pattern = Regex("^[0-9]+$"),
 *     error = ValidationError.InvalidFormat
 * )
 * customValidator.validate("123")  // Returns Valid
 * customValidator.validate("abc")  // Returns Invalid(InvalidFormat)
 * ```
 * 
 * @see ValidationError.InvalidFormat
 * 
 * @since 1.0.0
 */
class RegexValidator(
    private val pattern: Regex,
    private val error: ValidationError? = null
) : Validator<String> {
    
    /**
     * Validates that the string matches the regex pattern.
     * 
     * @param value The string to validate
     * @return [ValidationResult.Valid] if the string matches the pattern,
     *         [ValidationResult.Invalid] with the appropriate error otherwise
     */
    override fun validate(value: String): ValidationResult {
        if (!pattern.matches(value)) {
            return ValidationResult.Invalid(error ?: ValidationError.InvalidFormat)
        }
        return ValidationResult.Valid
    }
}
