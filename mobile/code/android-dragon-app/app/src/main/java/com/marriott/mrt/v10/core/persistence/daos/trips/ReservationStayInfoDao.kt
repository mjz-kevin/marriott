package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [ReservationStayInfo] data.
 */
@Dao
interface ReservationStayInfoDao : BaseDao<ReservationStayInfo> {

    @Query("SELECT * FROM ReservationStayInfo WHERE tripId = :confirmationNumber COLLATE NOCASE")
    fun getReservationStayInfo(confirmationNumber: String): Flow<ReservationStayInfo?>

    @Query("DELETE FROM ReservationStayInfo")
    suspend fun clearReservationStayInfo()

}
