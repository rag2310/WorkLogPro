package com.rago.worklogpro.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rago.worklogpro.domain.usecase.GetSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashEffect {
    object NavigateToHome : SplashEffect
    object NavigateToAuth : SplashEffect
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getSessionUseCase: GetSessionUseCase
) : ViewModel() {

    private val _effect = MutableSharedFlow<SplashEffect>()
    val effect = _effect.asSharedFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val user = getSessionUseCase().firstOrNull()
            if (user != null) {
                _effect.emit(SplashEffect.NavigateToHome)
            } else {
                _effect.emit(SplashEffect.NavigateToAuth)
            }
        }
    }
}
