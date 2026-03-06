package com.example.siceboy.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.siceboy.data.AppGraph
import com.example.siceboy.data.local.SyncMetaStore
import com.example.siceboy.data.local.pojos.AlumnoPerfil
import org.json.JSONObject

class StoreAuthPerfilWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val perfilJson = inputData.getString(FetchAuthPerfilWorker.KEY_PERFIL_JSON)
            ?: return Result.failure(workDataOf(FetchAuthPerfilWorker.KEY_ERROR to "No llegó perfilJson"))

        val lastUpdated = inputData.getLong(FetchAuthPerfilWorker.KEY_LAST_UPDATED, 0L)

        return try {
            val obj = JSONObject(perfilJson)

            val perfil = AlumnoPerfil(
                fechaReins = obj.optString("fechaReins", ""),
                modEducativo = obj.optInt("modEducativo", 0),
                adeudo = obj.optBoolean("adeudo", false),
                urlFoto = obj.optString("urlFoto", ""),
                adeudoDescripcion = obj.optString("adeudoDescripcion", ""),
                inscrito = obj.optBoolean("inscrito", false),
                estatus = obj.optString("estatus", ""),
                semActual = obj.optInt("semActual", 0),
                cdtosAcumulados = obj.optInt("cdtosAcumulados", 0),
                cdtosActuales = obj.optInt("cdtosActuales", 0),
                especialidad = obj.optString("especialidad", ""),
                carrera = obj.optString("carrera", ""),
                lineamiento = obj.optInt("lineamiento", 0),
                nombre = obj.optString("nombre", ""),
                matricula = obj.optString("matricula", "")
            )

            // ✅ Guardar en Room (ajusta el nombre si tu DAO se llama distinto)
            // Lo más común:
            AppGraph.db.alumnoDao().insertPerfil(perfil)

            // ✅ Guardar "última actualización" para etiqueta offline
            SyncMetaStore.setLastUpdated(applicationContext, "perfil", lastUpdated)

            Result.success()
        } catch (e: Exception) {
            Result.failure(workDataOf(FetchAuthPerfilWorker.KEY_ERROR to (e.message ?: "Error store")))
        }
    }
}