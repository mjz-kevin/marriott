package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Ambassador PersonalInfo preference .
 */
@Dao
interface AmbassadorPersonalInfoPreferencesDao : BaseDao<AmbassadorPersonalInfoModel> {

    /**
     * Function to get Ambassador PersonalInfo Model for given customer ID
     */
    @Query("SELECT * FROM AmbassadorPersonalInfoModel WHERE customerId = :customerId")
    fun ambassadorPersonalInfoPreferencesFlow(customerId: String): Flow<AmbassadorPersonalInfoModel?>

    @Query("DELETE FROM AmbassadorPersonalInfoModel")
    suspend fun clearAll()
}
