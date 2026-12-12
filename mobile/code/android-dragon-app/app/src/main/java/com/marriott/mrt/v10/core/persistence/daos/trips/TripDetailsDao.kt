package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [TripDetailsModel] data.
 */
@Dao
interface TripDetailsDao : BaseDao<TripDetailsModel> {

    @Query("SELECT * FROM TripDetailsModel WHERE confirmationNumber = :confirmationNumber COLLATE NOCASE")
    suspend fun getTripDetails(confirmationNumber: String): TripDetailsModel?

    @Query(
            "SELECT * FROM TripDetailsModel WHERE customerId = :customerId AND confirmationNumber = :confirmationNumber COLLATE NOCASE"
    )
    fun getTripDetails(customerId: String, confirmationNumber: String): Flow<TripDetailsModel?>

    @Query(
            "SELECT * FROM TripDetailsModel WHERE customerId = :customerId AND confirmationNumber COLLATE NOCASE in (:confirmationNumberList)"
    )
    fun getTripDetails(customerId: String, confirmationNumberList: List<String>): Flow<List<TripDetailsModel>>

    @Query("DELETE FROM TripDetailsModel WHERE confirmationNumber = :confirmationNumber COLLATE NOCASE")
    suspend fun deleteTripDetails(confirmationNumber: String)

    @Query(
            "UPDATE TripDetailsModel SET updates = :updates WHERE confirmationNumber = :confirmationNumber COLLATE NOCASE"
    )
    suspend fun updateTripUpdates(confirmationNumber: String, updates: Map<TripUpdateType, TripUpdateModel>)

    @Query("DELETE FROM TripDetailsModel")
    suspend fun clearTripDetails()
}
