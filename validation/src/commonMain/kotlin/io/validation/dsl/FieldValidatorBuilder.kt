package io.validation.dsl

import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Builder for configuring field-level validation rules and preprocessing.
 */
class FieldValidatorBuilder<V, E> {
    private val validators = mutableListOf<Validator<V, E>>()
    private var preprocessors = mutableListOf<(V) -> V>()

    /**
     * Adds a custom validator to this field.
     */
    fun addValidator(validator: Validator<V, E>) {
        validators.add(validator)
    }

    /**
     * Adds a preprocessing transformation function (e.g. trimming whitespace).
     */
    fun preprocess(transform: (V) -> V) {
        preprocessors.add(transform)
    }

    internal fun build(): Validator<V, E> {
        val valList = validators.toList()
        val preprocessList = preprocessors.toList()

        val chainValidator = Validator<V, E> { value ->
            for (validator in valList) {
                val result = validator.validate(value)
                if (!result.isValid()) return@Validator result
            }
            ValidationResult.Valid
        }

        return Validator { rawValue ->
            var value = rawValue
            for (p in preprocessList) {
                value = p(value)
            }
            chainValidator.validate(value)
        }
    }
}

// Fluent DSL Extensions for String fields

/**
 * Trims whitespace from string input before running validations.
 */
fun <E> FieldValidatorBuilder<String, E>.trim() {
    preprocess { it.trim() }
}

/**
 * Requires the string to be non-blank.
 */
fun <E> FieldValidatorBuilder<String, E>.required(error: E) {
    addValidator { value ->
        if (value.isBlank()) ValidationResult.Invalid(error) else ValidationResult.Valid
    }
}

/**
 * Validates that the string length is at least [min] characters.
 */
fun <E> FieldValidatorBuilder<String, E>.minLength(min: Int, error: E) {
    addValidator { value ->
        if (value.length < min) ValidationResult.Invalid(error) else ValidationResult.Valid
    }
}

/**
 * Validates that the string length does not exceed [max] characters.
 */
fun <E> FieldValidatorBuilder<String, E>.maxLength(max: Int, error: E) {
    addValidator { value ->
        if (value.length > max) ValidationResult.Invalid(error) else ValidationResult.Valid
    }
}

/**
 * Validates that the string matches the specified [regex] pattern.
 */
fun <E> FieldValidatorBuilder<String, E>.pattern(regex: Regex, error: E) {
    addValidator { value ->
        if (!regex.matches(value)) ValidationResult.Invalid(error) else ValidationResult.Valid
    }
}

private val DEFAULT_EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/**
 * Validates that the string is a valid email format.
 */
fun <E> FieldValidatorBuilder<String, E>.email(error: E) {
    pattern(DEFAULT_EMAIL_REGEX, error)
}
