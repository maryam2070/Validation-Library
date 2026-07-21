package io.validation.dsl

import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Result of validating an entire Form / DTO.
 * 
 * @param K The field key type (e.g. Enum, String)
 * @param E The validation error type
 * @since 2.0.0
 */
sealed class FormValidationResult<K, E> {
    /**
     * Represents a successful form validation result (no errors).
     */
    class Valid<K, E> : FormValidationResult<K, E>()

    /**
     * Represents a failed form validation result.
     * 
     * @param errors Map of field keys to their respective validation error
     */
    data class Invalid<K, E>(val errors: Map<K, E>) : FormValidationResult<K, E>()

    /**
     * Checks if all fields in the form passed validation.
     */
    fun isValid(): Boolean = this is Valid

    /**
     * Returns the map of field errors if invalid, or `null` if valid.
     */
    fun errorsOrNull(): Map<K, E>? = (this as? Invalid)?.errors
}

/**
 * Form validator that executes validation rules across DTO fields.
 */
class FormValidator<DTO, K, E> internal constructor(
    private val fieldValidations: List<FieldValidation<DTO, K, E>>
) {
    /**
     * Validates the given DTO instance against configured field rules.
     */
    fun validate(dto: DTO): FormValidationResult<K, E> {
        val errors = mutableMapOf<K, E>()
        for (fieldVal in fieldValidations) {
            val fieldValue = fieldVal.extractor(dto)
            val result = fieldVal.validator.validate(fieldValue)
            if (result is ValidationResult.Invalid) {
                errors[fieldVal.key] = result.error
            }
        }
        return if (errors.isEmpty()) FormValidationResult.Valid() else FormValidationResult.Invalid(errors)
    }
}

internal class FieldValidation<DTO, K, E>(
    val key: K,
    val extractor: (DTO) -> Any?,
    val validator: Validator<Any?, E>
)

/**
 * DSL Builder for configuring a [FormValidator].
 */
class FormValidatorBuilder<DTO, K, E> {
    private val fieldValidations = mutableListOf<FieldValidation<DTO, K, E>>()

    /**
     * Adds a field validation rule using an existing [Validator].
     */
    fun <V> field(
        key: K,
        extractor: (DTO) -> V,
        validator: Validator<V, E>
    ) {
        @Suppress("UNCHECKED_CAST")
        fieldValidations.add(
            FieldValidation(
                key = key,
                extractor = extractor as (DTO) -> Any?,
                validator = validator as Validator<Any?, E>
            )
        )
    }

    /**
     * Adds a field validation rule using a fluent DSL block.
     */
    fun <V> field(
        key: K,
        extractor: (DTO) -> V,
        block: FieldValidatorBuilder<V, E>.() -> Unit
    ) {
        val builder = FieldValidatorBuilder<V, E>().apply(block)
        field(key, extractor, builder.build())
    }

    internal fun build(): FormValidator<DTO, K, E> = FormValidator(fieldValidations)
}

/**
 * Top-level DSL entry point for constructing a [FormValidator].
 */
fun <DTO, K, E> formValidator(
    block: FormValidatorBuilder<DTO, K, E>.() -> Unit
): FormValidator<DTO, K, E> {
    return FormValidatorBuilder<DTO, K, E>().apply(block).build()
}
