package com.rago.worklogpro.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rago.worklogpro.R
import com.rago.worklogpro.domain.usecase.GetSessionUseCase
import com.rago.worklogpro.domain.usecase.LoginUseCase
import com.rago.worklogpro.domain.usecase.RegisterUseCase
import com.rago.worklogpro.domain.usecase.ValidateEmailUseCase
import com.rago.worklogpro.domain.usecase.ValidatePasswordUseCase
import com.rago.worklogpro.ui.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val getSessionUseCase: GetSessionUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase,
    private val validatePasswordUseCase: ValidatePasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AuthUiEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.OnEmailChange -> {
                val cleanEmail = event.email.replace("\n", "").trim()
                _uiState.update { it.copy(email = cleanEmail, error = null) }
            }
            is AuthUiEvent.OnFullNameChange -> {
                val cleanName = event.fullName.replace("\n", "")
                _uiState.update { it.copy(fullName = cleanName, error = null) }
            }
            is AuthUiEvent.OnPasswordChange -> {
                val cleanPassword = event.password.replace("\n", "")
                _uiState.update { it.copy(password = cleanPassword, error = null) }
            }
            AuthUiEvent.OnLoginClick -> login()
            AuthUiEvent.OnRegisterClick -> register()
            AuthUiEvent.OnToggleAuthMode -> {
                _uiState.update { 
                    it.copy(
                        isRegistration = !it.isRegistration,
                        email = "",
                        password = "",
                        fullName = "",
                        isPasswordVisible = false,
                        error = null
                    ) 
                }
            }
            AuthUiEvent.OnTogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            AuthUiEvent.OnDismissError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun login() {
        val state = _uiState.value
        
        val emailResult = validateEmailUseCase(state.email)
        val passwordResult = validatePasswordUseCase(state.password)

        if (!emailResult.successful) {
            _uiState.update { it.copy(error = emailResult.errorMessage) }
            return
        }
        
        if (!passwordResult.successful) {
            _uiState.update { it.copy(error = passwordResult.errorMessage) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            loginUseCase(state.email, state.password).fold(
                onSuccess = { user ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            user = user,
                            email = "",
                            password = "",
                            fullName = "",
                            isRegistration = false,
                            error = null
                        ) 
                    }
                    _effect.emit(AuthUiEffect.NavigateToHome)
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = UiText.StringResource(R.string.error_invalid_credentials) 
                        ) 
                    }
                }
            )
        }
    }

    private fun register() {
        val state = _uiState.value

        if (state.fullName.isBlank()) {
            _uiState.update { it.copy(error = UiText.StringResource(R.string.error_empty_name)) }
            return
        }

        val emailResult = validateEmailUseCase(state.email)
        val passwordResult = validatePasswordUseCase(state.password)

        if (!emailResult.successful) {
            _uiState.update { it.copy(error = emailResult.errorMessage) }
            return
        }
        
        if (!passwordResult.successful) {
            _uiState.update { it.copy(error = passwordResult.errorMessage) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            registerUseCase(state.fullName, state.email, state.password).fold(
                onSuccess = { user ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            user = user,
                            email = "",
                            password = "",
                            fullName = "",
                            isRegistration = false,
                            error = null
                        ) 
                    }
                    _effect.emit(AuthUiEffect.NavigateToHome)
                },
                onFailure = { error ->
                    val errorResId = if (error.message?.contains("exists", ignoreCase = true) == true) {
                        R.string.error_user_exists
                    } else {
                        R.string.error_fill_all_fields
                    }
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = UiText.StringResource(errorResId)
                        ) 
                    }
                }
            )
        }
    }
}
