package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access user saved Ambassador Experience .
 */
@Dao
interface AmbassadorUserSelectedExperienceDao : BaseDao<AmbassadorUserSelectedExperience> {

    /*function to get Ambassador Experience  model for given list*/
    @Query("SELECT * FROM AmbassadorUserSelectedExperience")
    fun getAmbassadorExperienceFlow(): Flow<List<AmbassadorUserSelectedExperience>>

    /** Delete all the data */
    @Query("DELETE FROM AmbassadorUserSelectedExperience")
    suspend fun clearAll()

}
