package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.R
import com.rago.worklogpro.ui.util.UiText
import javax.inject.Inject

class ValidatePasswordUseCase @Inject constructor() {
    operator fun invoke(password: String): ValidationResult {
        if (password.length < 8) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.error_password_too_short)
            )
        }
        val containsLettersAndDigits = password.any { it.isDigit() } &&
                password.any { it.isLetter() }
        if (!containsLettersAndDigits) {
            return ValidationResult(
                successful = false,
                errorMessage = UiText.StringResource(R.string.error_password_no_digits_or_letters)
            )
        }
        return ValidationResult(successful = true)
    }
}
