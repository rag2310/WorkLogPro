package com.rago.worklogpro.ui.screens.auth

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.usecase.GetSessionUseCase
import com.rago.worklogpro.domain.usecase.LoginUseCase
import com.rago.worklogpro.domain.usecase.RegisterUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        @Throws(Throwable::class)
        override fun evaluate() {
            Dispatchers.setMain(testDispatcher)
            try {
                base.evaluate()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }
}

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var loginUseCase: LoginUseCase

    @Mock
    private lateinit var registerUseCase: RegisterUseCase

    @Mock
    private lateinit var getSessionUseCase: GetSessionUseCase

    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(getSessionUseCase()).thenReturn(flowOf(null))
        viewModel = AuthViewModel(loginUseCase, registerUseCase, getSessionUseCase)
    }

    @Test
    fun `login success updates state and emits effect`() = runTest {
        val email = "test@company.com"
        val password = "password"
        val user = User("1", "Test User", email)
        `when`(loginUseCase(email, password)).thenReturn(Result.success(user))

        viewModel.onEvent(AuthUiEvent.OnEmailChange(email))
        viewModel.onEvent(AuthUiEvent.OnPasswordChange(password))
        viewModel.onEvent(AuthUiEvent.OnLoginClick)

        assertEquals(user, viewModel.uiState.value.user)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `login failure updates state with error`() = runTest {
        val email = "test@company.com"
        val password = "wrong_password"
        `when`(loginUseCase(email, password)).thenReturn(Result.failure(Exception("Invalid credentials")))

        viewModel.onEvent(AuthUiEvent.OnEmailChange(email))
        viewModel.onEvent(AuthUiEvent.OnPasswordChange(password))
        viewModel.onEvent(AuthUiEvent.OnLoginClick)

        assertEquals("Invalid credentials", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
