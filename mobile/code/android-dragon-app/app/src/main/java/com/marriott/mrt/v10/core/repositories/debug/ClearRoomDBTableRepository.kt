package com.marriott.mrt.v10.core.repositories.debug

import com.marriott.mrt.v10.core.persistence.daos.booking.BookingDao
import com.marriott.mrt.v10.core.persistence.daos.booking.RateTypeDao
import com.marriott.mrt.v10.core.persistence.daos.search.LocationDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentBookingSearchDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentViewedDao
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.RoomDBTable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Repository used to clear out records in the Room Model DB
 */
class ClearRoomDBTableRepository @Inject constructor(
        private val bookingDao: BookingDao,
        private val locationDao: LocationDao,
        private val rateTypeDao: RateTypeDao,
        private val recentBookingSearchDao: RecentBookingSearchDao,
        private val recentViewedDao: RecentViewedDao
) {

    /**
     * Clear the Room DB Table using fields if provided
     *
     * @param roomDBTable Table to clear
     * @param fields optional fields to use for clearing specific records
     */
    suspend fun clearRoomDBTable(roomDBTable: RoomDBTable, fields: Map<String, String>) {
        when (roomDBTable) {
            RoomDBTable.BOOKING_MODEL -> {
                clearBookingModelTable()
            }

            RoomDBTable.LOCATION -> {
                clearLocationTable()
            }

            RoomDBTable.RATE_TYPE -> {
                clearRateTypeTable(fields = fields)
            }

            RoomDBTable.RECENT_BOOKING_SEARCH -> {
                clearRecentBookingSearchTable()
            }

            RoomDBTable.RECENT_VIEWED -> {
                clearRecentViewedTable()
            }
        }
    }

    /**
     * Clears the Booking Model
     */
    private suspend fun clearBookingModelTable() =
            withContext(Dispatchers.IO) {
                bookingDao.clearBooking()
            }

    /**
     * Clears the Location
     */
    private suspend fun clearLocationTable() =
            withContext(Dispatchers.IO) {
                locationDao.clearRecentSearch()
            }

    /**
     * Clears the Rate Table - either full table or record matching `rateName` and `customerId`
     *
     * @param fields optional fields to use for clearing specific records clear entire table if empty
     */
    private suspend fun clearRateTypeTable(fields: Map<String, String>) =
            withContext(Dispatchers.IO) {
                val rateName = fields["rateName"]
                val customerId = fields["customerId"]

                if (rateName != null && customerId != null) {
                    rateTypeDao.deleteRateCode(
                            rateName = rateName,
                            customerId = customerId
                    )
                } else {
                    rateTypeDao.clearRateType()
                }
            }

    /**
     * Clears Recent Booking Search Table
     */
    private suspend fun clearRecentBookingSearchTable() =
            withContext(Dispatchers.IO) {
                recentBookingSearchDao.clearRecentBookingSearch()
            }

    /**
     * Clears Recent Viewed Table
     */
    private suspend fun clearRecentViewedTable() =
            withContext(Dispatchers.IO) {
                recentViewedDao.clearRecentViewed()
            }
}
