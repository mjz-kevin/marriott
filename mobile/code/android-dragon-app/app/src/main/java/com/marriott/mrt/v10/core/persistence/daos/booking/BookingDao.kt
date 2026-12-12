package com.marriott.mrt.v10.core.persistence.daos.booking

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access booking path data
 */
@Dao
interface BookingDao : BaseDao<BookingModel> {

    @Query("SELECT * FROM BookingModel")
    fun bookingFlow(): Flow<BookingModel?>

    @Query("SELECT * FROM BookingModel LIMIT 1")
    suspend fun getBooking(): BookingModel?

    @Query("DELETE FROM BookingModel")
    suspend fun clearBooking()
}
