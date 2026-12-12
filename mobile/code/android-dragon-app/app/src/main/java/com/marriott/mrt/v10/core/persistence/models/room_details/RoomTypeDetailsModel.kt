package com.marriott.mrt.v10.core.persistence.models.room_details

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature

/**
 * Data Model for loading Room Details by Property code and Room type.
 */
@Entity(primaryKeys = ["propertyCode", "roomType"])
data class RoomTypeDetailsModel(
        val propertyCode: String,
        val roomType: String,
        val name: String?,
        val description: String?,
        val roomDescriptionList: List<RoomFeature>
) : BaseModel(currentModelVersion = 1) {

    /**
     * Utility to return back a combo of description and name for room info display.
     */
    fun getRoomDescription(): String = if (description.isNullOrBlank()) name.orEmpty() else "$name, $description"
}
