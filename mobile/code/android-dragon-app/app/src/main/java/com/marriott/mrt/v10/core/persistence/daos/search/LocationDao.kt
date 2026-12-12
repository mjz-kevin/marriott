package com.marriott.mrt.v10.core.persistence.daos.search

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access location path data
 */
@Dao
interface LocationDao : BaseDao<LocationModel> {

    @Query("SELECT * FROM LocationModel WHERE locationPrimaryKey = :placeId LIMIT 1")
    fun locationFlow(placeId: String): Flow<LocationModel?>

    @Query("DELETE FROM LocationModel")
    suspend fun clearRecentSearch()
}
