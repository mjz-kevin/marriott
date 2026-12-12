package com.marriott.mrt.v10.core.persistence.models.group_reservations

/**
 * Represents an external link (e.g. to a wedding registry) that can appear on the group reservation landing page.
 *
 * @param name - String to be displayed for the link
 * @param link - String describing the link URL
 */
data class GroupReservationEventLink(
        val name: String,
        val link: String
)
