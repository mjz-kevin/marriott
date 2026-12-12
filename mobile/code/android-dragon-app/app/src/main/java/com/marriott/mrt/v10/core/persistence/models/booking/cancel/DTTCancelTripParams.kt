package com.marriott.mrt.v10.core.persistence.models.booking.cancel

/**
 * This data class contains all of the necessary data to perform a cancel request using the
 * new DTT UXL mutations
 *
 * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
 * @param checkInDate - date of check in
 * @param itemId - Encoded confirmation number.
 * @param firstName - first name of user
 * @param lastName - last name of user
 * @param emailAddress - User email address where cancellation confirmation email will be sent.
 * @param isMultiRoomBooking - whether the reservation is a multi-room redemption booking
 * @param tripIds - the list of tripIds in a multi-room booking
 * @param propertyId - id of the property of the reservation
 * @param orderId - id for the entire reservation/order
 * @param uxlMigrationStatusHeader - status header used for DTT
 * @param requestedBy who requested cancel trip
 */
data class DTTCancelTripParams(
    val confirmationNumber: String,
    val migratedTripIdByTripId: Map<String, String>,
    val checkInDate: String,
    val itemId: String,
    val firstName: String,
    val lastName: String,
    val emailAddress: String,
    val isMultiRoomBooking: Boolean,
    val isRedemption: Boolean,
    val tripIds: Set<String>,
    val propertyId: String,
    val orderId: String,
    val uxlMigrationStatusHeader: String?,
    val requestedBy: String?
)
