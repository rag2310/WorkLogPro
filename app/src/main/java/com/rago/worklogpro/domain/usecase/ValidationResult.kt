package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.ui.util.UiText

data class ValidationResult(
    val successful: Boolean,
    val errorMessage: UiText? = null
)
