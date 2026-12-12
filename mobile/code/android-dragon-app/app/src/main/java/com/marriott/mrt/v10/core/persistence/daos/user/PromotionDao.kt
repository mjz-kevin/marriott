package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access UserPromotions data.
 */
@Dao
interface PromotionDao : BaseDao<UserPromotionsModel> {

    @Query("SELECT * FROM UserPromotionsModel WHERE customerId = :customerId")
    fun promotionsFlow(customerId: String): Flow<UserPromotionsModel>

    @Query("SELECT * FROM UserPromotionsModel WHERE customerId = :customerId")
    suspend fun promotionsModel(customerId: String): UserPromotionsModel?

    @Query("DELETE FROM UserPromotionsModel")
    suspend fun clearAll()

    @Query("UPDATE UserPromotionsModel SET promotions = :promotions WHERE customerId = :customerId")
    suspend fun updatePromotionsModel(customerId: String, promotions: List<PromotionsModel>)
}
