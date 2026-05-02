package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator that checks if a numeric value falls within a specific range.
 * 
 * This validator is generic over any [Number] type, allowing it to work with
 * Byte, Short, Int, Long, Float, and Double. It converts values to Double
 * for comparison to ensure precision across all numeric types.
 * 
 * @param min The minimum allowed value (inclusive). Defaults to [Double.NEGATIVE_INFINITY].
 * @param max The maximum allowed value (inclusive). Defaults to [Double.POSITIVE_INFINITY].
 * 
 * @see ValidationError.TooSmall
 * @see ValidationError.TooLarge
 * 
 * @since 1.1.0
 */
class IntRangeValidator(
    private val min: Double = Double.NEGATIVE_INFINITY,
    private val max: Double = Double.POSITIVE_INFINITY
) : Validator<Number> {

    override fun validate(value: Number): ValidationResult {
        val doubleValue = value.toDouble()
        return when {
            doubleValue < min -> ValidationResult.Invalid(ValidationError.TooSmall(min.toLong()))
            doubleValue > max -> ValidationResult.Invalid(ValidationError.TooLarge(max.toLong()))
            else -> ValidationResult.Valid
        }
    }
}
