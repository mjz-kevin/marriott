package com.marriott.mrt.v10.core.persistence.models.rooms_rates

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel

/**
 * Data Class to hold property rooms for a search session.
 */
@Entity
data class AvailableRoomsModel(
        @PrimaryKey val searchKey: String,
        val rooms: List<RoomProductModel>,
        val uxlMigrationStatusHeader: String? = null,
) : BaseModel(currentModelVersion = 2)
