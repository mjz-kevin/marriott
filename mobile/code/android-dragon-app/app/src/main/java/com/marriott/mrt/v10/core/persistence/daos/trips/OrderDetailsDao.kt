package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [OrderDetails] data.
 */
@Dao
interface OrderDetailsDao : BaseDao<OrderDetails> {

    @Query(
        "SELECT * FROM OrderDetails WHERE primaryTripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getOrderDetails(confirmationNumber: String): Flow<OrderDetails?>

    @Query("DELETE FROM OrderDetails")
    suspend fun clearOrderDetails()

    @Query("DELETE FROM OrderDetails WHERE primaryTripId IN (:tripIds)")
    suspend fun deleteByTripIds(tripIds: Set<String>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewOrderDetails(orderDetails: List<OrderDetails>)
}
