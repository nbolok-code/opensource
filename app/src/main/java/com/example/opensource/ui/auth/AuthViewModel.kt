package com.example.opensource.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.repository.AuthResult
import com.example.opensource.data.repository.FitTrackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AuthViewModel(private val repository: FitTrackRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Please fill in all fields")
            return
        }
        _state.value = AuthUiState(loading = true)
        viewModelScope.launch {
            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> _state.value = AuthUiState(success = true)
                is AuthResult.Error -> _state.value = AuthUiState(error = result.message)
            }
        }
    }

    fun signUp(name: String, email: String, password: String, confirm: String) {
        if (password != confirm) {
            _state.value = AuthUiState(error = "Passwords do not match")
            return
        }
        _state.value = AuthUiState(loading = true)
        viewModelScope.launch {
            when (val result = repository.signUp(name, email, password)) {
                is AuthResult.Success -> _state.value = AuthUiState(success = true)
                is AuthResult.Error -> _state.value = AuthUiState(error = result.message)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}