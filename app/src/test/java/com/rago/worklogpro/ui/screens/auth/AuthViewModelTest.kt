package com.rago.worklogpro.ui.screens.auth

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.usecase.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Mock
    private lateinit var validateEmailUseCase: ValidateEmailUseCase

    @Mock
    private lateinit var validatePasswordUseCase: ValidatePasswordUseCase

    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(getSessionUseCase()).thenReturn(flowOf(null))
        viewModel = AuthViewModel(
            loginUseCase, 
            registerUseCase, 
            getSessionUseCase,
            validateEmailUseCase,
            validatePasswordUseCase
        )
    }

    @Test
    fun `toggle auth mode clears fields`() {
        viewModel.onEvent(AuthUiEvent.OnEmailChange("test@test.com"))
        viewModel.onEvent(AuthUiEvent.OnToggleAuthMode)

        assertEquals("", viewModel.uiState.value.email)
        assertTrue(viewModel.uiState.value.isRegistration)
    }

    @Test
    fun `login with invalid email returns error`() = runTest {
        val email = "invalid"
        `when`(validateEmailUseCase(email)).thenReturn(ValidationResult(false, "Invalid email"))
        `when`(validatePasswordUseCase(anyString())).thenReturn(ValidationResult(true))

        viewModel.onEvent(AuthUiEvent.OnEmailChange(email))
        viewModel.onEvent(AuthUiEvent.OnLoginClick)

        assertEquals("Invalid email", viewModel.uiState.value.error)
    }

    private fun anyString(): String = org.mockito.ArgumentMatchers.anyString()
}

private fun assertTrue(actual: Boolean) {
    org.junit.Assert.assertTrue(actual)
}
