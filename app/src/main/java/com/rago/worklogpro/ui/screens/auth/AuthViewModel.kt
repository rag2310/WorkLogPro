package com.rago.worklogpro.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rago.worklogpro.domain.usecase.GetSessionUseCase
import com.rago.worklogpro.domain.usecase.LoginUseCase
import com.rago.worklogpro.domain.usecase.RegisterUseCase
import com.rago.worklogpro.domain.usecase.ValidateEmailUseCase
import com.rago.worklogpro.domain.usecase.ValidatePasswordUseCase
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
            is AuthUiEvent.OnEmailChange -> _uiState.update { it.copy(email = event.email, error = null) }
            is AuthUiEvent.OnFullNameChange -> _uiState.update { it.copy(fullName = event.fullName, error = null) }
            is AuthUiEvent.OnPasswordChange -> _uiState.update { it.copy(password = event.password, error = null) }
            AuthUiEvent.OnLoginClick -> login()
            AuthUiEvent.OnRegisterClick -> register()
            AuthUiEvent.OnToggleAuthMode -> {
                _uiState.update { 
                    it.copy(
                        isRegistration = !it.isRegistration,
                        email = "",
                        password = "",
                        fullName = "",
                        error = null
                    ) 
                }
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
                    _uiState.update { it.copy(isLoading = false, user = user) }
                    _effect.emit(AuthUiEffect.NavigateToHome)
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
            )
        }
    }

    private fun register() {
        val state = _uiState.value

        if (state.fullName.isBlank()) {
            _uiState.update { it.copy(error = "El nombre no puede estar vacío") }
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
                    _uiState.update { it.copy(isLoading = false, user = user) }
                    _effect.emit(AuthUiEffect.NavigateToHome)
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
            )
        }
    }
}
