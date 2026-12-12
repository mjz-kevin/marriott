package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [ReservationMobileKeyInfo] data.
 */
@Dao
interface ReservationMobileKeyInfoDao : BaseDao<ReservationMobileKeyInfo> {
    @Query(
        "SELECT * FROM ReservationMobileKeyInfo WHERE tripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getReservationMobileKeyInfo(confirmationNumber: String): Flow<ReservationMobileKeyInfo?>

    @Query("DELETE FROM ReservationMobileKeyInfo")
    suspend fun clearReservationMobileKeyInfo()
}
