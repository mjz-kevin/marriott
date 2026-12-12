package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [OrderBasicInfo] data.
 */
@Dao
interface OrderBasicInfoDao : BaseDao<OrderBasicInfo> {

    @Query(
        "SELECT * FROM OrderBasicInfo WHERE (:isActive = 1 AND NULLIF(primaryCancellationNumber, '') IS NULL) OR (:isActive = 0 AND primaryCancellationNumber IS NOT NULL)"
    )
    fun getOrders(isActive: Boolean): Flow<List<OrderBasicInfo>>

    @Query(
        "SELECT * FROM OrderBasicInfo WHERE primaryTripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getOrderBasicInfo(confirmationNumber: String): Flow<OrderBasicInfo?>

    @Query(
        "SELECT primaryTripId FROM OrderBasicInfo WHERE (:isActive = 1 AND NULLIF(primaryCancellationNumber, '') IS NULL) OR (:isActive = 0 AND primaryCancellationNumber IS NOT NULL)"
    )
    suspend fun getPrimaryTripIds(isActive: Boolean): List<String>

    @Query(
        "SELECT propertyCode FROM OrderBasicInfo WHERE orderId = :orderId COLLATE NOCASE"
    )
    suspend fun getPropertyCodeForOrderId(orderId: String): String?

    @Query("DELETE FROM OrderBasicInfo WHERE primaryTripId IN (:tripIds)")
    suspend fun deleteByTripIds(tripIds: Set<String>)

    @Query("DELETE FROM OrderBasicInfo")
    suspend fun clearBasicOrders()
}
