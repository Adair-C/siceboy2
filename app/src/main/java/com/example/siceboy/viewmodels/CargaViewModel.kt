package com.example.siceboy.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.siceboy.data.local.pojos.CargaEntity
import com.example.siceboy.data.repository.AlumnoRepository
import com.example.siceboy.sync.SyncEnqueuer
import com.example.siceboy.sync.SyncFeature
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CargaUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val materias: List<CargaEntity> = emptyList(),
    val syncStatus: WorkInfo.State? = null
)

class CargaViewModel(
    private val appContext: Context,
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CargaUiState())
    val state: StateFlow<CargaUiState> = _state.asStateFlow()

    private val _fetchId = MutableStateFlow<UUID?>(null)

    private val fetchWorkInfo: Flow<WorkInfo?> =
        _fetchId
            .filterNotNull()
            .flatMapLatest { id ->
                WorkManager.getInstance(appContext).getWorkInfoByIdFlow(id)
            }

    init {
        viewModelScope.launch {
            fetchWorkInfo.collect { info ->
                _state.update { it.copy(syncStatus = info?.state) }

                val progressMsg = info?.progress?.getString("errorMsg")
                if (!progressMsg.isNullOrBlank()) {
                    _state.update { it.copy(error = progressMsg) }
                }

                if (info?.state == WorkInfo.State.FAILED) {
                    val msg = info.outputData.getString("errorMsg")
                        ?: "Falló la sincronización de carga"
                    _state.update { it.copy(error = msg, loading = false) }
                }
            }
        }
    }

    fun cargarCarga() {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        // 1) Disparar sync con WorkManager
        val id = SyncEnqueuer.enqueueFeatureSync(
            context = appContext,
            feature = SyncFeature.CARGA
        )
        _fetchId.value = id

        // 2) Leer desde Room a través del repository
        viewModelScope.launch {
            try {
                val lista = repository.getCargaAcademica().first()

                _state.update {
                    it.copy(
                        loading = false,
                        materias = lista ?: emptyList(),
                        error = if (lista == null) "No hay carga guardada" else null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = e.localizedMessage ?: "Error al cargar la carga académica"
                    )
                }
            }
        }
    }
}