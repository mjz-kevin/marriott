package com.marriott.mrt.v10.core.persistence.daos.iata

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.iata.IATAModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access IATA marketing campaign tracking data
 */
@Dao
interface IATADao : BaseDao<IATAModel> {

    @Query(
            "SELECT * FROM IATAModel WHERE " +
                    "(customerId = :customerId OR customerId = \"\") ORDER BY expiryDate DESC"
    )
    fun iataFlow(customerId: String): Flow<List<IATAModel>>

    @Query(
            "DELETE FROM IATAModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "AND expiryDate < :now"
    )
    suspend fun deleteExpiredEntries(customerId: String, now: Long = System.currentTimeMillis())
}
