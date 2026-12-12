package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.RedDotInfoInPrivacyCenterModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access User red dot data.
 */
@Dao
interface RedDotInfoInPrivacyCenterDao : BaseDao<RedDotInfoInPrivacyCenterModel> {

    @Query("SELECT * FROM RedDotInfoInPrivacyCenterModel")
    fun getAll(): Flow<List<RedDotInfoInPrivacyCenterModel>>

    @Query("SELECT * FROM RedDotInfoInPrivacyCenterModel WHERE customerId = :customerId")
    suspend fun getRedDotInfoInPrivacyCenter(customerId: String): RedDotInfoInPrivacyCenterModel?
}
