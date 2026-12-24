package com.habitpact.android.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitpact.android.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onUsernameChange(value: String) = _state.update { it.copy(username = value, error = null) }
    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }

    fun login(onSuccess: () -> Unit) {
        val s = _state.value
        Validation.login(s.username, s.password)?.let { msg ->
            _state.update { it.copy(error = msg) }
            return
        }
        submit(onSuccess) { authRepository.login(s.username, s.password) }
    }

    fun register(onSuccess: () -> Unit) {
        val s = _state.value
        Validation.register(s.username, s.email, s.password)?.let { msg ->
            _state.update { it.copy(error = msg) }
            return
        }
        submit(onSuccess) { authRepository.register(s.username, s.email, s.password) }
    }

    private fun submit(onSuccess: () -> Unit, call: suspend () -> Result<Unit>) {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            call()
                .onSuccess {
                    _state.update { AuthUiState() }
                    onSuccess()
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Something went wrong.") }
                }
        }
    }
}
