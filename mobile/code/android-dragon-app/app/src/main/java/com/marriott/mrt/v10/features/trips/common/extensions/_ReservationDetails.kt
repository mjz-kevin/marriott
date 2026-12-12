package com.marriott.mrt.v10.features.trips.common.extensions

import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.repositories.chat.builders_legacy.LegacyChatBuilder.Companion.DEFAULT_GUEST_SERVICE_ID
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel

fun ReservationDetails.getTripsRoomDetailsModel() = TripsRoomDetailsModel(
    roomName = basicInfo.product.roomName,
    roomDescription = basicInfo.product.roomDescription,
    roomNumber = stayInfo?.roomDetails?.roomNumber.orEmpty(),
    roomDirections = stayInfo?.roomDetails?.roomDirections.orEmpty(),
    roomType = basicInfo.product.roomType,
    lockVendor = stayInfo?.roomDetails?.lockVendor,
    keyTimeIssued = mobileKeyInfo?.keyTimeIssued,
    roomAddOns = basicInfo.roomAddOns,
    mobileKeyStatus = mobileKeyInfo?.mobileKeyStatus,
    isRoomNumberHidden = stayInfo?.roomDetails?.isRoomNumberHidden.getOrTrue()
)

/**
 * Determines if reservation is checkout eligible or already checked out.
 */
fun ReservationDetails.isCheckoutEligibleOrLater() =
    tripStatus == Status.CHECK_OUT_ELIGIBLE ||
        tripStatus == Status.CHECK_OUT_MODIFIABLE ||
        stayInfo?.stayStatus == StayStatus.MOBILE_CHECKED_OUT ||
        stayInfo?.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT

/**
 * Determines if reservation was made from a group reservation/event
 * @return returns true if the trip is a group reservation/event
 */
fun ReservationDetails.isGroupReservation(): Boolean =
    basicInfo.product.reservationType == ReservationType.GROUP

/**
 * Determines if a reservation's rate is suppressed
 */
fun ReservationDetails.isRateSuppressed(): Boolean =
    basicInfo.isFliggyReservation || basicInfo.isOTA ||
        !(basicInfo.isRedemption || basicInfo.product.productDetails.all { it.rateSegment.isGuestViewable == true })

/**
 * Determines if chat services are available at the reservation's property.
 */
fun ReservationDetails.isChatSupported(): Boolean =
    stayInfo?.guestServices?.any { guestServiceModel ->
        DEFAULT_GUEST_SERVICE_ID.equals(guestServiceModel.categoryCode, true)
    }.getOrFalse()

/**
 * Determine if reservation is eligible for Non-Room Products
 */
fun ReservationDetails.isEligibleForNRPs(): Boolean = basicInfo.isModifiable &&
    !basicInfo.isRedemption &&
    basicInfo.sourceOfRate == ProductRateSource.ACRS

/**
 * Determines if the hotel allows key sharing
 * and must be only called the primary user mobile key is ready
 */
fun ReservationDetails.isKeyShareSupported(): Boolean =
    (mobileKeyInfo?.isKeyShareEligible == true || mobileKeyInfo?.sharedKeys?.isNotEmpty() == true)

/**
 * Determines if a reservation has unread updates
 */
fun ReservationDetails.hasUnreadUpdates(): Boolean = basicInfo.updates.values.any { !it.isRead }

/**
 * Determines if the selected checkout time is the property's standard checkout time.
 */
fun ReservationDetails.isStandardCheckoutTimeSelected(
    propertyPolicies: PropertyPoliciesModel,
    dateResolver: MRTDateResolver,
    contentResolver: MRTContentResolver
): Boolean = try {
    val estimatedDepartureTime = stayInfo?.estimatedTimeOfDeparture ?: return true
    val standardCheckout = propertyPolicies.getCheckoutTime(contentResolver)
    val selectedCheckout = dateResolver.genericTimeParse(estimatedDepartureTime)
    standardCheckout?.compareTo(selectedCheckout) == 0
} catch (e: Exception) {
    TLogger.e(
        this::class.java.simpleName,
        "Estimated Time of Departure failed to parse for: ${e.message}"
    )
    true
}

/**
 * Collects all [BaseModel] children of this [ReservationDetails] into a flat list.
 * Used by cache expiry policies to ensure language, version, and staleness checks
 * apply to every constituent entity, not just [basicInfo].
 */
fun ReservationDetails.baseModels(): List<BaseModel> =
    buildList {
        add(basicInfo)
        stayInfo?.let { add(it) }
        mobileKeyInfo?.let { add(it) }
    }
