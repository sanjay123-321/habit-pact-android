package com.habitpact.android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitpact.android.data.remote.PactDto
import com.habitpact.android.data.repository.ApiException
import com.habitpact.android.data.repository.AuthRepository
import com.habitpact.android.data.repository.PactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val pacts: List<PactDto> = emptyList(),
    val isLoading: Boolean = false,
    val checkingInId: Long? = null,
    val error: String? = null,
    val sessionExpired: Boolean = false,
)

class HomeViewModel(
    private val pactRepository: PactRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun refresh() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            pactRepository.getMyPacts()
                .onSuccess { list -> _state.update { it.copy(pacts = list, isLoading = false) } }
                .onFailure { handleError(it) }
        }
    }

    fun checkIn(pactId: Long) {
        if (_state.value.checkingInId != null) return
        _state.update { it.copy(checkingInId = pactId, error = null) }
        viewModelScope.launch {
            pactRepository.checkIn(pactId)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(
                            pacts = s.pacts.map { if (it.id == updated.id) updated else it },
                            checkingInId = null,
                        )
                    }
                }
                .onFailure { handleError(it) }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }

    fun dismissError() = _state.update { it.copy(error = null) }

    private fun handleError(e: Throwable) {
        val code = (e as? ApiException)?.code
        val expired = code == 401 || code == 403
        _state.update {
            it.copy(
                isLoading = false,
                checkingInId = null,
                error = e.message ?: "Something went wrong.",
                sessionExpired = expired,
            )
        }
    }
}
