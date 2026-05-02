package io.validation.wrappers

import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Composite validator that chains multiple validators together.
 * 
 * This validator implements the Composite Pattern, treating a group of validators
 * as a single validator. It executes validators in order and stops at the first failure
 * (short-circuit evaluation).
 * 
 * **Execution Order:**
 * 1. Validators are executed in the order they appear in the list
 * 2. If any validator returns [ValidationResult.Invalid], execution stops immediately
 * 3. Only if all validators pass does it return [ValidationResult.Valid]
 * 
 * **Important Notes:**
 * - An empty list of validators will always return [ValidationResult.Valid]
 * - The order of validators matters (e.g., check [io.validation.primitives.RequiredValidator] before [io.validation.primitives.LengthValidator])
 * - This validator is commonly used to combine multiple validation rules
 * 
 * @param T The type of value to validate
 * @param validators The list of validators to chain together
 * 
 * Example:
 * ```
 * val validator = CompositeValidator(
 *     listOf(
 *         RequiredValidator,
 *         LengthValidator(min = 5, max = 100),
 *         RegexValidator(pattern = Regex("^[a-z]+$"))
 *     )
 * )
 * 
 * validator.validate("hello")     // Returns Valid (passes all checks)
 * validator.validate("")          // Returns Invalid(Required) - stops at first failure
 * validator.validate("HELLO")     // Returns Invalid(InvalidFormat) - fails regex check
 * ```
 * 
 * @see Validator
 * @see ValidationResult
 * 
 * @since 1.0.0
 */
class CompositeValidator<T>(
    private val validators: List<Validator<T>>
) : Validator<T> {
    
    /**
     * Validates the value by running it through all validators in sequence.
     * 
     * @param value The value to validate
     * @return [ValidationResult.Valid] if all validators pass,
     *         [ValidationResult.Invalid] with the first error encountered otherwise
     */
    override fun validate(value: T): ValidationResult {
        for (validator in validators) {
            val result = validator.validate(value)
            if (!result.isValid()) {
                return result
            }
        }
        return ValidationResult.Valid
    }
}
