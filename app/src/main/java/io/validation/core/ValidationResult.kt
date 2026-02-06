package io.validation.core

import io.validation.core.ValidationError

/**
 * Result of a validation operation.
 * 
 * This sealed class represents the outcome of validation:
 * - [Valid]: The value passed all validation checks
 * - [Invalid]: The value failed validation with a specific error
 * 
 * @since 1.0.0
 */
sealed class ValidationResult {
    /**
     * Represents a successful validation result.
     */
    data object Valid : ValidationResult()
    
    /**
     * Represents a failed validation result.
     * 
     * @param error The validation error that occurred
     */
    data class Invalid(val error: ValidationError) : ValidationResult()
    
    /**
     * Checks if the validation result is valid.
     * 
     * @return `true` if the result is [Valid], `false` otherwise
     */
    fun isValid(): Boolean = this is Valid

    /**
     * Gets the validation error if the result is invalid.
     * 
     * @return The [ValidationError] if the result is [Invalid], `null` if [Valid]
     */
    fun validationError(): ValidationError? = (this as? Invalid)?.error
}
