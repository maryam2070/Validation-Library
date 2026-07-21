package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator
import io.validation.core.and
import io.validation.core.mapInput
import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator

/**
 * Validator for email addresses.
 * 
 * @param maxLength The maximum allowed length for the email address (default: 255)
 * @since 1.0.0
 */
class EmailValidator(
    private val maxLength: Int = 255
) : Validator<String, ValidationError> {
    
    init {
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
    }
    
    private val emailRegex = Regex(
        "[a-zA-Z0-9+._%-]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )
    
    private val delegate = (RequiredValidator and LengthValidator(max = maxLength) and RegexValidator(pattern = emailRegex))
        .mapInput<String, String, ValidationError> { it.trim() }
    
    override fun validate(value: String): ValidationResult<ValidationError> {
        return delegate.validate(value)
    }
}
