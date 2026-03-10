package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.R
import com.rago.worklogpro.ui.util.UiText
import javax.inject.Inject

class ValidateEmailUseCase @Inject constructor() {
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()

    operator fun invoke(email: String): ValidationResult {
        if (email.isBlank()) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.error_empty_email)
            )
        }
        if (!emailRegex.matches(email)) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.error_invalid_email)
            )
        }
        return ValidationResult(successful = true)
    }
}
