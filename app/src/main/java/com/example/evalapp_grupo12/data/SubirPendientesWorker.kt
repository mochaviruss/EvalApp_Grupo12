package com.example.evalapp_grupo12.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class SubirPendientesWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = EvaluacionRepository(RetrofitClient.api, LocalDaoSQLite(applicationContext))
        return try {
            repository.subirPendientes()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
