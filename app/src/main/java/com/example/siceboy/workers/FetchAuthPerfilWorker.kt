package com.example.siceboy.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.siceboy.data.AppGraph
import org.json.JSONObject

class FetchAuthPerfilWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val matricula = inputData.getString(KEY_MATRICULA)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Falta matrícula"))
        val password = inputData.getString(KEY_PASSWORD)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Falta password"))
        val tipo = inputData.getString(KEY_TIPO) ?: "ALUMNO"

        // 1) Login (usa tu AlumnoRepository local que ya limpia Room cuando es success)
        val loginRes = AppGraph.remoteRepo.login(matricula, password, tipo)
        if (loginRes.isFailure) {
            val msg = loginRes.exceptionOrNull()?.message ?: "Credenciales incorrectas"
            return Result.failure(workDataOf(KEY_ERROR to msg))
        }

        // 2) Perfil (DIRECTO al remoto para cumplir consigna: "consulta a la API")
        val perfilRes = AppGraph.remoteRepo.getPerfil()
        if (perfilRes.isFailure) {
            val msg = perfilRes.exceptionOrNull()?.message ?: "Error consultando perfil"
            return Result.retry() // red/servidor suele ser temporal
        }

        val perfil = perfilRes.getOrThrow()

        val perfilJson = JSONObject().apply {
            put("fechaReins", perfil.fechaReins)
            put("modEducativo", perfil.modEducativo)
            put("adeudo", perfil.adeudo)
            put("urlFoto", perfil.urlFoto)
            put("adeudoDescripcion", perfil.adeudoDescripcion)
            put("inscrito", perfil.inscrito)
            put("estatus", perfil.estatus)
            put("semActual", perfil.semActual)
            put("cdtosAcumulados", perfil.cdtosAcumulados)
            put("cdtosActuales", perfil.cdtosActuales)
            put("especialidad", perfil.especialidad)
            put("carrera", perfil.carrera)
            put("lineamiento", perfil.lineamiento)
            put("nombre", perfil.nombre)
            put("matricula", perfil.matricula)
        }.toString()

        return Result.success(
            workDataOf(
                KEY_PERFIL_JSON to perfilJson,
                KEY_LAST_UPDATED to System.currentTimeMillis()
            )
        )
    }

    companion object {
        const val KEY_MATRICULA = "matricula"
        const val KEY_PASSWORD = "password"
        const val KEY_TIPO = "tipo"
        const val KEY_PERFIL_JSON = "perfilJson"
        const val KEY_LAST_UPDATED = "lastUpdated"
        const val KEY_ERROR = "errorMsg"
    }
}