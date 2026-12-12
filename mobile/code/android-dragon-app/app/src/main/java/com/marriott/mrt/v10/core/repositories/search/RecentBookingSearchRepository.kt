package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.search.RecentBookingSearchDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.persistence.models.search.toRecentBookingSearchModel
import com.marriott.mrt.v10.core.util.DateUtils.getTodayCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors and modifiers for Recent Booking Searches.
 *
 * https://confluence.marriott.com/display/DBU4/Recent+Searches+Enhancement
 */
@Singleton
class RecentBookingSearchRepository @Inject constructor(
        private val authManager: AuthManager,
        private val recentBookingSearchDao: RecentBookingSearchDao
) {

    companion object {
        const val NUMBER_RECENT_BOOKING_SEARCHES_TO_DISPLAY = 5
        private const val MAX_RECENT_BOOKING_SEARCHES_TO_SAVE = 10
    }

    /**
     * Observe the Recent Booking Search model data.
     * Entries are retrieved considering the latest entry at the top.
     */
    suspend fun getRecentBookingSearchesFlow(): Flow<List<RecentBookingSearchModel>> = withContext(Dispatchers.IO) {
        authManager.customerIdFlow.flatMapLatest { customerId ->
            recentBookingSearchDao.resetExpiredEntries(getTodayCalendar().timeInMillis)
            recentBookingSearchDao.recentBookingSearchFlow(customerId)
        }
    }

    /**
     * Updates the existing Recent Booking Search entry, if present.
     * If not already there, then will insert a new entry.
     *
     * Recent searches can have only a maximum of 10 entries.
     * If an entry that already exists comes again, then we will just update the timestamp
     * so it is the most recently interacted with.
     */
    suspend fun updateRecentBookingSearchEntry(booking: BookingModel, shouldSaveRateNames: Boolean = true): RecentBookingSearchModel? =
            withContext(Dispatchers.IO) {
                booking.search.toRecentBookingSearchModel(authManager.customerId, shouldSaveRateNames)?.addDefaultModelData()?.apply {
                    val recentListSize = recentBookingSearchDao.getCount(authManager.customerIdOrEmpty)
                    if (recentListSize > 0) {
                        val isRowUpdated = recentBookingSearchDao.update(this) > 0

                        if (!isRowUpdated) { // this recent search entry didn't exist, create new one

                            if (recentListSize >= MAX_RECENT_BOOKING_SEARCHES_TO_SAVE) {
                                // delete if we have too many saved
                                recentBookingSearchDao.deleteOldestEntry(authManager.customerIdOrEmpty)
                            }
                            recentBookingSearchDao.insert(this)
                        }
                    } else {
                        recentBookingSearchDao.insert(this)
                    }
                }
            }

    suspend fun deleteRecentBookingSearchEntry(recentSearchModel: RecentBookingSearchModel) =
            withContext(Dispatchers.IO) {
                recentBookingSearchDao.delete(recentSearchModel)
            }

    suspend fun clearRecentBookingSearch() =
            withContext(Dispatchers.IO) {
                recentBookingSearchDao.clearRecentBookingSearch()
            }
}
