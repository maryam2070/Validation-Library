package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * A flexible validator that uses a predicate function to determine validity.
 * 
 * This is the "Swiss Army Knife" of the library. It allows developers to 
 * implement custom, ad-hoc validation logic without creating a new class.
 * 
 * @param T The type of value to validate.
 * @param errorMessage The message to return if the predicate fails.
 * @param predicate A function that returns `true` if the value is valid.
 * 
 * @example
 * ```kotlin
 * val isEven = PredicateValidator<Int>("Must be even") { it % 2 == 0 }
 * ```
 * 
 * @since 1.1.0
 */
class PredicateValidator<T>(
    private val errorMessage: String,
    private val predicate: (T) -> Boolean
) : Validator<T> {

    override fun validate(value: T): ValidationResult {
        return if (predicate(value)) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(ValidationError.Custom(errorMessage))
        }
    }
}
