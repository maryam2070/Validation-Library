package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validates that a string's length is within specified bounds.
 * 
 * Supports three validation modes:
 * - Minimum length only: `LengthValidator(min = 5)`
 * - Maximum length only: `LengthValidator(max = 10)`
 * - Both min and max: `LengthValidator(min = 5, max = 10)`
 * - Exact length: `LengthValidator(min = 5, max = 5)`
 * 
 * **Validation Rules:**
 * - If `min` is specified and length < min → [ValidationError.TooShort]
 * - If `max` is specified and length > max → [ValidationError.TooLong]
 * - If both `min` and `max` are specified and min > max → throws [IllegalArgumentException]
 * 
 * @param min The minimum allowed length (inclusive), or `null` for no minimum
 * @param max The maximum allowed length (inclusive), or `null` for no maximum
 * 
 * @throws IllegalArgumentException if min < 0, max < 0, or min > max
 * 
 * Example:
 * ```
 * // Minimum length only
 * val validator = LengthValidator(min = 5)
 * validator.validate("hello")      // Returns Valid
 * validator.validate("hi")         // Returns Invalid(TooShort(5))
 * 
 * // Maximum length only
 * val validator = LengthValidator(max = 10)
 * validator.validate("short")      // Returns Valid
 * validator.validate("this is too long") // Returns Invalid(TooLong(10))
 * 
 * // Both min and max
 * val validator = LengthValidator(min = 5, max = 10)
 * validator.validate("hello")      // Returns Valid
 * validator.validate("hi")         // Returns Invalid(TooShort(5))
 * validator.validate("this is too long") // Returns Invalid(TooLong(10))
 * 
 * // Exact length (min == max)
 * val validator = LengthValidator(min = 5, max = 5)
 * validator.validate("hello")     // Returns Valid
 * validator.validate("hi")         // Returns Invalid(TooShort(5))
 * validator.validate("world")      // Returns Valid (exactly 5 characters)
 * ```
 * 
 * @since 1.0.0
 */
class LengthValidator(
    private val min: Int? = null,
    private val max: Int? = null
) : Validator<String> {
    
    init {
        require(min == null || min >= 0) { "min must be non-negative, got $min" }
        require(max == null || max >= 0) { "max must be non-negative, got $max" }
        require(min == null || max == null || min <= max) { 
            "min ($min) must be less than or equal to max ($max)" 
        }
    }
    
    /**
     * Validates that the string length is within the specified bounds.
     * 
     * @param value The string to validate
     * @return [ValidationResult.Valid] if length is within bounds,
     *         [ValidationResult.Invalid] with [ValidationError.TooShort] or [ValidationError.TooLong] otherwise
     */
    override fun validate(value: String): ValidationResult {
        val length = value.length
        
        if (min != null && length < min) {
            return ValidationResult.Invalid(ValidationError.TooShort(min))
        }
        
        if (max != null && length > max) {
            val exactLength = (min == max)
            return ValidationResult.Invalid(ValidationError.TooLong(max, exactLength = exactLength))
        }
        
        return ValidationResult.Valid
    }
}
