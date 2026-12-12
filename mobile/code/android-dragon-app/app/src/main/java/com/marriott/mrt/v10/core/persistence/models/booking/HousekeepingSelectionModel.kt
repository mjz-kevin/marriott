package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.v10.model.property.HousekeepingType

/**
 * Data model to hold the user's Housekeeping Selections within the Booking flow.
 */
data class HousekeepingSelectionModel(
        val type: HousekeepingType,
        val selections: List<Boolean>
)
