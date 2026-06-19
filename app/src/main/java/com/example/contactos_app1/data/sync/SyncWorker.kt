package com.example.contactos_app1.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.contactos_app1.data.AppDatabase
import com.example.contactos_app1.data.sync.SyncStatus

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        return try {

            val db = AppDatabase.getDatabase(applicationContext)

            val syncDao = db.syncQueueDao()

            val pendingItems =
                syncDao.getPendingItems()

            Log.d(
                "SYNC_WORKER",
                "Pendientes: ${pendingItems.size}"
            )

            pendingItems.forEach { item ->

                Log.d(
                    "SYNC_WORKER",
                    "Procesando ${item.action}"
                )

                syncDao.updateStatus(
                    item.id,
                    SyncStatus.SYNCED
                )
            }

            Result.success()

        } catch (e: Exception) {

            Log.e(
                "SYNC_WORKER",
                "ERROR",
                e
            )

            Result.retry()
        }
    }
}