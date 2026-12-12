package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Holds rate information for a property associated with a group reservation.
 *
 *  @param amounts - Individual rate amounts for this room
 *  @param groupCode - The group code for this rate
 *  @param startDate - The default start date for booking eligibility
 *  @param endDate - The default end date for booking eligibility
 */
data class GroupReservationRate(
        val amounts: List<GroupReservationRateAmount>,
        val groupCode: String,
        val startDate: Long,
        val endDate: Long
)
