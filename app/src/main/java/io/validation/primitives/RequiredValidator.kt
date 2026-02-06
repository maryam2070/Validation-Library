package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validates that a string is not blank.
 * 
 * A string is considered blank if it is empty or contains only whitespace characters.
 * This validator is typically used as the first check in a validation chain.
 * 
 * **Note:** This validator uses [String.isBlank()], which returns `true` for:
 * - Empty strings (`""`)
 * - Strings containing only whitespace (`"   "`, `"\t\n"`, etc.)
 * 
 * @see ValidationError.Required
 * 
 * Example:
 * ```
 * val validator = RequiredValidator
 * 
 * validator.validate("")        // Returns Invalid(Required)
 * validator.validate("   ")    // Returns Invalid(Required)
 * validator.validate("text")   // Returns Valid
 * validator.validate("  text") // Returns Valid (not blank, has content)
 * ```
 * 
 * @since 1.0.0
 */
object RequiredValidator : Validator<String> {
    
    /**
     * Validates that the given string is not blank.
     * 
     * @param value The string to validate
     * @return [ValidationResult.Valid] if the string is not blank,
     *         [ValidationResult.Invalid] with [ValidationError.Required] otherwise
     */
    override fun validate(value: String): ValidationResult {
        if (value.isBlank()) {
            return ValidationResult.Invalid(ValidationError.Required)
        }
        return ValidationResult.Valid
    }
}
