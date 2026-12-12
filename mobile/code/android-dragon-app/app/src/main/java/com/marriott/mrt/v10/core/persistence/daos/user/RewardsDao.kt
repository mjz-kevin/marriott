package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardsDao : BaseDao<UserRewardsModel> {
    @Query("SELECT * FROM UserRewardsModel WHERE altCustomerId = :customerId")
    fun rewardsFlow(customerId: String): Flow<UserRewardsModel?>

    @Query("SELECT * FROM UserRewardsModel WHERE altCustomerId = :customerId")
    suspend fun rewards(customerId: String): UserRewardsModel?

    @Query("DELETE FROM UserRewardsModel")
    suspend fun clearAll()

    @Query(
            "UPDATE UserRewardsModel SET preferredEarnCurrencyDescription = :currencyDescription, preferredEarnCurrencyCode = :currencyCode WHERE altCustomerId = :customerId"
    )
    suspend fun updatePreferredEarnCurrency(customerId: String, currencyDescription: String, currencyCode: String)

    @Query("UPDATE UserRewardsModel SET partner = :partner  WHERE altCustomerId = :customerId")
    suspend fun updatePartner(customerId: String, partner: Partner)

}
