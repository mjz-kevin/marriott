package com.marriott.mrt.v10.core.persistence.daos.group_reservations

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.group_reservations.RecentlyViewedGroupEventModel
import kotlinx.coroutines.flow.Flow

/**
 * DAO used to store and access recently viewed group event info.
 */
@Dao
interface RecentlyViewedGroupEventsDao : BaseDao<RecentlyViewedGroupEventModel> {

    @Query(
            "SELECT DISTINCT * FROM RecentlyViewedGroupEventModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "AND isExpired = 0 " +
                    "AND isActive = 1 " +
                    "ORDER BY modelUpdateTime DESC LIMIT 3"
    )
    fun recentlyViewedGroupEventFlow(customerId: String): Flow<List<RecentlyViewedGroupEventModel>>

    @Query(
            "DELETE FROM RecentlyViewedGroupEventModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "AND modelUpdateTime = (SELECT modelUpdateTime FROM RecentlyViewedGroupEventModel WHERE " +
                    "(customerId = :customerId OR customerId = \"\") ORDER BY modelUpdateTime ASC LIMIT 1)"
    )
    fun deleteOldestEntry(customerId: String)

    @Query("SELECT COUNT(*) FROM RecentlyViewedGroupEventModel WHERE customerId = :customerId OR customerId = \"\"")
    fun getCount(customerId: String): Int

    @Query(
        """
        DELETE FROM RecentlyViewedGroupEventModel 
        WHERE (customerId = :customerId OR customerId = "") 
        AND eventEndDate IS NOT NULL 
        AND date(eventEndDate/1000, 'unixepoch', 'localtime') <= date('now', 'localtime')
        """
    )
    fun deleteExpiredEvents(customerId: String): Int
}
