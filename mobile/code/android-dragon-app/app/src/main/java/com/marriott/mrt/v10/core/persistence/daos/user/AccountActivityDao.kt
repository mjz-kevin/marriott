package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountActivityDao : BaseDao<UserAccountActivityModel> {
    @Query("SELECT * FROM UserAccountActivityModel WHERE customerId = :customerId")
    fun accountActivityFlow(customerId: String): Flow<UserAccountActivityModel?>

    @Query("SELECT * FROM UserAccountActivityModel WHERE customerId = :customerId")
    suspend fun accountActivity(customerId: String): UserAccountActivityModel?

    @Query("DELETE FROM UserAccountActivityModel")
    suspend fun clearAll()
}
