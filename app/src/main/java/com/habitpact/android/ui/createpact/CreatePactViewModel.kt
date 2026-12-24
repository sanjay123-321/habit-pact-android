package com.habitpact.android.ui.createpact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitpact.android.data.repository.PactRepository
import com.habitpact.android.ui.auth.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreatePactUiState(
    val habitName: String = "",
    val partnerUsername: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
)

class CreatePactViewModel(private val pactRepository: PactRepository) : ViewModel() {

    private val _state = MutableStateFlow(CreatePactUiState())
    val state: StateFlow<CreatePactUiState> = _state.asStateFlow()

    fun onHabitNameChange(value: String) = _state.update { it.copy(habitName = value, error = null) }
    fun onPartnerChange(value: String) = _state.update { it.copy(partnerUsername = value, error = null) }

    fun create(myUsername: String, onCreated: () -> Unit) {
        val s = _state.value
        if (s.isSaving) return
        Validation.pact(s.partnerUsername, s.habitName, myUsername)?.let { msg ->
            _state.update { it.copy(error = msg) }
            return
        }
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            pactRepository.createPact(s.partnerUsername, s.habitName)
                .onSuccess { onCreated() }
                .onFailure { e -> _state.update { it.copy(isSaving = false, error = e.message) } }
        }
    }
}
