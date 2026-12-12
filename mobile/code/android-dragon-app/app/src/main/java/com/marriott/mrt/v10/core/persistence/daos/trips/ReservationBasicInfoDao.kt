package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [ReservationBasicInfo] data.
 */
@Dao
interface ReservationBasicInfoDao : BaseDao<ReservationBasicInfo> {

    @Query(
        "SELECT * FROM ReservationBasicInfo WHERE tripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getReservationBasicInfo(confirmationNumber: String): Flow<ReservationBasicInfo?>

    @Query(
        """
    SELECT *
        FROM ReservationBasicInfo r
        INNER JOIN OrderBasicInfo o
            ON r.tripId = o.primaryTripId COLLATE NOCASE
        WHERE NULLIF(o.primaryCancellationNumber, '') IS NULL
"""
    )
    fun getActivePrimaryReservationInfos(): Flow<List<ReservationBasicInfo>>

    @Query("DELETE FROM ReservationBasicInfo")
    suspend fun clearOrder()
}
