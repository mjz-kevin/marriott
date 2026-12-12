package com.marriott.mrt.v10.core.persistence.daos.search

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.search.RecentViewedModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_THIRTY_DAYS
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access recently viewed properties.
 */
@Dao
interface RecentViewedDao : BaseDao<RecentViewedModel> {

    companion object {
        val RECENTLY_VIEWED_MIN_TIME
            get() = System.currentTimeMillis() - 1000 * CACHE_EXP_THIRTY_DAYS
    }

    @Query(
            "SELECT DISTINCT propertyCode FROM RecentViewedModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "ORDER BY modelUpdateTime DESC LIMIT 5"
    )
    fun recentViewedFlow(customerId: String): Flow<List<String>>

    @Query(
            "SELECT DISTINCT propertyCode FROM RecentViewedModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "AND modelUpdateTime > :minRecentlyViewed ORDER BY modelUpdateTime DESC"
    )
    fun getPropertiesViewedWithin30Days(
            customerId: String,
            minRecentlyViewed: Long = RECENTLY_VIEWED_MIN_TIME
    ): Flow<List<String>>

    @Query(
            "UPDATE RecentViewedModel SET modelUpdateTime = :lastViewedTime " +
                    "WHERE propertyCode = :propertyCode AND customerId = :customerId"
    )
    suspend fun updateLastViewedTime(propertyCode: String, customerId: String, lastViewedTime: Long)

    @Query(
            "DELETE FROM RecentViewedModel WHERE (customerId = :customerId OR customerId = \"\") " +
                    "AND modelUpdateTime = (SELECT modelUpdateTime FROM RecentViewedModel WHERE " +
                    "(customerId = :customerId OR customerId = \"\") ORDER BY modelUpdateTime ASC LIMIT 1)"
    )
    fun deleteOldestEntry(customerId: String)

    @Query("SELECT COUNT(*) FROM RecentViewedModel WHERE customerId = :customerId OR customerId = \"\"")
    fun getCount(customerId: String): Int

    @Query("DELETE FROM RecentViewedModel")
    suspend fun clearRecentViewed()
}
