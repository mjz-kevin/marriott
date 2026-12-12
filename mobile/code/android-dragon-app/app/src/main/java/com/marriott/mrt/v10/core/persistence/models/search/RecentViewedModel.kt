package com.marriott.mrt.v10.core.persistence.models.search

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model used to save the recently viewed properties and the timestamp of their last viewing.
 */
@Entity(primaryKeys = ["propertyCode", "customerId"])
data class RecentViewedModel(
        val propertyCode: String,
        val customerId: String
) : BaseModel(currentModelVersion = 1)
