package com.rago.worklogpro.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rago.worklogpro.domain.model.User
import com.rago.worklogpro.domain.usecase.GetSessionUseCase
import com.rago.worklogpro.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val user: User? = null,
    val isLoading: Boolean = false
)

sealed interface MainUiEffect {
    object NavigateToAuth : MainUiEffect
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getSessionUseCase: GetSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<MainUiEffect>()
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            getSessionUseCase().collect { user ->
                if (user == null) {
                    _effect.emit(MainUiEffect.NavigateToAuth)
                } else {
                    _uiState.value = MainUiState(user = user)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _effect.emit(MainUiEffect.NavigateToAuth)
        }
    }
}
