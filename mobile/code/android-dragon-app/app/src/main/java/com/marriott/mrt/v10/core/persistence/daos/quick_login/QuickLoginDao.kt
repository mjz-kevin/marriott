package com.marriott.mrt.v10.core.persistence.daos.quick_login

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.quick_login.QuickLoginCredentialModel
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickLoginDao : BaseDao<QuickLoginCredentialModel> {

    @Query("SELECT * FROM QuickLoginCredentialModel")
    fun quickLoginCredentials(): Flow<List<QuickLoginCredentialModel>>

    @Query("DELETE FROM QuickLoginCredentialModel")
    suspend fun deleteAllQuickLoginCredentials()
}
