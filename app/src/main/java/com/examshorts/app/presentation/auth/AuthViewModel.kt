package com.examshorts.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.repository.AuthRepository
import com.examshorts.app.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    init {
        viewModelScope.launch {
            authRepository.session.collect { session ->
                _state.update { it.copy(isLoggedIn = session != null) }
            }
        }
    }

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.EmailChanged -> _state.update { it.copy(email = intent.value, errorMessage = null) }
            is AuthIntent.PasswordChanged -> _state.update { it.copy(password = intent.value, errorMessage = null) }
            AuthIntent.LoginClicked -> login()
        }
    }

    private fun login() {
        val email = _state.value.email.trim()
        val password = _state.value.password
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(errorMessage = "Enter email and password") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = loginUseCase(email = email, password = password)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, isLoggedIn = true) }
                is AppResult.Error -> _state.update { it.copy(isLoading = false, errorMessage = result.message) }
                AppResult.Loading -> Unit
            }
        }
    }
}

