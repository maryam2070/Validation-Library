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
 * Validator for URLs (Uniform Resource Locators).
 * 
 * @since 1.0.0
 */
class URLValidator(
    private val maxLength: Int = 2048,
    private val requireHttps: Boolean = false
) : Validator<String, ValidationError> {
    
    init {
        require(maxLength > 0) { "maxLength must be positive, got $maxLength" }
    }
    
    private val urlRegex = buildUrlPattern()
    
    private fun buildUrlPattern(): Regex {
        val protocol = if (requireHttps) "https://" else "https?://"
        val domainSegment = "[a-zA-Z0-9]([a-zA-Z0-9\\-]*[a-zA-Z0-9])*"
        val domain = "($domainSegment\\.)+$domainSegment"
        val port = "(:[0-9]{1,5})?"
        val urlSafeChars = "a-zA-Z0-9\\-._~:/\\[\\]@!$&'()*+,;=%"
        val path = "(/[$urlSafeChars]*)?"
        val query = "(\\?[$urlSafeChars]*)?"
        val fragment = "(#[$urlSafeChars]*)?"
        val pattern = "^$protocol$domain$port$path$query$fragment$"
        return Regex(pattern)
    }
    
    private val delegate = (RequiredValidator and LengthValidator(max = maxLength) and RegexValidator(pattern = urlRegex))
        .mapInput<String, String, ValidationError> { it.trim() }
    
    override fun validate(value: String): ValidationResult<ValidationError> {
        return delegate.validate(value)
    }
}
