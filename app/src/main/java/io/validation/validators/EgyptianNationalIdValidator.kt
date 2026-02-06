package io.validation.validators

import io.validation.primitives.LengthValidator
import io.validation.primitives.RegexValidator
import io.validation.primitives.RequiredValidator
import io.validation.wrappers.CompositeValidator
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validator for Egyptian National ID.
 * 
 * This validator performs comprehensive Egyptian National ID validation including:
 * - Required field check (not blank)
 * - Length validation (must be exactly 14 digits)
 * - Format validation (digits only)
 * - Date validation (YYMMDD format)
 * - Governorate code validation (001-999)
 * - Automatic whitespace trimming
 * 
 * **Egyptian National ID Format:**
 * The Egyptian National ID is 14 digits with the following structure:
 * - **YYMMDD** (positions 0-5): Birth date
 *   - YY: 2-digit year (00-99, typically 00-99 for years 1900-2099)
 *   - MM: 2-digit month (01-12)
 *   - DD: 2-digit day (01-31)
 * - **GGG** (positions 6-8): Governorate code (3 digits, typically 001-999)
 * - **SSSS** (positions 9-12): Sequential number (4 digits)
 * - **C** (position 13): Check digit (1 digit)
 * 
 * **Validation Rules:**
 * 1. The ID is trimmed (leading/trailing whitespace removed)
 * 2. The ID must not be blank
 * 3. The ID must be exactly 14 digits
 * 4. The ID must contain only digits
 * 5. The first 6 digits must be a valid date (YYMMDD)
 * 6. The governorate code (positions 6-8) must be between 001-999
 * 
 * **Note:** This validator checks ID format and structure, not whether the ID is actually issued.
 * 
 * Example:
 * ```
 * // Default validation (14 digits, date and governorate validation)
 * val validator = EgyptianNationalIdValidator()
 * validator.validate("95012312345678")  // Returns Valid (if date is valid)
 * validator.validate("12345678901234")  // Returns Invalid(InvalidFormat) if date invalid
 * validator.validate("950123")         // Returns Invalid(TooShort(14))
 * validator.validate("")                // Returns Invalid(Required)
 * 
 * // Error handling
 * val result = validator.validate("950123")
 * when (result) {
 *     is ValidationResult.Valid -> println("National ID is valid")
 *     is ValidationResult.Invalid -> {
 *         when (result.error) {
 *             is ValidationError.Required -> println("National ID is required")
 *             is ValidationError.TooShort -> println("National ID is too short")
 *             is ValidationError.TooLong -> println("National ID is too long")
 *             is ValidationError.InvalidFormat -> println("National ID format is invalid")
 *             else -> println("Unknown error")
 *         }
 *     }
 * }
 * ```
 * 
 * @see ValidationError.Required
 * @see ValidationError.TooShort
 * @see ValidationError.TooLong
 * @see ValidationError.InvalidFormat
 * 
 * @since 1.0.0
 */
class EgyptianNationalIdValidator : Validator<String> {
    
    // Egyptian National ID structure constants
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
    
    // Must be exactly 14 digits
    private val digitsOnlyRegex = Regex("^\\d{$REQUIRED_LENGTH}$")
    
    private val basicValidators = CompositeValidator(
        listOf(
            RequiredValidator,
            LengthValidator(min = REQUIRED_LENGTH, max = REQUIRED_LENGTH),
            RegexValidator(pattern = digitsOnlyRegex)
        )
    )
    
    // Date validation: YYMMDD (first 6 digits)
    // Pattern: YY (00-99), MM (01-12), DD (01-31)
    // Regex breakdown:
    // - \\d{2}: Year (00-99, any 2 digits)
    // - (0[1-9]|1[0-2]): Month (01-09 or 10-12)
    // - (0[1-9]|[12]\\d|3[01]): Day (01-09, 10-29, or 30-31)
    private val datePattern = Regex("^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])$")
    
    /**
     * Validates an Egyptian National ID.
     * 
     * The validation process involves:
     * 1. Trimming leading/trailing whitespace.
     * 2. Checking if the ID is not blank.
     * 3. Checking if the ID length is exactly 14 digits.
     * 4. Checking if the ID contains only digits.
     * 5. Validating the date portion (YYMMDD).
     * 6. Validating the governorate code (001-999).
     * 
     * @param value The National ID string to validate
     * @return [ValidationResult.Valid] if the ID is valid,
     *         [ValidationResult.Invalid] with the appropriate error otherwise
     */
    override fun validate(value: String): ValidationResult {
        // Trim once and reuse for all validations
        val trimmed = value.trim()
        
        // Basic validation (required, length, digits only)
        val basicResult = basicValidators.validate(trimmed)
        if (!basicResult.isValid()) {
            return basicResult
        }
        
        // At this point, trimmed is exactly 14 digits (validated by basicValidators)
        
        // Validate date format (first 6 digits: YYMMDD)
        val datePortion = trimmed.substring(DATE_START_INDEX, DATE_END_INDEX)
        // Regex validates: YY (any 2 digits), MM (01-12), DD (01-31)
        if (!datePattern.matches(datePortion)) {
            return ValidationResult.Invalid(ValidationError.InvalidFormat)
        }
        
        // Validate governorate code (positions 6-8: 001-999)
        val governorateCode = trimmed.substring(GOVERNORATE_START_INDEX, GOVERNORATE_END_INDEX).toIntOrNull()
        // Governorate code must be between 001-999 (3 digits, not zero)
        if (governorateCode == null || governorateCode < GOVERNORATE_MIN || governorateCode > GOVERNORATE_MAX) {
            return ValidationResult.Invalid(ValidationError.InvalidFormat)
        }
        
        return ValidationResult.Valid
    }
}
