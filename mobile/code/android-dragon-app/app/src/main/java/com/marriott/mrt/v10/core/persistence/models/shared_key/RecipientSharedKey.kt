package com.marriott.mrt.v10.core.persistence.models.shared_key

/**
 * Holds basic information on a recipient shared key.
 *
 * @param sharedKeyToken the shared key token
 * @param tripId the confirmation number associated to the shared token
 * @param itemId the item id
 * @param propertyCode the marsha code where the key is valid
 * @param startDate the start date of the primary reservation
 * @param endDate the end date of the primary reservation
 */
data class RecipientSharedKey(
        val sharedKeyToken: String,
        val tripId: String,
        val itemId: String,
        val propertyCode: String,
        val startDate: String,
        val endDate: String
)
