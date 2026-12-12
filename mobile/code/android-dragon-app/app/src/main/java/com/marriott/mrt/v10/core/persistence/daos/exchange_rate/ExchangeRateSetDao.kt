package com.marriott.mrt.v10.core.persistence.daos.exchange_rate

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateSetModel
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for interacting with the [ExchangeRateSetModel] entity in the database.
 *
 * This interface provides methods for performing database operations related to exchange rate sets,
 * such as inserting, updating, deleting, and querying.
 */
@Dao
interface ExchangeRateSetDao : BaseDao<ExchangeRateSetModel> {

    /**
     * Retrieves an [ExchangeRateSetModel] from the database as a [Flow] based on the provided key.
     *
     * @return A [Flow] emitting the [ExchangeRateSetModel] associated with the given key.
     *         If no matching entity is found, the [Flow] will not emit any items.
     */
    @Query("SELECT * FROM ExchangeRateSetModel")
    fun getExchangeRateSetFlow(): Flow<ExchangeRateSetModel?>
}
