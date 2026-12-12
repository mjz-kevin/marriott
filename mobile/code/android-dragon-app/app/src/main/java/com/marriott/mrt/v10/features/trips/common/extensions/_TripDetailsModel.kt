package com.marriott.mrt.v10.features.trips.common.extensions

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.isMultiRoomReservation
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isInStayExcludingStartDate
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel

//This is the booking source id for SMB (Spotnana) reservations
private const val SMB_CREATOR_CHANNEL_ID: String = "WWWSP"

// Creator ID for Marriott Bonvoy WeChat mini-program (WMP) reservations
private const val WMP_CREATOR_ID: String = "WWWDS"

/**
 * Determines if trip is eligible for Modification
 * We show Modify option for Vistana Reservations by default and open the dialer on click.
 * We are excluding start date as same day reservations can be modifiable.
 * @return returns true if the trip is modifiable
 */
fun TripDetailsModel.isTripModifiable(
        startDate: String,
        endDate: String,
        dateResolver: MRTDateResolver
): Boolean = isVistana ||
        (
                isModifiable && !isMultiRoomReservation() &&
                        !isFliggyOrWmpReservation() && !isRedemption && !isOTA &&
                        !isCheckoutEligibleOrLater() && !isSMBReservation() &&
                        !isInStayExcludingStartDate(startDate, endDate, dateResolver)
                )

/**
 * Determines if trip was made from a group reservation/event
 * @return returns true if the trip is a group reservation/event
 * @see [TripDetailsModel.miniHotelCode]
 */
fun TripDetailsModel.isGroupReservation(): Boolean = reservationType == ReservationType.GROUP ||
        !miniHotelCode.isNullOrBlank()

/**
 * Determines if a trip's rate is suppressed
 */
fun TripDetailsModel.isRateSuppressed(): Boolean = isFliggyReservation || isOTA ||
        !(isRedemption || productDetails.all { it.rateSegment.isGuestViewable == true })

/**
 * Returns false if signed-out user and redemption booking
 * Returns true, if the given trip is cancellable.
 * We show cancel option for Vistana reservations by default
 */
fun TripDetailsModel.isTripCancellable(isSignedIn: Boolean): Boolean =
        !(!isSignedIn && isRedemption) &&
                (isCancellable && !isFliggyOrWmpReservation() && !isOTA && !isSMBReservation()) ||
                isVistana

/**
 * Determines if trip is a SMB Reservation based on creatorChannelId - WWWSP
 * Note :- Checking for creatorId as well for now as creatorChannelId is returned as null
 * @return returns true if the trip is a SMB Reservation
 */
fun TripDetailsModel.isSMBReservation(): Boolean = SMB_CREATOR_CHANNEL_ID.equals(
        creatorChannelId, true
) || SMB_CREATOR_CHANNEL_ID.equals(creatorId, true)

/**
 * Determines if trip is a WeChat mini-program (WMP) reservation based on creatorId WWWDS.
 * Checking creatorChannelId as well in case creatorId is returned as null.
 */
fun TripDetailsModel.isWmpReservation() =
    WMP_CREATOR_ID.equals(creatorId, true) ||
        WMP_CREATOR_ID.equals(creatorChannelId, true)

/**
 * Determines if trip is a Fliggy or WMP reservation that cannot be managed in-app.
 */
fun TripDetailsModel.isFliggyOrWmpReservation() = isFliggyReservation || isWmpReservation()

/**
 * Determines if trip is checkout eligible or already checked out.
 */
fun TripDetailsModel.isCheckoutEligibleOrLater() =
        status == Status.CHECK_OUT_ELIGIBLE ||
                status == Status.CHECK_OUT_MODIFIABLE ||
                stayStatus == StayStatus.MOBILE_CHECKED_OUT ||
                stayStatus == StayStatus.PHYSICAL_CHECKED_OUT

/**
 * Determines if the selected checkout time is the property's standard checkout time.
 */
fun TripDetailsModel.isStandardCheckoutTimeSelected(
        propertyPolicies: PropertyPoliciesModel,
        dateResolver: MRTDateResolver,
        contentResolver: MRTContentResolver
): Boolean = try {
    val standardCheckout = propertyPolicies.getCheckoutTime(contentResolver)
    val selectedCheckout = dateResolver.genericTimeParse(estimatedTimeOfDeparture)
    standardCheckout?.compareTo(selectedCheckout) == 0
} catch (e: Exception) {
    TLogger.e(
            this::class.java.simpleName,
            "Estimated Time of Departure failed to parse for: $estimatedTimeOfDeparture. ${e.message}"
    )
    true
}

fun TripDetailsModel.lateCheckOutString(dateResolver: MRTDateResolver): String = dateResolver
        .timeFormatter(this.estimatedTimeOfDeparture).orEmpty()

/**
 * Determine if the reservation is eligible for NRPs
 */
fun TripDetailsModel.isEligibleForNRPs(): Boolean {
    val isAcrsProperty = this.sourceOfRate == ProductRateSource.ACRS
    val isSingleRoom = this.numberOfRooms == 1
    return isModifiable && !isRedemption && isAcrsProperty && isSingleRoom
}

/**
 * Determines if a trip is eligible for non room products
 */
fun TripDetailsModel.isStayCustomizable(): Boolean {
    val hasAvailableNrps = getSupportedNRPs().isNotEmpty()
    return isEligibleForNRPs() && hasAvailableNrps
}

/**
 * Returns the list of supported Non-Room Products for a reservation
 */
fun TripDetailsModel.getSupportedNRPs(): List<NonRoomProduct> =
        this.nonRoomProductsAvailable.filter {
            NonRoomProductTypeEnum.getByInventoryTypeCode(
                    it.inventoryTypeCode
            ) in NonRoomProductTypeEnum.entries
        }

/**
 * Returns a string with the room name followed by the room description
 */
fun TripDetailsModel.getRoomNameAndDescription(): String {
    return listOfNotNull(
            roomDetails.roomName,
            roomDetails.roomDescription
    ).filter { str -> str.isNotEmpty() }.joinToString()
}

fun TripDetailsModel.isCancelPolicyEligible(): Boolean =
    (isFliggyOrWmpReservation() || isVistana || isOTA || isGroupReservation() || isSMBReservation()).not()

/**
 * Returns the confirmation number that should be used for mutations on the
 * reservation.
 *
 * @param confirmationNumber - get the trip id that should be used for mutations for the given
 * confirmation number. This is useful for MRB bookings. If no confirmation number is provided,
 * the transaction trip id will be returned for the primary confirmation number.
 */
fun TripDetailsModel.orderTransactionTripId(confirmationNumber: String? = null): String {
    val tripId = confirmationNumber ?: this.confirmationNumber
    return migratedTripIdByTripId[tripId].takeIf { !it.isNullOrEmpty() }.getOrDefault(tripId)
}
