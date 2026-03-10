package com.rago.worklogpro.domain.usecase

import javax.inject.Inject

class ValidateEmailUseCase @Inject constructor() {
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()

    operator fun invoke(email: String): ValidationResult {
        if (email.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = "El correo no puede estar vacío"
            )
        }
        if (!emailRegex.matches(email)) {
            return ValidationResult(
                successful = false,
                errorMessage = "Ese no es un correo válido"
            )
        }
        return ValidationResult(successful = true)
    }
}
