package io.validation.validators

import io.validation.core.CharacterType
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator
import io.validation.core.and
import io.validation.primitives.CharacterTypeValidator
import io.validation.primitives.LengthValidator
import io.validation.primitives.RequiredValidator

/**
 * Validator for passwords with configurable requirements.
 * 
 * @since 1.0.0
 */
class PasswordValidator(
    private val minLength: Int = 8,
    private val maxLength: Int = 128,
    private val requireDigit: Boolean = true,
    private val requireUpperCase: Boolean = true,
    private val requireLowerCase: Boolean = true,
    private val requireSpecialCharacter: Boolean = true
) : Validator<String, ValidationError> {
    
    init {
        require(minLength > 0) { "minLength must be positive, got $minLength" }
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
        require(minLength <= maxLength) {
            "minLength ($minLength) must be less than or equal to maxLength ($maxLength)"
        }
    }
    
    private val delegate = run {
        var base: Validator<String, ValidationError> = RequiredValidator and LengthValidator(min = minLength, max = maxLength)
        if (requireDigit) base = base and CharacterTypeValidator(CharacterType.DIGIT)
        if (requireUpperCase) base = base and CharacterTypeValidator(CharacterType.UPPERCASE)
        if (requireLowerCase) base = base and CharacterTypeValidator(CharacterType.LOWERCASE)
        if (requireSpecialCharacter) base = base and CharacterTypeValidator(CharacterType.SPECIAL_CHARACTER)
        base
    }
    
    override fun validate(value: String): ValidationResult<ValidationError> {
        return delegate.validate(value)
    }
}
