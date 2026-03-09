package com.rago.worklogpro.domain.usecase

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class LoginUseCaseTest {

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        loginUseCase = LoginUseCase(authRepository)
    }

    @Test
    fun `login with valid credentials returns success`() = runBlocking {
        val email = "test@company.com"
        val password = "password"
        val user = User("1", "Test User", email)
        `when`(authRepository.login(email, password)).thenReturn(Result.success(user))

        val result = loginUseCase(email, password)

        assertTrue(result.isSuccess)
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun `login with invalid credentials returns failure`() = runBlocking {
        val email = "wrong@email.com"
        val password = "wrong_password"
        `when`(authRepository.login(email, password)).thenReturn(Result.failure(Exception("Invalid")))

        val result = loginUseCase(email, password)

        assertTrue(result.isFailure)
    }
}
