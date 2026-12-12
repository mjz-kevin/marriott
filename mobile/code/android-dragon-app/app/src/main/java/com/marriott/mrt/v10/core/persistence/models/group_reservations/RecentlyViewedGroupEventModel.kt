package com.marriott.mrt.v10.core.persistence.models.group_reservations

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model used to save information required to display recently viewed group events.
 */
@Entity(primaryKeys = ["eventId", "customerId"])
data class RecentlyViewedGroupEventModel(
        val eventId: String,
        val customerId: String,
        val eventType: String,
        val name: String,
        val eventEndDate: Long?,
        val imageUrl: String?,
        val isActive: Boolean,
        val isExpired: Boolean
) : BaseModel(currentModelVersion = 1)
