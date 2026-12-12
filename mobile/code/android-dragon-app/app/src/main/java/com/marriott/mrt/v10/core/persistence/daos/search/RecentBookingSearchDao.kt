package com.marriott.mrt.v10.core.persistence.daos.search

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository.Companion.NUMBER_RECENT_BOOKING_SEARCHES_TO_DISPLAY
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Recent Booking Searches
 */
@Dao
interface RecentBookingSearchDao : BaseDao<RecentBookingSearchModel> {

    companion object {
        private const val WHERE_CUSTOMER_ID_MATCHES_OR_NULL = "WHERE (customerId = :customerId OR customerId IS NULL)"
    }

    @Query(
            "SELECT * FROM RecentBookingSearchModel $WHERE_CUSTOMER_ID_MATCHES_OR_NULL" +
                    " ORDER BY modelUpdateTime DESC LIMIT $NUMBER_RECENT_BOOKING_SEARCHES_TO_DISPLAY"
    )
    fun recentBookingSearchFlow(customerId: String?): Flow<List<RecentBookingSearchModel>>

    @Query(
            "DELETE FROM RecentBookingSearchModel $WHERE_CUSTOMER_ID_MATCHES_OR_NULL AND " +
                    "modelUpdateTime = (SELECT modelUpdateTime FROM RecentBookingSearchModel " +
                    "$WHERE_CUSTOMER_ID_MATCHES_OR_NULL ORDER BY modelUpdateTime ASC LIMIT 1)"
    )
    fun deleteOldestEntry(customerId: String)

    @Query("UPDATE RecentBookingSearchModel SET startDate = null, endDate = null WHERE startDate < :currentDate")
    suspend fun resetExpiredEntries(currentDate: Long)

    @Query("SELECT COUNT(*) FROM RecentBookingSearchModel $WHERE_CUSTOMER_ID_MATCHES_OR_NULL")
    fun getCount(customerId: String): Int

    @Query("DELETE FROM RecentBookingSearchModel")
    suspend fun clearRecentBookingSearch()
}
