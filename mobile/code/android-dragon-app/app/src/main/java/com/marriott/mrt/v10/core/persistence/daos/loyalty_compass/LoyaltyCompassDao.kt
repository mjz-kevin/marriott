package com.marriott.mrt.v10.core.persistence.daos.loyalty_compass

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.loyalty_compass.LoyaltyCompassModel

@Dao
interface LoyaltyCompassDao : BaseDao<LoyaltyCompassModel> {
    @Query("SELECT * FROM LoyaltyCompassModel WHERE customerId = :customerId")
    fun getLoyaltyCompassItems(customerId: String): List<LoyaltyCompassModel>
}
