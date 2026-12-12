package com.marriott.mrt.v10.core.persistence.daos.room_details

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao for room type details for various property codes and room types
 */
@Dao
interface RoomTypeDetailsDao : BaseDao<RoomTypeDetailsModel> {

    @Query("SELECT * FROM RoomTypeDetailsModel WHERE propertyCode = :propertyCode and roomType = :roomTypeId LIMIT 1")
    fun getRoomTypeDetails(propertyCode: String, roomTypeId: String): Flow<RoomTypeDetailsModel?>
}
