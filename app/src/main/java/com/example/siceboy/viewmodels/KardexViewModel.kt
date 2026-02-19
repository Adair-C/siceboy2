package com.example.siceboy.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.local.pojos.KardexEntity
import com.example.siceboy.data.repository.AlumnoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KardexUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val materias: List<KardexEntity> = emptyList()
)

class KardexViewModel(private val repository: AlumnoRepository) : ViewModel() {

    private val _state = MutableStateFlow(KardexUiState())
    val state: StateFlow<KardexUiState> = _state.asStateFlow()

    init {
        android.util.Log.d("DEBUG_SICE", "KardexViewModel creado")
    }
    fun cargarKardex(lineamiento: Int) {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                val result = repository.getKardex(lineamiento).first()  // ✅ solo 1 emisión

                result.onSuccess { lista ->
                    _state.update { it.copy(loading = false, materias = lista) }
                }.onFailure { err ->
                    _state.update { it.copy(loading = false, error = err.message) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.localizedMessage) }
            }
        }
    }

}