package com.marriott.mrt.v10.core.persistence.daos.kill_switch

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import kotlinx.coroutines.flow.Flow

@Dao
interface KillSwitchDao : BaseDao<KillSwitchModel> {

    @Query("SELECT * FROM KillSwitchModel")
    fun killSwitchFlow(): Flow<KillSwitchModel?>

    @Query("SELECT * FROM KillSwitchModel")
    suspend fun killSwitch(): KillSwitchModel?
}
