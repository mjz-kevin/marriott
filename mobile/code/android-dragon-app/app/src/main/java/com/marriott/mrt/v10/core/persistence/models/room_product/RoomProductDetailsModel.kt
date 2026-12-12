package com.marriott.mrt.v10.core.persistence.models.room_product

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Carry product description from the products call for a specific room user has selected
 */
@Entity
data class RoomProductDetailsModel(
        @PrimaryKey val productId: String,
        val roomDescriptionList: List<RoomFeature>
) : BaseModel(currentModelVersion = 1)

data class RoomFeature(
        val featureTitle: String,
        val featureDetailList: List<String>
)
