package com.rago.worklogpro.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rago.worklogpro.ui.theme.WorkLogProTheme

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onNavigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AuthUiEffect.NavigateToHome -> onNavigateToHome()
                is AuthUiEffect.ShowToast -> {
                    // Handle toast if needed
                }
            }
        }
    }

    AuthContent(
        state = uiState,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun AuthContent(
    state: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (state.isRegistration) "Register" else "Login",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (state.isRegistration) {
                OutlinedTextField(
                    value = state.fullName,
                    onValueChange = { onEvent(AuthUiEvent.OnFullNameChange(it)) },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = { onEvent(AuthUiEvent.OnEmailChange(it)) },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = { onEvent(AuthUiEvent.OnPasswordChange(it)) },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = !state.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (state.isRegistration) onEvent(AuthUiEvent.OnRegisterClick)
                        else onEvent(AuthUiEvent.OnLoginClick)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.isRegistration) "Create Account" else "Sign In")
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { onEvent(AuthUiEvent.OnToggleAuthMode) }) {
                    Text(
                        if (state.isRegistration) "Already have an account? Login"
                        else "Don't have an account? Register"
                    )
                }
            }

            state.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthContentPreview() {
    WorkLogProTheme {
        AuthContent(
            state = AuthUiState(isRegistration = false),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthContentRegisterPreview() {
    WorkLogProTheme {
        AuthContent(
            state = AuthUiState(isRegistration = true),
            onEvent = {}
        )
    }
}
