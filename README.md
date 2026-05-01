# 🛡️ io.validation

**The lightest, cleanest, and most intuitive validation library for Kotlin.**

Stop writing repetitive `if/else` blocks and hardcoded error strings. `io.validation` provides a type-safe, DSL-driven approach to data validation that feels like a native part of the Kotlin language.

---

## 🚀 Why io.validation?

*   **✨ Zero Boilerplate**: Validate entire objects in a single declarative block.
*   **🌍 Battery-Included Messaging**: Automatic, professional English error messages out of the box.
*   **🧩 Internationalization (i18n)**: Plug in a custom `MessageResolver` to support any language in seconds.
*   **🛠️ Modular & Extensible**: Every rule is a reusable `Validator` class.
*   **📦 Lightweight**: No reflection, no heavy dependencies. Just pure, fast Kotlin.

---

## 📦 Installation (Maven Local)

```kotlin
repositories {
    mavenLocal()
}

dependencies {
    implementation("io.validation:validation:1.0.0")
}
```

---

## ⚡ Quick Start

Validate your data with a beautiful, readable DSL:

```kotlin
val result = validateAll {
    field(user.email, EmailValidator(), "Email")
    field(user.password, PasswordValidator(minLength = 8), "Password")
    field(user.age, IntRangeValidator(min = 18.0), "Age")
    
    // Cross-field validation (Equality)
    field(confirmPassword, EqualityValidator(user.password), "Confirmation")
}

if (!result.isValid()) {
    println(result.firstError()) // Output: "Password is too short (min 8 characters)"
}
```

---

## 🛠️ Key Features

### 1. Powerful Wrappers
Combine validators to create complex logic with zero mess:
*   **`CollectionValidator`**: Apply a validator to every item in a List or Set.
*   **`ConditionalValidator`**: Only run validation if a condition (like a toggle) is true.
*   **`CompositeValidator`**: Run multiple rules on a single field.

### 2. Custom Validation
Need something ultra-specific? Use a lambda:
```kotlin
val isEven = PredicateValidator<Int>("Must be even") { it % 2 == 0 }
```

### 3. Smart Error Messaging
No more manual string mapping. The `MessageResolver` handles the dirty work:
```kotlin
// Automatically generates: "Email format is invalid"
result.getMessage("Email")
```

---

## 🤝 Contributing

We love contributions! Whether it's a new validator, a bug fix, or a translation for the `MessageResolver`, feel free to open a PR.

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

---

**Built with ❤️ for the Kotlin Community by [maryam2070](https://github.com/maryam2070)**
