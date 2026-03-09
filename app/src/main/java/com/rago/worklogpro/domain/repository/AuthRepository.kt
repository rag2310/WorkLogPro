package com.rago.worklogpro.domain.repository

import com.rago.worklogpro.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(fullName: String, email: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    fun getSession(): Flow<User?>
}
