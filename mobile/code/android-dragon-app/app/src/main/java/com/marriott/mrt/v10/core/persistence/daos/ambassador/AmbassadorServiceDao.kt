package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Ambassador Service path data of [AmbassadorServiceModel]
 */
@Dao
interface AmbassadorServiceDao : BaseDao<AmbassadorServiceModel> {
    /**
     * Function to get Ambassador Service Model for given customer ID
     */
    @Query("SELECT * FROM AmbassadorServiceModel WHERE customerId = :customerId")
    fun ambassadorServiceFlow(customerId: String): Flow<AmbassadorServiceModel?>

    /** Delete all the data */
    @Query("DELETE FROM AmbassadorServiceModel")
    suspend fun clearAll()
}
