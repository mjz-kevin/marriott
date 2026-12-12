package com.marriott.mrt.network.monitoring.internal.support

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration

internal class ClearDatabaseJobIntentServiceReceiver : BroadcastReceiver() {

    override fun onReceive(
            context: Context,
            intent: Intent,
    ) {
        val requestMessagesRequest = OneTimeWorkRequestBuilder<ClearDatabaseWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInitialDelay(Duration.ZERO)
                .addTag("cleardb")
                .build()
        WorkManager.getInstance(context).beginUniqueWork(
                "cleardb", // unique worker for each confirmation
                ExistingWorkPolicy.REPLACE,
                requestMessagesRequest

        ).enqueue()

    }
}
