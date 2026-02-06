package io.validation.core

/**
 * Base interface for all validators.
 * 
 * This interface follows the Strategy Pattern, allowing different validation strategies
 * to be implemented while maintaining a consistent API.
 * 
 * @param T The type of value to validate
 * 
 * @see ValidationResult
 * @see ValidationError
 * 
 * @since 1.0.0
 */
interface Validator<T> {
    /**
     * Validates the given value.
     * 
     * @param value The value to validate
     * @return [ValidationResult.Valid] if validation passes, [ValidationResult.Invalid] with an error otherwise
     */
    fun validate(value: T): ValidationResult
}
