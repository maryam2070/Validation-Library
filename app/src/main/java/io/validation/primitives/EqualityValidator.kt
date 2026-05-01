package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator that ensures a value is equal to another specific value.
 * 
 * Commonly used for "Confirm Password" or "Confirm Email" fields.
 * 
 * @param T The type of value to compare.
 * @param expectedValue The value that the input must match.
 * 
 * @since 1.1.0
 */
class EqualityValidator<T>(
    private val expectedValue: T
) : Validator<T> {

    override fun validate(value: T): ValidationResult {
        return if (value == expectedValue) {
            ValidationResult.Valid
        } else {
            // For equality, we use InvalidFormat as the default core error
            ValidationResult.Invalid(ValidationError.InvalidFormat)
        }
    }
}
