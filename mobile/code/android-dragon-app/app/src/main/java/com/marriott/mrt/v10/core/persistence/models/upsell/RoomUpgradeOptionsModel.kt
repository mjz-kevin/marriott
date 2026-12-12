package com.marriott.mrt.v10.core.persistence.models.upsell

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * DB model to store available RoomUpgradeOptions for a given trip
 */
@Entity
data class RoomUpgradeOptionsModel(
    @PrimaryKey
    val tripId: String,
    val roomUpgradeOptions: List<RoomUpgradeModel>
) : BaseModel(currentModelVersion = 1)
