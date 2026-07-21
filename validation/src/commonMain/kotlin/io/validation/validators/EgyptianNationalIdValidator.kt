package io.validation.validators

import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator
import io.validation.core.and
import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator

/**
 * Validator for Egyptian National ID.
 * 
 * @since 1.0.0
 */
class EgyptianNationalIdValidator : Validator<String, ValidationError> {
    
    private companion object {
        const val REQUIRED_LENGTH = 14
        const val DATE_PORTION_LENGTH = 6
        const val DATE_START_INDEX = 0
        const val DATE_END_INDEX = DATE_PORTION_LENGTH
        const val GOVERNORATE_START_INDEX = 6
        const val GOVERNORATE_END_INDEX = 9
        const val GOVERNORATE_MIN = 1
        const val GOVERNORATE_MAX = 999
    }
    
    private val digitsOnlyRegex = Regex("^\\d{$REQUIRED_LENGTH}$")
    
    private val basicValidators = RequiredValidator and LengthValidator(min = REQUIRED_LENGTH, max = REQUIRED_LENGTH) and RegexValidator(pattern = digitsOnlyRegex)
    
    private val datePattern = Regex("^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])$")
    
    override fun validate(value: String): ValidationResult<ValidationError> {
        val trimmed = value.trim()
        
        val basicResult = basicValidators.validate(trimmed)
        if (!basicResult.isValid()) {
            return basicResult
        }
        
        val datePortion = trimmed.substring(DATE_START_INDEX, DATE_END_INDEX)
        if (!datePattern.matches(datePortion)) {
            return ValidationResult.Invalid(ValidationError.InvalidFormat)
        }
        
        val governorateCode = trimmed.substring(GOVERNORATE_START_INDEX, GOVERNORATE_END_INDEX).toIntOrNull()
        if (governorateCode == null || governorateCode < GOVERNORATE_MIN || governorateCode > GOVERNORATE_MAX) {
            return ValidationResult.Invalid(ValidationError.InvalidFormat)
        }
        
        return ValidationResult.Valid
    }
}
