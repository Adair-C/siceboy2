package com.example.siceboy.sync

import android.content.Context
import androidx.work.*
import com.example.siceboy.workers.FetchAuthPerfilWorker
import com.example.siceboy.workers.FetchSicenetWorker
import com.example.siceboy.workers.StoreAuthPerfilWorker
import com.example.siceboy.workers.StoreSicenetWorker
import java.util.UUID
import java.util.concurrent.TimeUnit

object SyncEnqueuer {

    private const val UNIQUE_LOGIN_SYNC = "UNIQUE_LOGIN_SYNC"

    fun enqueueLoginSync(
        context: Context,
        matricula: String,
        password: String,
        tipo: String = "ALUMNO"
    ): UUID {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val fetch = OneTimeWorkRequestBuilder<FetchAuthPerfilWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(
                workDataOf(
                    FetchAuthPerfilWorker.KEY_MATRICULA to matricula,
                    FetchAuthPerfilWorker.KEY_PASSWORD to password,
                    FetchAuthPerfilWorker.KEY_TIPO to tipo
                )
            )
            .build()

        val store = OneTimeWorkRequestBuilder<StoreAuthPerfilWorker>()
            .build()

        WorkManager.getInstance(context)
            .beginUniqueWork(UNIQUE_LOGIN_SYNC, ExistingWorkPolicy.REPLACE, fetch)
            .then(store)
            .enqueue()

        return fetch.id
    }

    fun enqueueFeatureSync(
        context: Context,
        feature: String,
        lineamiento: Int? = null,
        modEducativo: Int? = null
    ): UUID {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val input = mutableMapOf<String, Any>(
            FetchSicenetWorker.KEY_FEATURE to feature
        )
        if (lineamiento != null) input[FetchSicenetWorker.KEY_LINEAMIENTO] = lineamiento
        if (modEducativo != null) input[FetchSicenetWorker.KEY_MOD_EDUCATIVO] = modEducativo

        val fetch = OneTimeWorkRequestBuilder<FetchSicenetWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(*input.map { it.key to it.value }.toTypedArray()))
            .build()

        val store = OneTimeWorkRequestBuilder<StoreSicenetWorker>().build()

        WorkManager.getInstance(context)
            .beginUniqueWork("SYNC_$feature", ExistingWorkPolicy.REPLACE, fetch)
            .then(store)
            .enqueue()

        return fetch.id
    }
}