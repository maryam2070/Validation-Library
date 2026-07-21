package io.validation.core

/**
 * Interface for resolving [ValidationError] into human-readable strings.
 * 
 * Allows for pluggable internationalization and custom error messaging
 * without modifying the core validation logic.
 * 
 * @since 1.1.0
 */
interface MessageResolver {
    /**
     * Resolves a [ValidationError] for a specific field into a localized string.
     * 
     * @param error The error to resolve
     * @param fieldName The human-readable name of the field (e.g., "Email", "Password")
     * @return A formatted error message
     */
    fun resolve(error: ValidationError, fieldName: String): String
}

/**
 * Default English implementation of [MessageResolver].
 */
object EnglishMessageResolver : MessageResolver {
    override fun resolve(error: ValidationError, fieldName: String): String = when (error) {
        is ValidationError.Required -> "$fieldName is required"
        is ValidationError.TooShort -> "$fieldName is too short (min ${error.minLength} characters)"
        is ValidationError.TooLong -> {
            if (error.exactLength) "$fieldName must be exactly ${error.maxLength} characters"
            else "$fieldName is too long (max ${error.maxLength} characters)"
        }
        is ValidationError.InvalidFormat -> "$fieldName format is invalid"
        is ValidationError.MissingCharacter -> when (error.characterType) {
            CharacterType.DIGIT -> "$fieldName must contain at least one digit"
            CharacterType.UPPERCASE -> "$fieldName must contain at least one uppercase letter"
            CharacterType.LOWERCASE -> "$fieldName must contain at least one lowercase letter"
            CharacterType.SPECIAL_CHARACTER -> "$fieldName must contain at least one special character"
        }
        is ValidationError.TooSmall -> "$fieldName must be at least ${error.min}"
        is ValidationError.TooLarge -> "$fieldName must be at most ${error.max}"
        is ValidationError.Custom -> error.message
    }
}

/**
 * Extension function to easily get a localized message from a [ValidationResult].
 * 
 * @param fieldName The name of the field to include in the message
 * @param resolver The resolver to use (defaults to [EnglishMessageResolver])
 * @return The resolved error message, or null if the result is Valid
 */
fun ValidationResult<ValidationError>.getMessage(
    fieldName: String,
    resolver: MessageResolver = EnglishMessageResolver
): String? {
    val error = validationError() ?: return null
    return resolver.resolve(error, fieldName)
}
