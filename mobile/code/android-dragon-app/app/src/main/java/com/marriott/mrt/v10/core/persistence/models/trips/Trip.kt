package com.marriott.mrt.v10.core.persistence.models.trips

import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils

/**
 * Data class to hold info about a trip.
 *
 * @property orderId the id for the order
 * @property itemId the line item ID for this trip.
 * @property confirmationNumber the confirmation number for this trip.
 * @property propertyCode the property code for this trip.
 * @param startDate the start date of the trip.
 * @param endDate the end date of the trip.
 * @param cancellationNumber the cancellation number for this trip.
 */
data class Trip(
        val orderId: String = "",
        val confirmationNumber: String,
        val itemId: String,
        val propertyCode: String,
        val startDate: String,
        val endDate: String,
        val cancellationNumber: String? = null
)

/**
 * Determines if [this] trip is in-stay. A trip is in-stay when the current time is between
 * the trip's start date and end date (inclusive).
 *
 * @param dateResolver the date resolver.
 * @return true, if trip is in-stay, otherwise false.
 */
fun Trip.isInStay(dateResolver: MRTDateResolver): Boolean = TripUtils.isInStay(
        startDate = startDate,
        endDate = endDate,
        dateResolver = dateResolver
)
