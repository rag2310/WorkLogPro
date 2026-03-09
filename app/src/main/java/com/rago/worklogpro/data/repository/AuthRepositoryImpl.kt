package com.rago.worklogpro.data.repository

import com.rago.worklogpro.data.local.SessionManager
import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        // Mocking a network call
        delay(1000)
        return if (email == "test@company.com" && password == "password") {
            val user = User(
                id = UUID.randomUUID().toString(),
                fullName = "Rodolfo Gutierrez",
                email = email,
                token = "mock_token"
            )
            sessionManager.saveSession(user)
            Result.success(user)
        } else if (email.endsWith("@company.com")) {
             // Mocking success for any company email for easier testing
             val user = User(
                id = UUID.randomUUID().toString(),
                fullName = "New User",
                email = email,
                token = "mock_token"
            )
            sessionManager.saveSession(user)
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    override suspend fun register(fullName: String, email: String, password: String): Result<User> {
        delay(1000)
        return if (email.contains("@")) {
            val user = User(
                id = UUID.randomUUID().toString(),
                fullName = fullName,
                email = email,
                token = "mock_token"
            )
            sessionManager.saveSession(user)
            Result.success(user)
        } else {
            Result.failure(Exception("Registration failed: Invalid data"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        sessionManager.clearSession()
        return Result.success(Unit)
    }

    override fun getSession(): Flow<User?> {
        return sessionManager.user
    }
}
