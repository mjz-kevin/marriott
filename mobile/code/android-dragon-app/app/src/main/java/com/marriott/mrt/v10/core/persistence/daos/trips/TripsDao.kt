package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [TripsModel] data.
 */
@Dao
interface TripsDao : BaseDao<TripsModel> {

    @Query("SELECT * FROM TripsModel WHERE status = :status")
    fun getTripsFlow(status: TripStatus): Flow<TripsModel?>

    @Query("SELECT * FROM TripsModel WHERE status = :status")
    suspend fun getTrips(status: TripStatus): TripsModel?

    @Query("DELETE FROM TripsModel")
    suspend fun clearTrips()
}
