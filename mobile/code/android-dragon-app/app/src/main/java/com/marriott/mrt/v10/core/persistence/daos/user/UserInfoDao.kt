package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access User data.
 */
@Dao
interface UserInfoDao : BaseDao<UserInfoModel> {
    @Query("SELECT * FROM UserInfoModel WHERE customerId = :customerId")
    fun userInfoFlow(customerId: String): Flow<UserInfoModel?>

    @Query("SELECT * FROM UserInfoModel WHERE customerId = :customerId")
    suspend fun userInfo(customerId: String): UserInfoModel?

    @Query("UPDATE UserInfoModel SET preferredLanguageCode = :code WHERE customerId = :customerId")
    suspend fun updatePreferredLanguageCode(customerId: String, code: String)

    @Query("UPDATE UserInfoModel SET mfaOptIn = :mfaOptIn WHERE customerId = :customerId")
    suspend fun updateAuthPreference(customerId: String, mfaOptIn: Boolean)

    /** Delete all the data */
    @Query("DELETE FROM UserInfoModel")
    suspend fun clearAll()
}
