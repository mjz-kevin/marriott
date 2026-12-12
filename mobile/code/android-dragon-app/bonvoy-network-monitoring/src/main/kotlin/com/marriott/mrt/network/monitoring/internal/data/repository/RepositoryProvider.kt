package com.marriott.mrt.network.monitoring.internal.data.repository

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.marriott.mrt.network.monitoring.internal.data.room.NetworkMonitoringDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * A singleton to hold the [HttpTransactionRepository] instance.
 * Make sure you call [initialize] before accessing the stored instance.
 */
internal object RepositoryProvider {
    private var transactionRepository: HttpTransactionRepository? = null

    fun transaction(): HttpTransactionRepository {
        return checkNotNull(transactionRepository) {
            "You can't access the transaction repository if you don't initialize it!"
        }
    }

    /**
     * Idempotent method. Must be called before accessing the repositories.
     */
    fun initialize(applicationContext: Context, scope: CoroutineScope = MainScope()) {
        if (transactionRepository == null) {
            val db = NetworkMonitoringDatabase.create(applicationContext)
            transactionRepository =
                    com.marriott.mrt.network.monitoring.internal.data.repository.HttpTransactionDatabaseRepository(
                            db, scope
                    )
        }
    }

    /**
     * Cleanup stored singleton objects
     */
    @VisibleForTesting
    fun close() {
        transactionRepository = null
    }
}
