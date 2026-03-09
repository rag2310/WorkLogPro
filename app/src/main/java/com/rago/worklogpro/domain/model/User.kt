package com.rago.worklogpro.domain.model

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val token: String? = null
)
