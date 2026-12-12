package com.marriott.mrt.v10.model.property

/**
 * Data class to hold operation schedule for Ancillary Experiences like Dining Hours, Lounge Hours, Breakfast Hours etc
 */
data class OperationSchedule(
    val scheduleType: String,
    val operatingHours: List<OperatingHours>
)
