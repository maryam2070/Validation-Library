package io.validation.core

/**
 * Result of a validation operation.
 * 
 * This sealed class represents the outcome of validation:
 * - [Valid]: The value passed all validation checks
 * - [Invalid]: The value failed validation with a specific error
 * 
 * @param E The type of validation error
 * @since 2.0.0
 */
sealed class ValidationResult<out E> {
    /**
     * Represents a successful validation result.
     */
    data object Valid : ValidationResult<Nothing>()
    
    /**
     * Represents a failed validation result.
     * 
     * @param error The validation error that occurred
     */
    data class Invalid<out E>(val error: E) : ValidationResult<E>()
    
    /**
     * Checks if the validation result is valid.
     * 
     * @return `true` if the result is [Valid], `false` otherwise
     */
    fun isValid(): Boolean = this is Valid

    /**
     * Gets the validation error if the result is invalid.
     * 
     * @return The error [E] if the result is [Invalid], `null` if [Valid]
     */
    fun validationError(): E? = (this as? Invalid)?.error

    /**
     * Transforms the error if this result is [Invalid].
     */
    inline fun <R> mapError(transform: (E) -> R): ValidationResult<R> {
        return when (this) {
            is Valid -> Valid
            is Invalid -> Invalid(transform(error))
        }
    }
}

