package com.examshorts.app.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AuthScreen(
    onLoggedIn: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoggedIn()
    }

    Scaffold { padding ->
        AuthContent(
            padding = padding,
            state = state,
            onEmailChange = { viewModel.onIntent(AuthIntent.EmailChanged(it)) },
            onPasswordChange = { viewModel.onIntent(AuthIntent.PasswordChanged(it)) },
            onLoginClick = { viewModel.onIntent(AuthIntent.LoginClicked) },
        )
    }
}

@Composable
private fun AuthContent(
    padding: PaddingValues,
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Welcome back")
        Text(text = "Login to continue")

        OutlinedTextField(
            modifier = Modifier.padding(top = 20.dp),
            value = state.email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            singleLine = true,
        )
        OutlinedTextField(
            modifier = Modifier.padding(top = 12.dp),
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )

        Button(
            modifier = Modifier.padding(top = 20.dp),
            onClick = onLoginClick,
            enabled = !state.isLoading,
        ) {
            Text(if (state.isLoading) "Logging in…" else "Login")
        }

        state.errorMessage?.let {
            Text(
                modifier = Modifier.padding(top = 12.dp),
                text = it,
            )
        }
    }
}

