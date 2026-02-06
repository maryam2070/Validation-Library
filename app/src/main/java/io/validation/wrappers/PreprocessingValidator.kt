package io.validation.wrappers

import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator that applies a transformation function to the input before validation.
 * 
 * This validator implements the **Decorator Pattern**, allowing you to normalize or
 * preprocess input before it's validated. Common use cases include:
 * - Trimming whitespace: `transform = { it.trim() }`
 * - Converting to uppercase: `transform = { it.uppercase() }`
 * - Removing special characters: `transform = { it.replace("-", "") }`
 * 
 * **Decorator Pattern Characteristics:**
 * 1. **Implements the same interface**: Implements `Validator<T>` (same as the wrapped validator)
 * 2. **Wraps a component**: Takes a `Validator<T>` as a constructor parameter and stores it
 * 3. **Adds behavior dynamically**: Adds transformation logic before delegating to the wrapped validator
 * 4. **Delegates to wrapped component**: Calls `validator.validate(transformed)` after transformation
 * 
 * **Structure:**
 * ```
 * PreprocessingValidator (Decorator)
 *     ├─ Implements: Validator<T>
 *     ├─ Wraps: Validator<T> (the component)
 *     └─ Adds: Transformation logic
 * ```
 * 
 * **Benefits:**
 * - **Composable**: Can wrap any validator
 * - **Flexible**: Transformation is configurable via lambda
 * - **Transparent**: Can be used anywhere a `Validator<T>` is expected
 * - **Non-invasive**: Doesn't modify the wrapped validator
 * 
 * **Execution Flow:**
 * 1. Apply the transformation function to the input
 * 2. Pass the transformed value to the wrapped validator
 * 3. Return the validation result
 * 
 * @param T The type of value to validate
 * @param transform The transformation function to apply before validation
 * @param validator The validator to apply to the transformed value
 * 
 * Example:
 * ```
 * // Trim whitespace before validation
 * val validator = PreprocessingValidator(
 *     transform = { it.trim() },
 *     validator = LengthValidator(min = 5, max = 10)
 * )
 * validator.validate("  hello  ") // Trims to "hello", then validates length
 * 
 * // Convert to uppercase before validation
 * val validator = PreprocessingValidator(
 *     transform = { it.uppercase() },
 *     validator = RegexValidator(pattern = Regex("^[A-Z]+$"))
 * )
 * validator.validate("hello") // Converts to "HELLO", then validates
 * 
 * // Remove special characters before validation
 * val validator = PreprocessingValidator(
 *     transform = { it.replace("-", "").replace(" ", "") },
 *     validator = LengthValidator(min = 10, max = 15)
 * )
 * validator.validate("123-456-7890") // Removes dashes, then validates length
 * ```
 * 
 * @see Validator
 * @see ValidationResult
 * 
 * @since 1.0.0
 */
class PreprocessingValidator<T>(
    private val transform: (T) -> T,
    private val validator: Validator<T>
) : Validator<T> {
    
    /**
     * Validates the value after applying the transformation function.
     * 
     * **Decorator Pattern Implementation:**
     * 1. Applies the transformation (added behavior)
     * 2. Delegates to the wrapped validator (component behavior)
     * 3. Returns the result (maintains interface contract)
     * 
     * @param value The value to validate
     * @return The validation result from the wrapped validator applied to the transformed value
     */
    override fun validate(value: T): ValidationResult {
        val transformed = transform(value)
        return validator.validate(transformed)
    }
}
