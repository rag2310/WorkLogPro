package com.rago.worklogpro.data.repository

import com.rago.worklogpro.data.local.SessionManager
import com.rago.worklogpro.data.local.dao.UserDao
import com.rago.worklogpro.data.local.entity.UserEntity
import com.rago.worklogpro.domain.model.User
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

class AuthRepositoryImplTest {

    @Mock
    private lateinit var sessionManager: SessionManager

    @Mock
    private lateinit var userDao: UserDao

    private lateinit var authRepository: AuthRepositoryImpl

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        authRepository = AuthRepositoryImpl(sessionManager, userDao)
    }

    @Test
    fun `login with correct credentials returns success and saves session`() = runBlocking {
        val email = "test@example.com"
        val password = "password123"
        val userEntity = UserEntity("1", "Test User", email, password)
        `when`(userDao.getUserByEmail(email)).thenReturn(userEntity)

        val result = authRepository.login(email, password)

        assertTrue(result.isSuccess)
        assertEquals("Test User", result.getOrNull()?.fullName)
        verify(sessionManager).saveSession(any())
    }

    @Test
    fun `login with wrong password returns failure`() = runBlocking {
        val email = "test@example.com"
        val password = "wrong_password"
        val userEntity = UserEntity("1", "Test User", email, "password123")
        `when`(userDao.getUserByEmail(email)).thenReturn(userEntity)

        val result = authRepository.login(email, password)

        assertTrue(result.isFailure)
        assertEquals("Invalid email or password", result.exceptionOrNull()?.message)
        verify(sessionManager, never()).saveSession(any())
    }

    @Test
    fun `register with new email returns success and saves session`() = runBlocking {
        val fullName = "New User"
        val email = "new@example.com"
        val password = "password123"
        `when`(userDao.getUserByEmail(email)).thenReturn(null)

        val result = authRepository.register(fullName, email, password)

        assertTrue(result.isSuccess)
        verify(userDao).insertUser(any())
        verify(sessionManager).saveSession(any())
    }

    @Test
    fun `register with existing email returns failure`() = runBlocking {
        val email = "existing@example.com"
        `when`(userDao.getUserByEmail(email)).thenReturn(mock(UserEntity::class.java))

        val result = authRepository.register("Name", email, "password")

        assertTrue(result.isFailure)
        assertEquals("User already exists with this email", result.exceptionOrNull()?.message)
    }
}

// Helper to use any() with non-nullable types in Mockito-Kotlin
private fun <T> any(): T = any(java.lang.Class.forName("java.lang.Object")) as T
