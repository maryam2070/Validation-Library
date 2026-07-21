package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator that checks if a numeric value falls within a specific range.
 * 
 * @param min The minimum allowed value (inclusive). Defaults to [Double.NEGATIVE_INFINITY].
 * @param max The maximum allowed value (inclusive). Defaults to [Double.POSITIVE_INFINITY].
 * 
 * @since 1.1.0
 */
class IntRangeValidator(
    min: Double = Double.NEGATIVE_INFINITY,
    max: Double = Double.POSITIVE_INFINITY
) : Validator<Number, ValidationError> by Validator({ value ->
    val doubleValue = value.toDouble()
    when {
        doubleValue < min -> ValidationResult.Invalid(ValidationError.TooSmall(min.toLong()))
        doubleValue > max -> ValidationResult.Invalid(ValidationError.TooLarge(max.toLong()))
        else -> ValidationResult.Valid
    }
})
