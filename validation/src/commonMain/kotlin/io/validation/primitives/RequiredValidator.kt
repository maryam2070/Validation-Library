package io.validation.primitives

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validates that a string is not blank.
 * 
 * @since 1.0.0
 */
object RequiredValidator : Validator<String, ValidationError> by Validator({ value ->
    if (value.isBlank()) ValidationResult.Invalid(ValidationError.Required) else ValidationResult.Valid
})
