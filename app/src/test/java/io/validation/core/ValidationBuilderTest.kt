package io.validation.core

import io.validation.primitives.EqualityValidator
import io.validation.primitives.RequiredValidator
import io.validation.validators.EmailValidator
import junit.framework.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationBuilderTest {

    @Test
    fun `should return valid when all fields pass`() {
        val validation = validateAll {
            field("test@example.com", EmailValidator(), "Email")
            field("some value", RequiredValidator, "Field")
        }
        
        assertTrue(validation.isValid())
        assertNull(validation.firstError())
    }

    @Test
    fun `should return first error when multiple fields fail`() {
        val validation = validateAll {
            field("invalid-email", EmailValidator(), "Email")
            field("", RequiredValidator, "Field")
        }
        
        assertFalse(validation.isValid())
        assertEquals("Email format is invalid", validation.firstError())
    }

    @Test
    fun `should handle equality match via EqualityValidator`() {
        val validation = validateAll {
            field("secret", EqualityValidator("secret"), "Password")
        }
        assertTrue(validation.isValid())
    }

    @Test
    fun `should fail when EqualityValidator values do not match`() {
        val validation = validateAll {
            field("secret", EqualityValidator("wrong"), "Password")
        }
        assertFalse(validation.isValid())
        assertEquals("Password format is invalid", validation.firstError())
    }
}
