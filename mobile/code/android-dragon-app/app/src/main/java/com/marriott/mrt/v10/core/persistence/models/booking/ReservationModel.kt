package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.reservation.hasPetAddOn
import com.marriott.mrt.v10.core.persistence.models.reservation.hasPetNRP
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.paymentmethods.DTT_TEMPORARY_PAYMENT_METHOD_ID
import com.marriott.mrt.v10.core.repositories.paymentmethods.TEMPORARY_PAYMENT_METHOD_ID
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.features.booking.common.RoomPreferences

/**
 * Model used to gather reservation data as the user navigates along the booking path.
 *
 * @param temporaryGuestInfo [TemporaryGuestInfo] contains data related to guest
 * @param appliedCertificates [FreeNightAwardModel] contains data related to free night awards
 * @param roomAddOns [RoomAddOn] contains data related to addons available on selected property.
 * @param nonRoomProducts [NonRoomProduct] only available for ACRS properties. Marsha and ERS properties will only
 * have add-ons available.
 * @param accertifyTransactionId accertify transaction id AKA `paymentTrackingId`
 * @param inAuthTransactionId in auth tracking id AKA `deviceTrackingToken`
 *
 */
data class ReservationModel(
        val temporaryGuestInfo: TemporaryGuestInfo? = null,
        val confirmation: ReservationConfirmationModel? = null,
        val finalCart: CartModel? = null,
        val guestsId: String? = null,
        val cartLastExtendedTimeStamp: Long = 0,
        val appliedCertificates: List<FreeNightAwardModel> = emptyList(),
        val roomAddOns: List<RoomAddOn> = emptyList(),
        val nonRoomProducts: List<NonRoomProduct> = emptyList(),
        val housekeeping: HousekeepingSelectionModel? = null,
        val accertifyTransactionId: String? = null,
        val inAuthTransactionId: String? = null,
        val paymentMethodId: String? = null
) {

    /**
     * @return true if the user is booking with pets (has at least one pet add-on for any room
     * or has at least one Pet NonRoomProduct)
     */
    fun isBookingWithPets(): Boolean = roomAddOns.hasPetAddOn() || nonRoomProducts.hasPetNRP()

    /**
     * @return true if this [BookingModel] represents an existing reservation
     */
    fun isExistingReservation(): Boolean = confirmation != null

    /**
     * @return true if the selected payment method is a temporary payment method (not saved to user profile)
     */
    fun isUsingTemporaryPaymentMethod() =
            paymentMethodId == TEMPORARY_PAYMENT_METHOD_ID || paymentMethodId == DTT_TEMPORARY_PAYMENT_METHOD_ID

    /**
     * Resets [guestsId] as it is specific to the combination of the number of guests,
     * child ages, and guest contact information.
     */
    fun resetGuestsId() = copy(guestsId = null)

    /**
     * Resets add-ons attributes [roomAddOns], [nonRoomProducts], and [housekeeping].
     */
    fun resetAddOns() =
            copy(roomAddOns = emptyList(), housekeeping = null, nonRoomProducts = emptyList())

    /**
     * Resets related attributes to the cart.
     */
    fun resetCart(): ReservationModel {
        return copy(
            appliedCertificates = emptyList()
        )
    }

    /**
     * Resets both [accertifyTransactionId] and [inAuthTransactionId] needed for Accertify's Fraud / Risk check.
     * These IDs are specific to the combination of start date and property (Marsha) code
     * and must be regenerated whenever the selected property ID or start date changes.
     */
    fun resetAccertifyIDs() = copy(accertifyTransactionId = null, inAuthTransactionId = null)

    /**
     * Reset confirmation model to prevent showing stale conformation + cart data from another reservation.
     *
     * ex. in modify booking flow and user decides to select a different property from
     * their wishlist and go back to RLM
     */
    fun resetConfirmationModel() = copy(confirmation = null, finalCart = null)
}

/**
 * In a modify booking flow, auto-adds the add-ons from the existing reservation.
 */
fun ReservationModel.prefillAddOnsFromExistingReservation(
        availableAddOns: List<RoomAddOn>,
        numberOfRooms: Int
): ReservationModel {
    val addOnsToPrefill = availableAddOns.filter { addOn ->
        this.confirmation?.oldRoomAddOns?.firstOrNull { it.id == addOn.id } != null
    }
    return this.copy(
            roomAddOns = mutableListOf<RoomAddOn>().apply {
                for (i in 1..numberOfRooms) {
                    this.addAll(addOnsToPrefill.map { it.copy(ordinal = i.toString()) })
                }
            }
    )
}

/**
 * Auto-add the add-ons saved to the user's preferences that are available for this product / room type.
 */
fun ReservationModel.prefillAddOnsFromUserPreferences(
        availableAddOns: List<RoomAddOn>,
        numberOfRooms: Int,
        userPref: List<UserPreferenceModel>,
        uxlMigrationStatusHeader: String?
): ReservationModel {
    val isACRS = uxlMigrationStatusHeader?.let {
        DTTUtils.isPropertyACRS(it)
    }.getOrDefault()

    val addOnsToPrefill = if (isACRS) {
        // Filters saved user preferences and keeps only SRCs that apply to ACRS properties
        val filteredUserPrefs = userPref.mapNotNull { pref ->
            RoomPreferences.byId(pref.id)
        }

        availableAddOns.filter { addOn ->
            filteredUserPrefs.firstOrNull {
                it.requestCode == addOn.id || it.dttRequestCode == addOn.id
            } != null
        }
    } else {
        availableAddOns.filter { addOn ->
            userPref.firstOrNull { it.id == addOn.id } != null
        }
    }

    return this.copy(
            roomAddOns = mutableListOf<RoomAddOn>().apply {
                for (i in 1..numberOfRooms) {
                    this.addAll(addOnsToPrefill.map { it.copy(ordinal = i.toString()) })
                }
            }
    )
}

/**
 * Auto-add pet-friendly room add-on IF
 * (1) the pet add-on is available
 * (2) the user is searching with pets
 * (3) it's not already there
 */
fun ReservationModel.prefillPetFriendlyAddOn(
        availableAddOns: List<RoomAddOn>,
        isSearchingWithPets: Boolean,
        numberOfRooms: Int,
): ReservationModel {
    val petAddOn = availableAddOns.firstOrNull { it.id == RoomPreferences.PETS_IN_ROOM.requestCode }
    if (petAddOn != null && isSearchingWithPets && !this.isBookingWithPets()) {
        return this.copy(
                roomAddOns = this.roomAddOns.toMutableList().apply {
                    // add pet add on for all rooms
                    for (i in 1..numberOfRooms) {
                        this.add(petAddOn.copy(ordinal = i.toString()))
                    }
                }
        )
    }
    return this@prefillPetFriendlyAddOn
}
