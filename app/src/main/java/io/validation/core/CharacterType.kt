package io.validation.core

/**
 * Enumeration of character types used in validation.
 * 
 * Used to specify which type of character is missing in validation errors.
 * Each enum value includes a predicate function that determines if a character
 * matches that type, following the Open/Closed Principle.
 * 
 * @param predicate A function that returns `true` if the given character matches this character type
 * 
 * @since 1.0.0
 */
enum class CharacterType(
    /**
     * Predicate function that checks if a character matches this character type.
     */
    val predicate: (Char) -> Boolean
) {
    /**
     * Numeric digit (0-9)
     */
    DIGIT({ it.isDigit() }),
    
    /**
     * Uppercase letter (A-Z)
     */
    UPPERCASE({ it.isUpperCase() }),
    
    /**
     * Lowercase letter (a-z)
     */
    LOWERCASE({ it.isLowerCase() }),
    
    /**
     * Special character (any character that is not a letter, digit, or whitespace)
     */
    SPECIAL_CHARACTER({ !it.isLetterOrDigit() && !it.isWhitespace() })
}
