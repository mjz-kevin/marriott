package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Ambassador Experience Look-up .
 */
@Dao
interface AmbassadorExperienceDao : BaseDao<AmbassadorExperienceModel> {

    /*function to get Ambassador Experience  model for given list */
    @Query("SELECT * FROM AmbassadorExperienceModel")
    fun getAmbassadorExperienceFlow(): Flow<List<AmbassadorExperienceModel>>

    /** Delete all the data */
    @Query("DELETE FROM AmbassadorExperienceModel")
    suspend fun clearAll()

}
