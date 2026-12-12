package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationshipInformationModel
import kotlinx.coroutines.flow.Flow

@Dao
interface UserRelationshipDao : BaseDao<UserRelationshipInformationModel> {
    /**
     * Local data base for UserRelationshipInformationModel
     *
     * @param customerId The user's cid from authManager
     * @return flow of the user relationship model that is tied to the user's customerId
     */
    @Query("SELECT * FROM UserRelationshipInformationModel WHERE customerId = :customerId")
    fun userRelationshipInformationFlow(customerId: String): Flow<UserRelationshipInformationModel?>

    @Query("DELETE FROM UserRelationshipInformationModel")
    suspend fun clearAll()
}
