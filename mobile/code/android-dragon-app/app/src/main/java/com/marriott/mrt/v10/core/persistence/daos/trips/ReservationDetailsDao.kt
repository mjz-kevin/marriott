package com.marriott.mrt.v10.core.persistence.daos.trips

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [ReservationDetails] data.
 */
@Dao
interface ReservationDetailsDao {

    @Transaction
    @Query(
        "SELECT * FROM ReservationBasicInfo WHERE tripId = :confirmationNumber COLLATE NOCASE"
    )
    fun getReservationDetails(confirmationNumber: String): Flow<ReservationDetails?>

    @Query(
        "SELECT * FROM ReservationBasicInfo WHERE tripId COLLATE NOCASE in (:confirmationNumberList)"
    )
    fun getReservationDetails(confirmationNumberList: List<String>): Flow<List<ReservationDetails>>

    @Query(
        "SELECT * FROM ReservationBasicInfo WHERE tripId = :confirmationNumber COLLATE NOCASE"
    )
    suspend fun fetchReservationDetails(confirmationNumber: String): ReservationDetails?

    @Query(
        "UPDATE ReservationBasicInfo SET updates = :updates WHERE tripId = :confirmationNumber COLLATE NOCASE"
    )
    suspend fun updateReservationUpdates(confirmationNumber: String, updates: Map<TripUpdateType, TripUpdateModel>)

    @Transaction
    suspend fun clearReservationDetails() {
        clearReservationBasicInfo()
        clearReservationStayInfo()
        clearReservationMobileKeyInfo()
    }

    @Transaction
    suspend fun upsertReservationDetails(resDetails: ReservationDetails) {
        upsertReservationBasicInfo(resDetails.basicInfo)
        resDetails.stayInfo?.let {
            upsertReservationStayInfo(it)
        }
        resDetails.mobileKeyInfo?.let {
            upsertReservationMobileKeyInfo(it)
        }
    }

    @Upsert
    suspend fun upsertReservationBasicInfo(reservationBasicInfo: ReservationBasicInfo)

    @Upsert
    suspend fun upsertReservationStayInfo(reservationStayInfo: ReservationStayInfo)

    @Upsert
    suspend fun upsertReservationMobileKeyInfo(reservationMobileKeyInfo: ReservationMobileKeyInfo)

    @Query("DELETE FROM ReservationBasicInfo")
    suspend fun clearReservationBasicInfo()

    @Query("DELETE FROM ReservationStayInfo")
    suspend fun clearReservationStayInfo()

    @Query("DELETE FROM ReservationMobileKeyInfo")
    suspend fun clearReservationMobileKeyInfo()
}
