package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Describes rates & other details associated with a property for a group reservation.
 *
 *  @param bookByDate - Date indicating by when this property should be booked
 *  @param isHousingProtected - Flag for protected housing
 *  @param rates - Rate information for this property
 */
data class GroupReservationMiniHotelInfo(
        val bookByDate: Long,
        val isHousingProtected: Boolean,
        val rates: List<GroupReservationRate>
)
