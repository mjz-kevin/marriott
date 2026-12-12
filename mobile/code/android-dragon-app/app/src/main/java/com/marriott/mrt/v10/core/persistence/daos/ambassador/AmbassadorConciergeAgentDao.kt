package com.marriott.mrt.v10.core.persistence.daos.ambassador

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorConciergeAgentModel
import kotlinx.coroutines.flow.Flow

@Dao
interface AmbassadorConciergeAgentDao : BaseDao<AmbassadorConciergeAgentModel> {
    /**
     * Function to get Ambassador Concierge Agent Model for given customer ID
     */
    @Query("SELECT * FROM AmbassadorConciergeAgentModel WHERE customerId = :customerId")
    fun ambassadorConciergeAgentModelFlow(customerId: String): Flow<AmbassadorConciergeAgentModel?>

    @Query("DELETE FROM AmbassadorConciergeAgentModel")
    suspend fun clearAll()
}
