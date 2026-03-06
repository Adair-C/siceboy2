package com.example.siceboy.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.siceboy.sync.SyncEnqueuer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

class AuthViewModel(
    private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _fetchWorkId = MutableStateFlow<UUID?>(null)

    val fetchWorkInfo: StateFlow<WorkInfo?> =
        _fetchWorkId
            .filterNotNull()
            .flatMapLatest { id ->
                WorkManager.getInstance(appContext).getWorkInfoByIdFlow(id)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            fetchWorkInfo.collect { info ->
                when (info?.state) {
                    WorkInfo.State.RUNNING,
                    WorkInfo.State.ENQUEUED -> {
                        _state.update { it.copy(loading = true, error = null) }
                    }

                    WorkInfo.State.SUCCEEDED -> {
                        _state.update {
                            it.copy(
                                loading = false,
                                error = null,
                                loggedIn = true
                            )
                        }
                    }

                    WorkInfo.State.FAILED -> {
                        val msg = info.outputData.getString("errorMsg")
                            ?: "No se pudo iniciar sesión"
                        _state.update {
                            it.copy(
                                loading = false,
                                error = msg,
                                loggedIn = false
                            )
                        }
                    }

                    WorkInfo.State.CANCELLED -> {
                        _state.update {
                            it.copy(
                                loading = false,
                                error = "Proceso cancelado",
                                loggedIn = false
                            )
                        }
                    }

                    else -> Unit
                }

                // También leer progress por si el worker entra en retry
                val progressMsg = info?.progress?.getString("errorMsg")
                if (!progressMsg.isNullOrBlank()) {
                    _state.update { it.copy(error = progressMsg) }
                }
            }
        }
    }

    fun login(matricula: String, password: String) {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null, loggedIn = false) }

        val fetchId = SyncEnqueuer.enqueueLoginSync(
            context = appContext,
            matricula = matricula,
            password = password,
            tipo = "ALUMNO"
        )
        _fetchWorkId.value = fetchId
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}