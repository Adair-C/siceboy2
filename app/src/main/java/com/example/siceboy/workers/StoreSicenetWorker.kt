package com.example.siceboy.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.siceboy.data.AppGraph
import com.example.siceboy.data.local.SyncMetaStore
import com.example.siceboy.data.local.pojos.*
import com.example.siceboy.sync.SyncFeature
import org.json.JSONArray
import java.io.File
import androidx.work.ListenableWorker.Result as WResult

class StoreSicenetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): WResult {
        val feature = inputData.getString(FetchSicenetWorker.KEY_FEATURE)
            ?: return Result.failure(workDataOf(FetchSicenetWorker.KEY_ERROR to "Falta feature"))

        val path = inputData.getString(FetchSicenetWorker.KEY_PAYLOAD_PATH)
            ?: return Result.failure(workDataOf(FetchSicenetWorker.KEY_ERROR to "Falta payloadPath"))

        val lastUpdated = inputData.getLong(FetchSicenetWorker.KEY_LAST_UPDATED, 0L)

        return try {
            val file = File(path)
            if (!file.exists()) {
                return Result.failure(workDataOf(FetchSicenetWorker.KEY_ERROR to "No existe payload file"))
            }

            val json = file.readText()
            val arr = JSONArray(json)

            when (feature) {

                SyncFeature.KARDEX -> {
                    val lista = mutableListOf<KardexEntity>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        lista.add(
                            KardexEntity(
                                clave = o.optString("clave"),
                                materia = o.optString("materia"),
                                calificacion = o.optInt("calificacion"),
                                acreditacion = o.optString("acreditacion"),
                                semestre = o.optInt("semestre")
                            )
                        )
                    }
                    // ✅ AJUSTA estos métodos según tus DAOs
                    AppGraph.db.kardexDao().clearKardex()
                    AppGraph.db.kardexDao().insertKardex(lista)
                }

                SyncFeature.CARGA -> {
                    val lista = mutableListOf<CargaEntity>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        lista.add(
                            CargaEntity(
                                sem = o.optInt("sem"),
                                clave = o.optString("clave"),
                                materia = o.optString("materia"),
                                docente = o.optString("docente"),
                                creditos = o.optInt("creditos"),
                                lunes = o.optString("lunes"),
                                martes = o.optString("martes"),
                                miercoles = o.optString("miercoles"),
                                jueves = o.optString("jueves"),
                                viernes = o.optString("viernes"),
                                sabado = o.optString("sabado")
                            )
                        )
                    }
                    AppGraph.db.cargaDao().clearCarga()
                    AppGraph.db.cargaDao().insertCarga(lista)
                }

                SyncFeature.PARCIALES -> {
                    val lista = mutableListOf<CalificacionUnidadEntity>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        lista.add(
                            CalificacionUnidadEntity(
                                materia = o.optString("materia"),
                                unidad1 = o.optString("unidad1"),
                                unidad2 = o.optString("unidad2"),
                                unidad3 = o.optString("unidad3"),
                                unidad4 = o.optString("unidad4"),
                                unidad5 = o.optString("unidad5"),
                                unidad6 = o.optString("unidad6"),
                                unidad7 = o.optString("unidad7"),
                                promedio = o.optString("promedio")
                            )
                        )
                    }
                    AppGraph.db.calificacionUnidadDao().clearCalificaciones()
                    AppGraph.db.calificacionUnidadDao().insertCalificaciones(lista)
                }

                SyncFeature.FINALES -> {
                    val lista = mutableListOf<CalificacionFinalEntity>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        lista.add(
                            CalificacionFinalEntity(
                                materia = o.optString("materia"),
                                calificacion = o.optInt("calificacion"),
                                acreditacion = o.optString("acreditacion"),
                                observaciones = o.optString("observaciones")
                            )
                        )
                    }
                    AppGraph.db.calificacionFinalDao().clearFinales()
                    AppGraph.db.calificacionFinalDao().insertFinales(lista)
                }

                else -> return Result.failure(workDataOf(FetchSicenetWorker.KEY_ERROR to "Feature inválida: $feature"))
            }

            SyncMetaStore.setLastUpdated(applicationContext, feature, lastUpdated)
            file.delete()

            Result.success()
        } catch (e: Exception) {
            Result.failure(workDataOf(FetchSicenetWorker.KEY_ERROR to (e.message ?: "Error store")))
        }
    }
}