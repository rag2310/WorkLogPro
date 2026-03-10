package com.rago.worklogpro.domain.usecase

data class ValidationResult(
    val successful: Boolean,
    val errorMessage: String? = null
)
