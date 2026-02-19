package com.example.siceboy.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.repository.AlumnoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

class AuthViewModel(
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(matricula: String, password: String) {
        // Evitar múltiples clics mientras carga
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                // 1. Intentamos el login (ALUMNO es el tipo por defecto en SICENET)
                val res = repository.login(matricula, password, "ALUMNO")

                res.onSuccess {
                    // 2. Login exitoso -> Intentamos precargar el perfil en Room
                    // Ignoramos el resultado del perfil porque lo importante es que el login pasó
                    repository.getPerfil().firstOrNull()

                    _state.update { it.copy(loading = false, loggedIn = true) }
                }.onFailure { error ->
                    _state.update { it.copy(
                        loading = false,
                        error = error.message ?: "Credenciales incorrectas"
                    )}
                }
            } catch (e: Exception) {
                _state.update { it.copy(
                    loading = false,
                    error = "Error de conexión: ${e.localizedMessage ?: "Servidor no disponible"}"
                )}
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}