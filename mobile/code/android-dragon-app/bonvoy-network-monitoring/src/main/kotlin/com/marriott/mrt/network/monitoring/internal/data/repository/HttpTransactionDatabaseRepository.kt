package com.marriott.mrt.network.monitoring.internal.data.repository

import androidx.lifecycle.LiveData
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransactionTuple
import com.marriott.mrt.network.monitoring.internal.data.room.NetworkMonitoringDatabase
import com.marriott.mrt.network.monitoring.internal.support.distinctUntilChanged
import kotlinx.coroutines.CoroutineScope

internal class HttpTransactionDatabaseRepository(
        private val database: NetworkMonitoringDatabase,
        private val scope: CoroutineScope
) : HttpTransactionRepository {
    private val transactionDao get() = database.transactionDao()

    override fun getFilteredTransactionTuples(
        code: String,
        path: String,
    ): LiveData<List<HttpTransactionTuple>> {
        val pathQuery = if (path.isNotEmpty()) "%$path%" else "%"
        return transactionDao.getFilteredTuples(
            "$code%",
            pathQuery = pathQuery,
            graphQlQuery = pathQuery,
        )
    }

    override fun getTransaction(transactionId: Long): LiveData<HttpTransaction?> {
        return transactionDao.getById(transactionId)
            .distinctUntilChanged(scope = scope) { old, new -> old?.hasTheSameContent(new) != false }
    }

    override fun getSortedTransactionTuples(): LiveData<List<HttpTransactionTuple>> {
        return transactionDao.getSortedTuples()
    }

    override suspend fun deleteAllTransactions() {
        transactionDao.deleteAll()
    }

    override suspend fun insertTransaction(transaction: HttpTransaction) {
        val id = transactionDao.insert(transaction)
        transaction.id = id ?: 0
    }

    override suspend fun updateTransaction(transaction: HttpTransaction): Int {
        return transactionDao.update(transaction)
    }

    override suspend fun deleteOldTransactions(threshold: Long) {
        transactionDao.deleteBefore(threshold)
    }

    override suspend fun getAllTransactions(): List<HttpTransaction> = transactionDao.getAll()

    override fun getTransactionsInTimeRange(minTimestamp: Long?): List<HttpTransaction> {
        val timestamp = minTimestamp ?: 0L
        return transactionDao.getTransactionsInTimeRange(timestamp)
    }
}
