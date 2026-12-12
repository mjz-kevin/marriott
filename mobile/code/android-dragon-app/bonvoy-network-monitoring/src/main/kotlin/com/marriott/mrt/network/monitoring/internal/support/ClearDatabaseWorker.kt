package com.marriott.mrt.network.monitoring.internal.support

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.network.monitoring.internal.data.repository.RepositoryProvider

/**
 * This class is responsible for clearing the database.
 */
internal class ClearDatabaseWorker(
        context: Context,
        val params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        RepositoryProvider.initialize(applicationContext)
        RepositoryProvider.transaction().deleteAllTransactions()
        NotificationHelper.clearBuffer()
        NotificationHelper(applicationContext).dismissNotifications()
        return Result.success()
    }

}
