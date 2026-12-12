package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.StayFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.TripOrder
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel

/**
 * Computes the points grand total for this [TripOrder].
 *
 * For multi-room redemption reservations, uses `pointsPerQuantity` from the first item
 * and applies a room multiplier when the reservation is not split and `rateAmounts` is absent.
 * For single-room reservations, uses the first `rateAmount` directly.
 *
 * @param isMultiRoomRedemptionReservation whether this order is a multi-room redemption booking
 * @param isSplitReservation whether the reservation is split across rooms with different rates
 * @return a [RatePointsPrice] with total points and free nights, or `null` if points are unavailable
 * @see <a href="https://marriottcloud.atlassian.net/browse/APP-27473">APP-27473</a>
 * @see <a href="https://marriottcloud.atlassian.net/browse/APP-27713">APP-27713</a>
 */
fun TripOrder.pointsGrandTotal(
        isMultiRoomRedemptionReservation: Boolean,
        isSplitReservation: Boolean
): RatePointsPrice? {
    val singleRoomReservation = 1
    val rateAmount = tripOrderRates.rateAmounts?.firstOrNull()
    val pointsPerQuantity = this.items?.firstOrNull()?.tripItemFields?.totalPricing?.rateAmountsByMode?.pointsPerQuantity

    val points = if (isMultiRoomRedemptionReservation) {
        // if reservation is not split AND the rateAmounts is not null, then points per quantity is the same as the grand total amount.
        // if the reservation is not split AND the rateAmounts is null, then points per quantity is the same as a single room total.
        val roomMultiplier = if (isSplitReservation || rateAmount?.points != null) {
            singleRoomReservation
        } else {
            this.items?.firstOrNull()?.tripItemFields?.quantity.getOrDefault()
        }

        (pointsPerQuantity?.points?.times(roomMultiplier))?.zeroOrNegativeToNull()
    } else {
        rateAmount?.points
    }

    val freeNightsPoints = if (isMultiRoomRedemptionReservation) {
        // NOTE MultiRoomRedemptionReservations are not allowed to use FNAs to book so should always be 0 or null
        pointsPerQuantity?.freeNights
    } else {
        rateAmount?.freeNightsPoints
    }

    return points?.let {
        RatePointsPrice(freeNights = freeNightsPoints, points = it)
    }
}

/**
 * Filters this [TripOrder]'s items to only those that are not canceled.
 *
 * An item is considered canceled when its stay status code maps to [Status.CANCELED].
 * This is important for orders with multiple rooms where individual rooms may be canceled.
 *
 * @return a list of non-canceled items, or `null` if [items] is `null`
 */
fun TripOrder.activeItems() = items?.filter {
    val status = it?.getStayFields()?.status?.codeDescriptionFields?.code
    Status.from(apiValue = status) != Status.CANCELED
}

/**
 * Resolves the correct [StayFields] for this item regardless of which query fetched it.
 *
 * The [TripOrder] fragment is shared by the `findMyReservation` and `tripDetails` queries.
 * Stay data lives in [stayWithDeviceId] (trip details, which requires the guest's device ID)
 * or [stay] (find-my-reservation). Exactly one of the two will be non-null.
 *
 * @return the [StayFields] from whichever field is populated, or `null` if neither is present
 */
fun TripOrder.Item.getStayFields(): StayFields? {
    return stayWithDeviceId?.stayFields ?: stay?.stayFields
}

/**
 * Maps this [TripOrder] to a [Trip] using the first item's basic information and property data.
 *
 * The item ID is extracted by stripping the order-level prefix (everything before the `.`).
 *
 * @return a [Trip] with confirmation number, dates, and property code, or `null` if required data is missing
 */
fun TripOrder.toTrip(): Trip? {
    val item = this.items?.firstOrNull()
    val tripsBasicInfo = item?.tripItemFields?.basicInformation
    val property = item?.tripItemFields?.property

    return if (tripsBasicInfo != null && property != null) {
        Trip(
                confirmationNumber = this.id,
                //to extract the line item id from the whole string 93115669.OTMxMTU2NjlfaXRlbQ=="
                itemId = item.id.takeIf { it.isNotEmpty() }?.substringAfter(".").orEmpty(),
                startDate = tripsBasicInfo.tripsBasicInformationFields.startDate?.toString().orEmpty(),
                endDate = tripsBasicInfo.tripsBasicInformationFields.endDate?.toString().orEmpty(),
                propertyCode = property.id
        )
    } else {
        null
    }
}

/**
 * Determines whether the primary reservation in this order has been canceled.
 *
 * A reservation is considered canceled when its cancellation number is non-empty.
 * Falls back to the [existingModel]'s cancellation number when the API value is absent.
 *
 * @param existingModel the previously cached trip details used as a fallback source for the cancellation number
 * @return `true` if the primary reservation has a non-empty cancellation number
 */
fun TripOrder?.isCancelledReservation(existingModel: TripDetailsModel?) = this?.items
        ?.firstOrNull()
        ?.tripItemFields?.basicInformation?.tripsBasicInformationFields
        ?.cancellationNumber.getOrDefault(existingModel?.cancellationNumber).isNotEmpty()
