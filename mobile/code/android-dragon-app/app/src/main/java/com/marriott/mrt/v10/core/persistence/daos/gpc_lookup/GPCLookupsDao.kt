package com.marriott.mrt.v10.core.persistence.daos.gpc_lookup

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access GPC Lookups.
 */
@Dao
interface GPCLookupsDao : BaseDao<GPCLookupsModel> {

    /**
     * Returns the GPC lookups from the dao.
     *
     * @return the GPC lookups from cache
     */
    @Query("SELECT * FROM GPCLookupsModel")
    fun getGPCLookupsFlow(): Flow<List<GPCLookupsModel>>
}
