package com.rago.worklogpro.data.repository

import com.rago.worklogpro.data.local.SessionManager
import com.rago.worklogpro.data.local.dao.UserDao
import com.rago.worklogpro.data.local.entity.UserEntity
import com.rago.worklogpro.data.mapper.toDomain
import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager,
    private val userDao: UserDao
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val userEntity = userDao.getUserByEmail(email)
            if (userEntity != null && userEntity.passwordHash == password) {
                val user = userEntity.toDomain()
                sessionManager.saveSession(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(fullName: String, email: String, password: String): Result<User> {
        return try {
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return Result.failure(Exception("User already exists with this email"))
            }

            val userEntity = UserEntity(
                id = UUID.randomUUID().toString(),
                fullName = fullName,
                email = email,
                passwordHash = password
            )
            userDao.insertUser(userEntity)
            val user = userEntity.toDomain()
            sessionManager.saveSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getSession(): Flow<User?> {
        return sessionManager.user
    }
}
