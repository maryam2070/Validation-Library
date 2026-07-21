package io.validation

import io.validation.dsl.FormValidationResult
import io.validation.dsl.email
import io.validation.dsl.formValidator
import io.validation.dsl.minLength
import io.validation.dsl.required
import io.validation.dsl.trim
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

enum class TestField {
    EMAIL,
    PASSWORD
}

enum class TestError {
    EMPTY,
    INVALID_EMAIL,
    TOO_SHORT
}

data class TestSignUpRequest(
    val email: String,
    val password: String
)

class FormValidatorTest {

    private val validator = formValidator<TestSignUpRequest, TestField, TestError> {
        field(TestField.EMAIL, TestSignUpRequest::email) {
            trim()
            required(TestError.EMPTY)
            email(TestError.INVALID_EMAIL)
        }

        field(TestField.PASSWORD, TestSignUpRequest::password) {
            required(TestError.EMPTY)
            minLength(8, TestError.TOO_SHORT)
        }
    }

    @Test
    fun testValidFormPasses() {
        val request = TestSignUpRequest("  user@example.com  ", "password123")
        val result = validator.validate(request)

        assertTrue(result is FormValidationResult.Valid)
        assertTrue(result.isValid())
    }

    @Test
    fun testInvalidFormReturnsMapOfFieldErrors() {
        val request = TestSignUpRequest("invalid-email", "short")
        val result = validator.validate(request)

        assertTrue(result is FormValidationResult.Invalid)
        val errors = result.errors
        assertEquals(2, errors.size)
        assertEquals(TestError.INVALID_EMAIL, errors[TestField.EMAIL])
        assertEquals(TestError.TOO_SHORT, errors[TestField.PASSWORD])
    }
}
