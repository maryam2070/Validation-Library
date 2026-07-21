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
 * Validator for usernames with configurable character restrictions.
 * 
 * @since 1.0.0
 */
class UsernameValidator(
    private val minLength: Int = 3,
    private val maxLength: Int = 30,
    private val allowNumbers: Boolean = true,
    private val allowUnderscores: Boolean = true,
    private val allowHyphens: Boolean = true,
    private val allowSpaces: Boolean = false,
    private val mustStartWithLetter: Boolean = true
) : Validator<String, ValidationError> {
    
    init {
        require(minLength > 0) { "minLength must be positive, got $minLength" }
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
        require(minLength <= maxLength) {
            "minLength ($minLength) must be less than or equal to maxLength ($maxLength)"
        }
    }
    
    private val usernamePattern = buildUsernamePattern()
    
    private fun buildUsernamePattern(): Regex {
        val charClassParts = buildList {
            add("a-zA-Z")
            if (allowNumbers) add("0-9")
            if (allowUnderscores) add("_")
            if (allowSpaces) add("\\s")
            if (allowHyphens) add("\\-")
        }
        
        val allowedChars = charClassParts.joinToString("")
        
        val pattern = when {
            mustStartWithLetter && allowedChars == "a-zA-Z" -> {
                "^[a-zA-Z]+$"
            }
            mustStartWithLetter -> {
                "^[a-zA-Z][$allowedChars]*$"
            }
            else -> {
                "^[$allowedChars]+$"
            }
        }
        
        return Regex(pattern)
    }
    
    private val delegate = (RequiredValidator and LengthValidator(min = minLength, max = maxLength) and RegexValidator(pattern = usernamePattern))
        .mapInput<String, String, ValidationError> { it.trim() }
    
    override fun validate(value: String): ValidationResult<ValidationError> {
        return delegate.validate(value)
    }
}
