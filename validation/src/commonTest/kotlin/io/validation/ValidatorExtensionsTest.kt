package io.validation

import io.validation.core.ValidationResult
import io.validation.core.Validator
import io.validation.core.and
import io.validation.core.mapInput
import io.validation.primitives.LengthValidator
import io.validation.primitives.RequiredValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

enum class DummyError {
    EMPTY,
    TOO_SHORT
}

class ValidatorExtensionsTest {

    @Test
    fun testInfixAndOperatorComposition() {
        val nonBlank = Validator<String, DummyError> { value ->
            if (value.isBlank()) ValidationResult.Invalid(DummyError.EMPTY) else ValidationResult.Valid
        }

        val min5Chars = Validator<String, DummyError> { value ->
            if (value.length < 5) ValidationResult.Invalid(DummyError.TOO_SHORT) else ValidationResult.Valid
        }

        val composed = nonBlank and min5Chars

        // Valid case
        assertTrue(composed.validate("hello").isValid())

        // Fails at first check (short-circuit)
        val emptyResult = composed.validate("")
        assertFalse(emptyResult.isValid())
        assertEquals(DummyError.EMPTY, emptyResult.validationError())

        // Fails at second check
        val shortResult = composed.validate("hi")
        assertFalse(shortResult.isValid())
        assertEquals(DummyError.TOO_SHORT, shortResult.validationError())
    }

    @Test
    fun testMapInputTransformationExtension() {
        val validator = LengthValidator(min = 5).mapInput<String, String, io.validation.core.ValidationError> { it.trim() }

        assertTrue(validator.validate("  hello  ").isValid())
        assertFalse(validator.validate("  hi  ").isValid())
    }
}
