package io.validation.core

/**
 * Sealed class representing all possible validation errors.
 * 
 * Provides type-safe error handling with typed properties.
 * Error messages are handled by consumers using the error classes and their properties for internationalization.
 * 
 * Each error contains type-specific properties (e.g., `minLength`, `maxLength`) for detailed error information.
 * 
 * @since 1.0.0
 */
sealed class ValidationError {
    /**
     * Error indicating that a required value is missing or blank.
     */
    data object Required : ValidationError()
    
    /**
     * Error indicating that a string is too short.
     * 
     * @param minLength The minimum required length
     */
    data class TooShort(
        val minLength: Int
    ) : ValidationError()
    
    /**
     * Error indicating that a string is too long.
     * 
     * @param maxLength The maximum allowed length
     * @param exactLength Whether the length must be exact (min == max)
     */
    data class TooLong(
        val maxLength: Int,
        val exactLength: Boolean = false
    ) : ValidationError()
    
    /**
     * Error indicating that a value has an invalid format.
     */
    data object InvalidFormat : ValidationError()
    
    /**
     * Error indicating that a character type is missing.
     * 
     * @param characterType The type of character that is missing
     */
    data class MissingCharacter(
        val characterType: CharacterType
    ) : ValidationError()

    /**
     * Error indicating that a number is too small.
     */
    data class TooSmall(val min: Long) : ValidationError()

    /**
     * Error indicating that a number is too large.
     */
    data class TooLarge(val max: Long) : ValidationError()

    /**
     * A generic error for custom validation logic.
     * 
     * @param message The custom error message
     */
    data class Custom(val message: String) : ValidationError()
}
