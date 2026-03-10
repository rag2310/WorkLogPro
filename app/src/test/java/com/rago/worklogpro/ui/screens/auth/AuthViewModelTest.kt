package com.rago.worklogpro.ui.screens.auth

import com.rago.worklogpro.R
import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.usecase.*
import com.rago.worklogpro.ui.util.UiText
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
    fun `toggle password visibility updates state`() {
        assertFalse(viewModel.uiState.value.isPasswordVisible)
        viewModel.onEvent(AuthUiEvent.OnTogglePasswordVisibility)
        assertTrue(viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun `login with invalid email returns error ui text`() = runTest {
        val email = "invalid"
        `when`(validateEmailUseCase(email)).thenReturn(
            ValidationResult(false, UiText.StringResource(R.string.error_invalid_email))
        )
        `when`(validatePasswordUseCase(anyString())).thenReturn(ValidationResult(true))

        viewModel.onEvent(AuthUiEvent.OnEmailChange(email))
        viewModel.onEvent(AuthUiEvent.OnLoginClick)

        val error = viewModel.uiState.value.error as UiText.StringResource
        assertEquals(R.string.error_invalid_email, error.resId)
    }

    @Test
    fun `input fields should not contain newlines`() {
        viewModel.onEvent(AuthUiEvent.OnEmailChange("test\n@test.com\n"))
        assertEquals("test@test.com", viewModel.uiState.value.email)
    }

    private fun anyString(): String = org.mockito.ArgumentMatchers.anyString()
}

private fun assertTrue(actual: Boolean) {
    org.junit.Assert.assertTrue(actual)
}
