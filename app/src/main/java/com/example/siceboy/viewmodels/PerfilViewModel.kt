package com.example.siceboy.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.local.pojos.AlumnoPerfil
import com.example.siceboy.data.repository.AlumnoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val perfil: AlumnoPerfil? = null
)

class PerfilViewModel(
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PerfilUiState())
    val state: StateFlow<PerfilUiState> = _state.asStateFlow()

    fun cargarPerfil() {
        // Evitamos recargar si ya estamos en proceso o si ya tenemos datos (opcional)
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                // Al usar collect, recibiremos primero el dato de Room (Caché)
                // y posteriormente el resultado de la petición de Red.
                repository.getPerfil().collect { result ->
                    result.onSuccess { perfilData ->
                        _state.update {
                            it.copy(loading = false, perfil = perfilData, error = null)
                        }
                    }.onFailure { error ->
                        // Lógica inteligente: Si ya hay datos en pantalla (caché),
                        // no mostramos el error de red (ej. timeout) para no molestar al usuario.
                        if (_state.value.perfil == null) {
                            _state.update { it.copy(loading = false, error = error.message) }
                        } else {
                            _state.update { it.copy(loading = false) }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, error = e.localizedMessage ?: "Error desconocido")
                }
            }
        }
    }

    fun cerrarSesion(onNavToLogin: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.logout()
                // Es vital que la navegación ocurra después de limpiar la DB
                onNavToLogin()
            } catch (e: Exception) {
                // En caso de error al borrar, igual intentamos salir
                onNavToLogin()
            }
        }
    }
}