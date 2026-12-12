package com.marriott.mrt.v10.core.persistence.daos.flexible_lineup

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import kotlinx.coroutines.flow.Flow

/**
 * Class to manage the Flexible Lineup in the Room DB
 */
@Dao
interface FlexibleLineupDao : BaseDao<FlexibleLineupModel> {
    /**
     * Get the Flexible Lineup from the DB
     */
    @Query("Select * from FlexibleLineupModel WHERE customerId = :customerId")
    fun getFlexibleLineup(customerId: String): Flow<FlexibleLineupModel>
}
