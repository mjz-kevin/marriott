package com.marriott.mrt.v10.core.persistence.models.booking

/**
 * Model used to hold analytics data for the modify booking flow.
 */
data class BookingAnalyticsModel(
        var creditCardStatus: String? = null,
        var stayType: String? = null,
        var loggingUrlStatus: String? = null,
)
