package com.marriott.mrt.v10.core.persistence.daos.lookup

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Lookups.
 */
@Dao
interface LookupsDao : BaseDao<LookupModel> {
    /**
     * An observable Lookup if data is available
     *
     * @param lookupTypeIdList
     * filter the results with the given lookupTypes
     */
    @Query("SELECT * FROM LookupModel WHERE typeId IN (:lookupTypeIdList)")
    fun getLookupsFlow(lookupTypeIdList: List<String>): Flow<List<LookupModel>>

    @Query("SELECT * FROM LookupModel WHERE typeId = :lookupTypeId")
    fun getLookupFlow(lookupTypeId: String): Flow<LookupModel>

    @Query("SELECT * FROM LookupModel WHERE typeId = :lookupTypeId")
    suspend fun getLookup(lookupTypeId: String): LookupModel?
}
