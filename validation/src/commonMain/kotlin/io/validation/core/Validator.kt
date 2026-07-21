package io.validation.core

/**
 * Base interface for all validators.
 * 
 * @param T The type of value to validate
 * @param E The type of validation error produced
 * 
 * @see ValidationResult
 * @see ValidationError
 * 
 * @since 2.0.0
 */
fun interface Validator<in T, out E> {
    /**
     * Validates the given value.
     * 
     * @param value The value to validate
     * @return [ValidationResult.Valid] if validation passes, [ValidationResult.Invalid] with an error otherwise
     */
    fun validate(value: T): ValidationResult<E>
}

/**
 * Combines this validator with another validator using short-circuit evaluation.
 * 
 * If this validator fails, its error is returned immediately and [other] is not executed.
 */
infix fun <T, E> Validator<T, E>.and(other: Validator<T, E>): Validator<T, E> =
    Validator { value ->
        val firstResult = this.validate(value)
        if (!firstResult.isValid()) firstResult else other.validate(value)
    }

/**
 * Applies a transformation function to the input before validating with this validator.
 */
fun <T, R, E> Validator<R, E>.mapInput(transform: (T) -> R): Validator<T, E> =
    Validator { value -> this.validate(transform(value)) }
