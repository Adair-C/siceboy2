package com.example.siceboy.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.siceboy.data.local.pojos.CalificacionFinalEntity
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity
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

data class CalificacionesUiState(
    val loading: Boolean = false,
    val unidades: List<CalificacionUnidadEntity> = emptyList(),
    val finales: List<CalificacionFinalEntity> = emptyList(),
    val error: String? = null,
    val syncParcialesStatus: WorkInfo.State? = null,
    val syncFinalesStatus: WorkInfo.State? = null
)

class CalificacionesViewModel(
    private val appContext: Context,
    private val repository: AlumnoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CalificacionesUiState())
    val state: StateFlow<CalificacionesUiState> = _state.asStateFlow()

    private val _fetchParcialesId = MutableStateFlow<UUID?>(null)
    private val _fetchFinalesId = MutableStateFlow<UUID?>(null)

    private val parcialesWorkInfo: Flow<WorkInfo?> =
        _fetchParcialesId
            .filterNotNull()
            .flatMapLatest { id ->
                WorkManager.getInstance(appContext).getWorkInfoByIdFlow(id)
            }

    private val finalesWorkInfo: Flow<WorkInfo?> =
        _fetchFinalesId
            .filterNotNull()
            .flatMapLatest { id ->
                WorkManager.getInstance(appContext).getWorkInfoByIdFlow(id)
            }

    init {
        viewModelScope.launch {
            parcialesWorkInfo.collect { info ->
                _state.update { it.copy(syncParcialesStatus = info?.state) }

                val progressMsg = info?.progress?.getString("errorMsg")
                if (!progressMsg.isNullOrBlank()) {
                    _state.update { it.copy(error = progressMsg) }
                }

                if (info?.state == WorkInfo.State.FAILED) {
                    val msg = info.outputData.getString("errorMsg")
                        ?: "Falló la sincronización de parciales"
                    _state.update { it.copy(error = msg, loading = false) }
                }
            }
        }

        viewModelScope.launch {
            finalesWorkInfo.collect { info ->
                _state.update { it.copy(syncFinalesStatus = info?.state) }

                val progressMsg = info?.progress?.getString("errorMsg")
                if (!progressMsg.isNullOrBlank()) {
                    _state.update { it.copy(error = progressMsg) }
                }

                if (info?.state == WorkInfo.State.FAILED) {
                    val msg = info.outputData.getString("errorMsg")
                        ?: "Falló la sincronización de finales"
                    _state.update { it.copy(error = msg, loading = false) }
                }
            }
        }
    }

    fun cargarCalificaciones(modEducativo: Int) {
        if (_state.value.loading) return

        _state.update { it.copy(loading = true, error = null) }

        // 1) Disparar sync de parciales
        _fetchParcialesId.value = SyncEnqueuer.enqueueFeatureSync(
            context = appContext,
            feature = SyncFeature.PARCIALES
        )

        // 2) Disparar sync de finales
        _fetchFinalesId.value = SyncEnqueuer.enqueueFeatureSync(
            context = appContext,
            feature = SyncFeature.FINALES,
            modEducativo = modEducativo
        )

        // 3) Leer desde Room mediante repository
        viewModelScope.launch {
            try {
                launch {
                    val listaUnidades = repository.getCalificacionesUnidades().first()

                    _state.update {
                        it.copy(
                            unidades = listaUnidades ?: emptyList(),
                            error = if (listaUnidades == null && it.finales.isEmpty()) {
                                "No hay calificaciones parciales guardadas"
                            } else {
                                it.error
                            }
                        )
                    }
                }

                launch {
                    val listaFinales = repository.getCalificacionesFinales().first()

                    _state.update {
                        it.copy(
                            loading = false,
                            finales = listaFinales ?: emptyList(),
                            error = if (listaFinales == null && it.unidades.isEmpty()) {
                                "No hay calificaciones finales guardadas"
                            } else {
                                it.error
                            }
                        )
                    }
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = e.localizedMessage ?: "Error al cargar calificaciones"
                    )
                }
            }
        }
    }
}