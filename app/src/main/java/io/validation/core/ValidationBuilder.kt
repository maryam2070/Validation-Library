package io.validation.core

/**
 * A builder class for grouping multiple validations together.
 * 
 * Provides a DSL-like syntax for validating multiple fields at once.
 * This builder is kept minimal and consistent by delegating logic to 
 * specialized [Validator] implementations.
 * 
 * @since 1.1.0
 */
class ValidationBuilder internal constructor() {
    private val results = mutableListOf<ValidationResult>()
    private val errorMessages = mutableListOf<String>()

    /**
     * Validates a field using a specific validator and adds it to the builder.
     * 
     * @param value The value to validate
     * @param validator The validator to use
     * @param fieldName The name of the field for the error message
     * @param resolver The message resolver to use (defaults to EnglishMessageResolver)
     */
    fun <T> field(
        value: T,
        validator: Validator<T>,
        fieldName: String,
        resolver: MessageResolver = EnglishMessageResolver
    ) {
        val result = validator.validate(value)
        results.add(result)
        
        result.getMessage(fieldName, resolver)?.let {
            errorMessages.add(it)
        }
    }

    /**
     * Returns the first error message found, or null if all validations passed.
     */
    fun firstError(): String? = errorMessages.firstOrNull()

    /**
     * Returns all error messages found.
     */
    fun allErrors(): List<String> = errorMessages

    /**
     * Checks if all validations in this builder passed.
     */
    fun isValid(): Boolean = results.all { it.isValid() }
}

/**
 * Top-level DSL function to start a validation block.
 * 
 * @param block The validation block containing field calls
 * @return A [ValidationBuilder] containing the results
 */
fun validateAll(block: ValidationBuilder.() -> Unit): ValidationBuilder {
    return ValidationBuilder().apply(block)
}
