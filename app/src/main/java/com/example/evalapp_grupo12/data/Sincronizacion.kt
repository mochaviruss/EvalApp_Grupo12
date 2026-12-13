package com.example.evalapp_grupo12.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object Sincronizacion {

    private const val NOMBRE = "subir_pendientes"

    fun programar(context: Context) {
        val condiciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val trabajo = OneTimeWorkRequestBuilder<SubirPendientesWorker>()
            .setConstraints(condiciones)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(NOMBRE, ExistingWorkPolicy.APPEND_OR_REPLACE, trabajo)
    }

    fun subidasTerminadas(context: Context): Flow<Int> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(NOMBRE).map { trabajos ->
            trabajos.count { it.state == WorkInfo.State.SUCCEEDED }
        }
}
