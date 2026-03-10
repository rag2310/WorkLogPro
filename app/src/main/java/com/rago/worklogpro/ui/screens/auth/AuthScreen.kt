package com.rago.worklogpro.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rago.worklogpro.R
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
private fun AuthContent(
    state: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val fullNameFocusRequester = remember { FocusRequester() }

    // Clear focus when switching between login and register
    LaunchedEffect(state.isRegistration) {
        focusManager.clearFocus()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (state.isRegistration) stringResource(R.string.auth_register) else stringResource(R.string.auth_login),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (state.isRegistration) {
                OutlinedTextField(
                    value = state.fullName,
                    onValueChange = { onEvent(AuthUiEvent.OnFullNameChange(it)) },
                    label = { Text(stringResource(R.string.auth_full_name)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(fullNameFocusRequester),
                    enabled = !state.isLoading,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { emailFocusRequester.requestFocus() }
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = { onEvent(AuthUiEvent.OnEmailChange(it)) },
                label = { Text(stringResource(R.string.auth_email)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(emailFocusRequester),
                enabled = !state.isLoading,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocusRequester.requestFocus() }
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = { onEvent(AuthUiEvent.OnPasswordChange(it)) },
                label = { Text(stringResource(R.string.auth_password)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester),
                enabled = !state.isLoading,
                singleLine = true,
                visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (state.isPasswordVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    IconButton(onClick = { onEvent(AuthUiEvent.OnTogglePasswordVisibility) }) {
                        Icon(imageVector = image, contentDescription = stringResource(R.string.auth_toggle_password_visibility))
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Password
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (state.isRegistration) onEvent(AuthUiEvent.OnRegisterClick)
                        else onEvent(AuthUiEvent.OnLoginClick)
                    }
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (state.isRegistration) onEvent(AuthUiEvent.OnRegisterClick)
                        else onEvent(AuthUiEvent.OnLoginClick)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.isRegistration) stringResource(R.string.auth_create_account) else stringResource(R.string.auth_sign_in))
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { onEvent(AuthUiEvent.OnToggleAuthMode) }) {
                    Text(
                        if (state.isRegistration) stringResource(R.string.auth_already_have_account)
                        else stringResource(R.string.auth_dont_have_account)
                    )
                }
            }

            state.error?.let { errorResId ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(errorResId),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark Mode")
@Composable
private fun AuthContentPreview() {
    WorkLogProTheme {
        AuthContent(
            state = AuthUiState(isRegistration = false),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Light Mode Registration")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark Mode Registration")
@Composable
private fun AuthContentRegisterPreview() {
    WorkLogProTheme {
        AuthContent(
            state = AuthUiState(isRegistration = true),
            onEvent = {}
        )
    }
}
