package com.example.siceboy.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.siceboy.data.local.SyncMetaStore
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
    private val appContext: Context,
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PerfilUiState())
    val state: StateFlow<PerfilUiState> = _state.asStateFlow()

    val lastUpdatedPerfil = SyncMetaStore.lastUpdatedFlow(appContext, "perfil")

    fun cargarPerfil() {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            try {
                repository.getPerfil().collect { perfilData ->
                    _state.update {
                        it.copy(
                            loading = false,
                            perfil = perfilData,
                            error = if (perfilData == null) "No hay perfil guardado" else null
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = e.localizedMessage ?: "Error desconocido"
                    )
                }
            }
        }
    }

    fun cerrarSesion(onNavToLogin: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.logout()
                onNavToLogin()
            } catch (e: Exception) {
                onNavToLogin()
            }
        }
    }
}