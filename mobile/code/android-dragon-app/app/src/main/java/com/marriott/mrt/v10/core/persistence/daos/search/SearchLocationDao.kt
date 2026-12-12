package com.marriott.mrt.v10.core.persistence.daos.search

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access location search path data
 */
@Dao
interface SearchLocationDao : BaseDao<SearchLocationsModel> {

    @Query("SELECT * FROM SearchLocationsModel WHERE queryText = :query LIMIT 1")
    fun searchLocationFlow(query: String): Flow<SearchLocationsModel?>
}
