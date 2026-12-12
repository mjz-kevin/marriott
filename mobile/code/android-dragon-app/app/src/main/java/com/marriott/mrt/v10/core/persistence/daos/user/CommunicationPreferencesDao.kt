package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunicationPreferencesDao : BaseDao<UserCommunicationPreferencesModel> {
    @Query("SELECT * FROM UserCommunicationPreferencesModel WHERE customerId = :customerId")
    fun communicationPreferencesFlow(customerId: String): Flow<UserCommunicationPreferencesModel?>

    @Query("SELECT * FROM UserCommunicationPreferencesModel WHERE customerId = :customerId")
    suspend fun communicationPreferences(customerId: String): UserCommunicationPreferencesModel?

    @Query("DELETE FROM UserCommunicationPreferencesModel")
    suspend fun clearAll()
}
