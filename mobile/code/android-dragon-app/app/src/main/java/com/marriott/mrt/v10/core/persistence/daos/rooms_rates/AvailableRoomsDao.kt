package com.marriott.mrt.v10.core.persistence.daos.rooms_rates

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access available rooms data.
 */
@Dao
interface AvailableRoomsDao : BaseDao<AvailableRoomsModel> {
    @Query("SELECT * FROM AvailableRoomsModel WHERE searchKey = :searchKey LIMIT 1")
    fun getRoomsFlow(searchKey: String): Flow<AvailableRoomsModel?>

    @Query("DELETE FROM AvailableRoomsModel")
    suspend fun clearRooms()
}
