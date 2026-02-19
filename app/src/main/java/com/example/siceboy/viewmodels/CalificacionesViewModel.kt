package com.example.siceboy.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.local.pojos.CalificacionFinalEntity
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity
import com.example.siceboy.data.repository.AlumnoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalificacionesUiState(
    val loading: Boolean = false,
    val unidades: List<CalificacionUnidadEntity> = emptyList(),
    val finales: List<CalificacionFinalEntity> = emptyList(),
    val error: String? = null
)

class CalificacionesViewModel(
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CalificacionesUiState())
    val state: StateFlow<CalificacionesUiState> = _state.asStateFlow()

    /**
     * Carga ambos tipos de calificaciones.
     * @param modEducativo Necesario para la petición de Calificaciones Finales.
     */
    fun cargarCalificaciones(modEducativo: Int) {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                // 1. Cargamos Calificaciones por Unidad
                repository.getCalificacionesUnidades().collect { result ->
                    result.onSuccess { listaUnidades ->
                        _state.update { it.copy(unidades = listaUnidades) }
                    }
                    // No ponemos loading = false aquí porque falta la segunda petición
                }

                // 2. Cargamos Calificaciones Finales
                repository.getCalificacionesFinales(modEducativo).collect { result ->
                    result.onSuccess { listaFinales ->
                        _state.update { it.copy(loading = false, finales = listaFinales) }
                    }.onFailure { err ->
                        // Si fallan las finales pero tenemos unidades, solo quitamos el loading
                        if (_state.value.unidades.isEmpty()) {
                            _state.update { it.copy(loading = false, error = err.message) }
                        } else {
                            _state.update { it.copy(loading = false) }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, error = e.localizedMessage ?: "Error al conectar")
                }
            }
        }
    }
}