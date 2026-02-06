package io.validation.primitives

import io.validation.core.CharacterType
import io.validation.core.ValidationError
import io.validation.core.ValidationResult
import io.validation.core.Validator

/**
 * Validates that a string contains at least one character of the specified type.
 * 
 * This validator is a unified implementation for all character type validations,
 * eliminating code duplication while maintaining flexibility.
 * 
 * **Supported Character Types:**
 * - [CharacterType.DIGIT]: Validates presence of at least one digit (0-9)
 * - [CharacterType.UPPERCASE]: Validates presence of at least one uppercase letter (A-Z)
 * - [CharacterType.LOWERCASE]: Validates presence of at least one lowercase letter (a-z)
 * - [CharacterType.SPECIAL_CHARACTER]: Validates presence of at least one special character
 *   (any character that is not a letter, digit, or whitespace)
 * 
 * @param characterType The type of character to validate
 * 
 * @see ValidationError.MissingCharacter
 * 
 * Example:
 * ```
 * // Validate digit
 * val digitValidator = CharacterTypeValidator(CharacterType.DIGIT)
 * digitValidator.validate("password123")  // Returns Valid
 * digitValidator.validate("password")     // Returns Invalid(MissingCharacter(DIGIT))
 * 
 * // Validate uppercase
 * val upperValidator = CharacterTypeValidator(CharacterType.UPPERCASE)
 * upperValidator.validate("Password")     // Returns Valid
 * upperValidator.validate("password")     // Returns Invalid(MissingCharacter(UPPERCASE))
 * 
 * ```
 * 
 * @since 1.0.0
 */
class CharacterTypeValidator(
    private val characterType: CharacterType
) : Validator<String> {
    
    /**
     * Validates that the string contains at least one character of the specified type.
     * 
     * Uses the predicate function from [CharacterType] to check each character,
     * following the Open/Closed Principle - no need to modify this method when
     * adding new character types.
     * 
     * @param value The string to validate
     * @return [ValidationResult.Valid] if the string contains at least one character of the required type,
     *         [ValidationResult.Invalid] with [ValidationError.MissingCharacter] otherwise
     */
    override fun validate(value: String): ValidationResult {
        val hasCharacter = value.any { characterType.predicate(it) }
        
        if (hasCharacter) {
            return ValidationResult.Valid
        }
        
        return ValidationResult.Invalid(
            ValidationError.MissingCharacter(characterType)
        )
    }
}
