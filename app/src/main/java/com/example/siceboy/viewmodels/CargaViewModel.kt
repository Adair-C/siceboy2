package com.example.siceboy.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.local.pojos.CargaEntity
import com.example.siceboy.data.repository.AlumnoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CargaUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val materias: List<CargaEntity> = emptyList()
)

class CargaViewModel(private val repository: AlumnoRepository) : ViewModel() {

    private val _state = MutableStateFlow(CargaUiState())
    val state: StateFlow<CargaUiState> = _state.asStateFlow()

    fun cargarCarga() {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                repository.getCargaAcademica().collect { result ->
                    result.onSuccess { lista ->
                        _state.update { it.copy(loading = false, materias = lista) }
                    }.onFailure { err ->
                        if (_state.value.materias.isEmpty()) {
                            _state.update { it.copy(loading = false, error = err.message) }
                        } else {
                            _state.update { it.copy(loading = false) }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.localizedMessage) }
            }
        }
    }
}