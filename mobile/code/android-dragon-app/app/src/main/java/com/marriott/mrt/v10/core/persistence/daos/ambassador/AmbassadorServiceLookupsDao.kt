package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access GPC Lookups.
 */
@Dao
interface AmbassadorServiceLookupsDao : BaseDao<AmbassadorServiceLookUpsModel> {

    /**
     * This function to get gpc lookup model for given label
     */
    @Query("SELECT * FROM AmbassadorServiceLookUpsModel WHERE label IN (:label)")
    fun getAmbassadorServiceLookupsFlow(label: String): Flow<AmbassadorServiceLookUpsModel?>

    /** Delete all the data */
    @Query("DELETE FROM AmbassadorServiceLookUpsModel")
    suspend fun clearAll()

}
