package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Details for an individual rate for a property for a group reservation.
 *
 *  @param currency - The currency associated with this rate
 *  @param amount - The amount of this rate
 *  @param decimal - Associated decimal for this rate
 */
data class GroupReservationRateAmount(
        val currency: String,
        val amount: Double,
        val decimal: Int
)
