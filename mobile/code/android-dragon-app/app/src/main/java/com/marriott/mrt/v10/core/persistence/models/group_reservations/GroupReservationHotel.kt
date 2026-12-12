package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Describes a property that's been set up for use with a group reservation.
 *
 *  @param propertyId - ID for the associated property
 *  @param propertyName - Hotel name
 *  @param groupCodes - Group codes for the associated property
 *  @param overriddenStartDate - An optional custom start date set for the eligibility of this property
 *  @param overriddenStartDate - An optional custom end date set for the eligibility of this property
 *  @param miniHotelDetails - Collection of individual rate information for this property
 */
data class GroupReservationHotel(
        val propertyId: String,
        val groupCodes: List<String>,
        private val overriddenStartDate: Long?,
        private val overriddenEndDate: Long?,
        val miniHotelDetails: List<GroupReservationMiniHotelInfo>
) {

    /**
     * Start date for booking availability for this property.
     */
    val availableStartDate: Long = overriddenStartDate ?: miniHotelDetails.first().rates.first().startDate

    /**
     * End date for booking availability for this property.
     */
    val availableEndDate: Long = overriddenEndDate ?: miniHotelDetails.first().rates.first().endDate

    /**
     * ID used for grouping [GroupReservationHotel]s by their available dates.
     */
    val availableDatesId: String = "$availableStartDate-$availableEndDate"
}
