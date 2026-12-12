package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalyticsModel

/**
 * The confirmation information returned by the API when booking a trip.
 * Typically only [roomReservationMetadata] is filled out for a completed reservation,
 * and come back in the initial POST v3/trips or Modify Booking response.
 *
 * The fields prefixed with "old-" are used in the Modify Booking flow when summarizing
 * the difference between the user's new choices and existing reservation.
 *
 * @property oldTotalPoints total points to cover the previous reservation
 * @property oldTotalPrice total cash price to cover previous reservation including taxes & fees
 * @property oldRoomAddOns holds room addons for previous reservation
 * @property roomUpgradeAnalyticsModel holds analytics info for a successful room upgrade, when not null. It is initialized
 *                                     at the start of the room upgrade flow, so will be null for other trip modifications
 *                                     that are NOT room upgrade related.
 *
 * @property roomReservationMetadata sorted by ascending confirmationNumber - note NOT trip insurance, yes for NRPs
 * @property orderRevisionNumber new for DTT, null for eAPI - starts at 1 regardless of number of rooms booked - used for modify
 * @property orderId new for DTT, null for eAPI id associated with the order
 */
data class ReservationConfirmationModel(
    private val _roomReservationMetadata: List<RoomReservationMetadata>,
    val orderId: String?,
    val orderRevisionNumber: Int?,
    val oldStartDate: Long? = null,
    val oldEndDate: Long? = null,
    val oldNumberOfRooms: Int = 1,
    val oldNumberOfGuests: Int = 1,
    val oldIsTravelingWithPets: Boolean = false,
    val oldRoomDescription: String? = null,
    val oldRateDescription: String? = null,
    val oldRoomAddOns: List<RoomAddOn> = emptyList(),
    val oldNonRoomProducts: List<NonRoomProduct> = emptyList(),
    val oldTotalPoints: RatePointsPrice? = null,
    val oldTotalPrice: RatePrice? = null,
    val roomUpgradeAnalyticsModel: RoomUpgradeAnalyticsModel? = null
) {
    /**
     * Sorts the metadata by lowest to highest confirmation number.
     * The first one in this list is considered "primary" for Multi-Room Bookings (MRB).
     */
    val roomReservationMetadata: List<RoomReservationMetadata> =
        _roomReservationMetadata.sortedBy { it.confirmationNumber }

    /**
     * @return the primary confirmation number for the Order
     * Especially useful for multi-room bookings, where each room has a different confirmation
     * number in the back-end.
     */
    fun getPrimaryConfirmationNumber(): String? =
        roomReservationMetadata.firstOrNull()?.confirmationNumber

    /**
     * @return the primary migrated confirmation number for modify for the Order
     * This is the confirmation number that the domains need not the value shown to the user.
     * This should be used only for SRB Modify and Cancel for MRB cancel use the individual
     * values in roomReservationMetadata
     */
    fun getPrimaryMigratedConfirmationNumber(): String? =
        roomReservationMetadata.firstOrNull()?.migratedConfirmationNumber

    /**
     * @return the primary confirmation number for modify for the Order
     * This is the confirmation number that the domains need not the value shown to the user.
     * This should be used only for SRB Modify and Cancel for MRB cancel use the individual
     * values in roomReservationMetadata
     */
    fun getPrimaryConfirmationNumberForModify(): String? =
        roomReservationMetadata.firstOrNull()?.confirmationNumberForModifyCalls

    /**
     * @return List of Item IDs for this reservation. Each one corresponds to a different room (DTT MRB).
     * For eAPI this is a list of size 1 even if this is a multi-room reservation.
     */
    fun getItemIds(): List<String> = roomReservationMetadata.map { it.itemId }
}

/**
 * Used to hold onto data specific to individual sleepingRooms in a reservation.
 * Used for both Single-Room Bookings (SRB) and Multi-Room Bookings (MRB).
 *
 * @param confirmationNumber The confirmation information returned by the API when booking a trip.
 *  filled out for a completed reservation, and comes back in the initial POST v3/trips or Modify Booking response.
 * @param migratedConfirmationNumber The ACRS confirmation number for reservations migrated from MARSHA to ACRS
 *  [confirmationNumber] will always be the original this will be non null ONLY for reservations booked on
 *  MARSHA and migrated to ACRS.
 * @param itemId corresponds to UXL cartLineItemId (and is an identifier for each room in the booking)
 *  was previously itemIds - a list of room ids used for multi points room deduction requests
 *  for eapi this value will default to a list of "1" regardless of the number of rooms
 * @param reservationRevisionNumber starts at 1 - on a specific room
 * @param requestedBy an encrypted token used to authorize user when we make calls to OSD.
 */
data class RoomReservationMetadata(
        val confirmationNumber: String,
        val migratedConfirmationNumber: String?,
        val itemId: String,
        val reservationRevisionNumber: Int,
        val requestedBy: String? = null,
) {
    val confirmationNumberForModifyCalls = migratedConfirmationNumber ?: confirmationNumber
}
