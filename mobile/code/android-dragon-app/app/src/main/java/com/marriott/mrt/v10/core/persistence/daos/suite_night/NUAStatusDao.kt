package com.marriott.mrt.v10.core.persistence.daos.suite_night

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import kotlinx.coroutines.flow.Flow

@Dao
interface NUAStatusDao : BaseDao<NUATripStatusModel> {

    @Query("SELECT * FROM NUATripStatusModel WHERE tripId = :tripId")
    fun nuaTripStatusFlow(tripId: String): Flow<NUATripStatusModel?>

    @Query("SELECT * FROM NUATripStatusModel WHERE tripId = :tripId")
    suspend fun getNuaTripStatus(tripId: String): NUATripStatusModel?

}
