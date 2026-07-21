# 🛡️ io.validation

[![Maven Central](https://img.shields.io/maven-central/v/io.github.maryam2070/validation)](https://central.sonatype.com/artifact/io.github.maryam2070/validation)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Kotlin](https://img.shields.io/badge/kotlin-2.2.21-blue.svg)](https://kotlinlang.org)
[![KMP](https://img.shields.io/badge/Platform-KMP-orange.svg)](https://kotlinlang.org/docs/multiplatform.html)

**The lightest, cleanest, and most intuitive validation library for Kotlin Multiplatform (Android, iOS, JVM).**

---

## 🚀 What's New in v2.0.0

*   **✨ Form Validation DSL (`formValidator`)**: Validate entire DTOs and return typed field-to-error maps (`FormValidationResult`).
*   **🔗 Infix Composition (`and`)**: Chain validators cleanly with `RequiredValidator and EmailValidator`.
*   **🔄 Input Transformation (`mapInput`)**: Transform field values inline before validating (`RequiredValidator.mapInput { it.trim() }`).
*   **🎯 Functional SAM Interoperability**: Instantiate custom validators cleanly with `Validator { value -> ... }`.
*   **⚡ Zero-Allocation & Regex Caching**: Optimized static regex compilation for high-performance applications.

---

## 📦 Installation

Add the dependency to your `commonMain` source set in your KMP project:

```kotlin
kotlin {
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("io.github.maryam2070:validation:2.0.0")
            }
        }
    }
}
```

---

## ⚡ Quick Start

### Form Validation DSL

```kotlin
data class SignUpRequest(val email: String, val name: String)

enum class Field { EMAIL, NAME }

val signUpValidator = formValidator<SignUpRequest, Field, String> {
    field(Field.EMAIL, SignUpRequest::email) {
        trim()
        required("Email is required")
        email("Invalid email format")
    }

    field(Field.NAME, SignUpRequest::name) {
        trim()
        required("Name is required")
        minLength(2, "Name must be at least 2 characters")
    }
}

val result = signUpValidator.validate(request)
when (result) {
    is FormValidationResult.Valid -> proceed()
    is FormValidationResult.Invalid -> showErrors(result.errors) // Map<Field, String>
}
```

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.
