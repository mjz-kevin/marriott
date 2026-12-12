package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Represents an image associated with a group reservation.
 *
 * @param name - Name for the image
 * @param link - URL from which to load the image
 */
data class GroupReservationEventImage(
        val name: String,
        val link: String
)
