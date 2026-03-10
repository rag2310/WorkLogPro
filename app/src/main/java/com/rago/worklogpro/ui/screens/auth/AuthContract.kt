package com.rago.worklogpro.ui.screens.auth

import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.ui.util.UiText

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: UiText? = null,
    val email: String = "",
    val fullName: String = "",
    val password: String = "",
    val isRegistration: Boolean = false,
    val isPasswordVisible: Boolean = false
)

sealed interface AuthUiEvent {
    data class OnEmailChange(val email: String) : AuthUiEvent
    data class OnFullNameChange(val fullName: String) : AuthUiEvent
    data class OnPasswordChange(val password: String) : AuthUiEvent
    object OnLoginClick : AuthUiEvent
    object OnRegisterClick : AuthUiEvent
    object OnToggleAuthMode : AuthUiEvent
    object OnTogglePasswordVisibility : AuthUiEvent
    object OnDismissError : AuthUiEvent
}

sealed interface AuthUiEffect {
    object NavigateToHome : AuthUiEffect
    data class ShowToast(val message: String) : AuthUiEffect
}
