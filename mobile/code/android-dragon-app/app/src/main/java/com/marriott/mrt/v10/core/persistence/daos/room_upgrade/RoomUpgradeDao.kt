package com.marriott.mrt.v10.core.persistence.daos.room_upgrade

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomUpgradeDao : BaseDao<RoomUpgradeOptionsModel> {

    @Query("SELECT * FROM RoomUpgradeOptionsModel WHERE tripId = :tripId")
    fun getRoomUpgradeOptions(tripId: String): Flow<RoomUpgradeOptionsModel>

    @Query("DELETE FROM RoomUpgradeOptionsModel WHERE tripId = :tripId")
    suspend fun deleteRoomUpgradeOptions(tripId: String)

    @Query("DELETE FROM RoomUpgradeOptionsModel")
    suspend fun clearRoomUpgradeOptions()
}
