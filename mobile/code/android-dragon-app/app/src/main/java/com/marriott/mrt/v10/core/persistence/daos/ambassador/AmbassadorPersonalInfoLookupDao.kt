package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Ambassador PersonalInfo lookup .
 */
@Dao
interface AmbassadorPersonalInfoLookupDao : BaseDao<AmbassadorPersonalInfoLookUpsModel> {

    /**
     * This function to get gpc lookup model for given label
     */
    @Query("SELECT * FROM AmbassadorPersonalInfoLookUpsModel WHERE label IN (:label)")
    fun getAmbassadorPersonalInfoLookupsFlow(label: String): Flow<AmbassadorPersonalInfoLookUpsModel?>

    @Query("DELETE FROM AmbassadorPersonalInfoLookUpsModel")
    suspend fun clearAll()
}
