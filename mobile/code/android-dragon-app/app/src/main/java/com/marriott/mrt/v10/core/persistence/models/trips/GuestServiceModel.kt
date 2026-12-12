package com.marriott.mrt.v10.core.persistence.models.trips

/**
 * Data class to hold a guest service request.
 *
 * @param id the identifier for this request.
 * @param description the description of this request, e.g. "bath towel".
 * @param guestVisible whether this request is visible to guest.
 * @param categoryCode the category code for this request.
 * @param categoryDescription the category description for this request.
 * @param dueDateAllowed whether this request allows due/fulfill by date.
 * @param commentRequired whether a comment is required for this request.
 * @param minCount the minimum allowed quantity for this request.
 * @param maxCount the maximum allowed quantity for this request.
 */
data class GuestServiceModel(
        val id: String,
        val description: String,
        val guestVisible: Boolean,
        val categoryCode: String,
        val categoryDescription: String,
        val dueDateAllowed: Boolean,
        val commentRequired: Boolean,
        val minCount: Int,
        val maxCount: Int
)
