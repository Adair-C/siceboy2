package com.example.siceboy.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.siceboy.data.AppGraph
import com.example.siceboy.sync.SyncFeature
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import androidx.work.ListenableWorker.Result as WResult

class FetchSicenetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): WResult {
        val featureOrNull = inputData.getString(KEY_FEATURE)

        // Log inicial con todo el inputData para depurar
        Log.d(TAG, "START feature=$featureOrNull input=$inputData")

        return try {
            val feature = featureOrNull
                ?: return WResult.failure(workDataOf(KEY_ERROR to "Falta feature"))

            val payloadRes: kotlin.Result<String> = when (feature) {

                SyncFeature.KARDEX -> {
                    val lineamiento = inputData.getInt(KEY_LINEAMIENTO, Int.MIN_VALUE)
                    if (lineamiento == Int.MIN_VALUE) {
                        return WResult.failure(workDataOf(KEY_ERROR to "Falta lineamiento para kardex"))
                    }

                    AppGraph.remoteRepo.getKardexRemoto(lineamiento).map { lista ->
                        val arr = JSONArray()
                        lista.forEach { k ->
                            arr.put(JSONObject().apply {
                                put("clave", k.clave)
                                put("materia", k.materia)
                                put("calificacion", k.calificacion)
                                put("acreditacion", k.acreditacion)
                                put("semestre", k.semestre)
                            })
                        }
                        arr.toString()
                    }
                }

                SyncFeature.CARGA -> {
                    AppGraph.remoteRepo.getCargaAcademicaRemoto().map { lista ->
                        val arr = JSONArray()
                        lista.forEach { c ->
                            arr.put(JSONObject().apply {
                                put("sem", c.sem)
                                put("clave", c.clave)
                                put("materia", c.materia)
                                put("docente", c.docente)
                                put("creditos", c.creditos)
                                put("lunes", c.lunes)
                                put("martes", c.martes)
                                put("miercoles", c.miercoles)
                                put("jueves", c.jueves)
                                put("viernes", c.viernes)
                                put("sabado", c.sabado)
                            })
                        }
                        arr.toString()
                    }
                }

                SyncFeature.PARCIALES -> {
                    AppGraph.remoteRepo.getCalificacionesUnidadesRemoto().map { lista ->
                        val arr = JSONArray()
                        lista.forEach { u ->
                            arr.put(JSONObject().apply {
                                put("materia", u.materia)
                                put("unidad1", u.unidad1)
                                put("unidad2", u.unidad2)
                                put("unidad3", u.unidad3)
                                put("unidad4", u.unidad4)
                                put("unidad5", u.unidad5)
                                put("unidad6", u.unidad6)
                                put("unidad7", u.unidad7)
                                put("promedio", u.promedio)
                            })
                        }
                        arr.toString()
                    }
                }

                SyncFeature.FINALES -> {
                    val modEducativo = inputData.getInt(KEY_MOD_EDUCATIVO, Int.MIN_VALUE)
                    if (modEducativo == Int.MIN_VALUE) {
                        return WResult.failure(workDataOf(KEY_ERROR to "Falta modEducativo para finales"))
                    }

                    AppGraph.remoteRepo.getCalificacionesFinalesRemoto(modEducativo).map { lista ->
                        val arr = JSONArray()
                        lista.forEach { f ->
                            arr.put(JSONObject().apply {
                                put("materia", f.materia)
                                put("calificacion", f.calificacion)
                                put("acreditacion", f.acreditacion)
                                put("observaciones", f.observaciones)
                            })
                        }
                        arr.toString()
                    }
                }

                else -> return WResult.failure(workDataOf(KEY_ERROR to "Feature inválida: $feature"))
            }

            if (payloadRes.isFailure) {
                val msg = payloadRes.exceptionOrNull()?.message ?: "Error consultando $feature"
                Log.w(TAG, "RETRY feature=$feature msg=$msg")

                // Para que puedas ver el mensaje desde WorkInfo.progress aunque sea RETRY
                setProgress(workDataOf(KEY_ERROR to msg))

                return WResult.retry()
            }

            val payloadJson = payloadRes.getOrThrow()

            val dir = File(applicationContext.filesDir, "sync_payloads").apply { mkdirs() }
            val outFile = File(dir, "${feature}_${System.currentTimeMillis()}.json")
            outFile.writeText(payloadJson)

            Log.d(TAG, "SUCCESS feature=$feature bytes=${payloadJson.length} path=${outFile.absolutePath}")

            WResult.success(
                workDataOf(
                    KEY_FEATURE to feature,
                    KEY_PAYLOAD_PATH to outFile.absolutePath,
                    KEY_LAST_UPDATED to System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "ERROR (will RETRY) feature=$featureOrNull", e)

            // Igual: deja el mensaje accesible vía progress
            val msg = e.message ?: e.localizedMessage ?: "Error desconocido"
            setProgress(workDataOf(KEY_ERROR to msg))

            WResult.retry()
        }
    }

    companion object {
        private const val TAG = "SYNC_DEBUG"

        const val KEY_FEATURE = "feature"
        const val KEY_PAYLOAD_PATH = "payloadPath"
        const val KEY_LAST_UPDATED = "lastUpdated"
        const val KEY_ERROR = "errorMsg"

        const val KEY_LINEAMIENTO = "lineamiento"
        const val KEY_MOD_EDUCATIVO = "modEducativo"
    }
}