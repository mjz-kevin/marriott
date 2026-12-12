package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserTempPreferencesModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access User data.
 */
@Dao
interface UserTempPreferencesDao : BaseDao<UserTempPreferencesModel> {

    @Query("SELECT * FROM UserTempPreferencesModel WHERE customerId = :customerId")
    fun userTempPreferencesInfo(customerId: String): UserTempPreferencesModel?

    @Query("SELECT * FROM UserTempPreferencesModel WHERE customerId = :customerId")
    fun userTempPreferencesInfoFlow(customerId: String): Flow<UserTempPreferencesModel?>

    /**
     * Delete all the data
     */
    @Query("DELETE FROM UserTempPreferencesModel")
    suspend fun clearAll()
}
