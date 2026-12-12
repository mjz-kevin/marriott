package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel

/**
 * Returns the list of [AndroidOrderItem] sorted by two criteria:
 *
 * 1. Non-canceled items first (items without a cancellation number)
 * 2. Lowest confirmation number via lexicographic sorting
 *
 * @return sorted list of unwrapped [AndroidOrderItem]; empty if no items exist
 */
fun AndroidOrderDetails.sortedActiveItems() = items?.sortedWith(
    compareBy(
        { !it?.androidOrderItem?.basicInformation?.cancellationNumber.isNullOrEmpty() },
        { it?.androidOrderItem?.basicInformation?.confirmationNumber }
    )
)?.mapNotNull { it?.androidOrderItem }.orEmpty()

/**
 * Computes the actual number of non-canceled rooms in this order.
 *
 * [AndroidOrderDetails.numberOfRooms] is not updated server-side when items are canceled,
 * so this counts only sleeping room quantities from active (non-canceled) items.
 * Falls back to [numberOfRooms] if no active items are found.
 *
 * @return the count of non-canceled rooms
 */
fun AndroidOrderDetails.numberOfRooms() =
    items?.filter { it?.androidOrderItem?.basicInformation?.cancellationNumber.isNullOrEmpty() }
        ?.sumOf { orderItem ->
            orderItem?.androidOrderItem?.productType?.androidCommerceOrderItemProductTypeHotelRoom?.segments?.firstOrNull {
                it?.isSleepingRoom == true
            }?.product?.onCommerceOrderProductHotelRoom?.quantity.getOrDefault()
        }.getOrDefault(numberOfRooms)

/**
 * Collects total pricing objects from all sleeping room product segments across all order items.
 *
 * @return a flat list of [AndroidCommerceOrderItemProductTypeHotelRoom.TotalPricing] from every hotel room product in this order
 */
fun AndroidOrderDetails.getTotalPricingList(): List<AndroidCommerceOrderItemProductTypeHotelRoom.TotalPricing> =
    this.items?.flatMap {
        it?.androidOrderItem?.productType?.androidCommerceOrderItemProductTypeHotelRoom?.segments?.mapNotNull { segment ->
            segment?.product
        }.orEmpty()
    }?.mapNotNull { prod -> prod.onCommerceOrderProductHotelRoom?.totalPricing }.orEmpty()

/**
 * Maps this [AndroidOrderDetails] to a [Trip] for the given confirmation number.
 *
 * Locates the item whose confirmation number matches [tripId] and extracts core
 * trip identifiers from its basic information and property data.
 *
 * @param tripId the confirmation number identifying the primary item in this order
 * @return a [Trip] if a matching item with valid basic info and property is found, or `null` otherwise
 */
fun AndroidOrderDetails.toTrip(tripId: String): Trip? {
    val primaryItem = this.items?.firstOrNull {
        it?.androidOrderItem?.basicInformation?.confirmationNumber == tripId
    }?.androidOrderItem ?: return null
    val tripsBasicInfo = primaryItem.basicInformation
    val property = primaryItem.property

    return if (tripsBasicInfo != null && property != null) {
        Trip(
            orderId = id,
            itemId = primaryItem.id,
            confirmationNumber = tripsBasicInfo.confirmationNumber.orEmpty(),
            startDate = tripsBasicInfo.startDate?.toString().orEmpty(),
            endDate = tripsBasicInfo.endDate?.toString().orEmpty(),
            propertyCode = property.onHotel?.id.orEmpty(),
            cancellationNumber = tripsBasicInfo.cancellationNumber.orEmpty()
        )
    } else {
        null
    }
}

/**
 * Returns the confirmation numbers of all active (non-canceled) items in this order.
 *
 * An item is considered active when its cancellation number is null or empty.
 *
 * @return a list of active confirmation number strings
 */
fun AndroidOrderDetails.getActiveTripIds() = items?.mapNotNull { item ->
    item?.androidOrderItem?.basicInformation?.let { basicInfo ->
        basicInfo.confirmationNumber.takeIf {
            basicInfo.cancellationNumber.isNullOrEmpty()
        }
    }
}.orEmpty()

/**
 * Maps a list of GraphQL payment method fragments to [TripsPaymentMethodModel] instances.
 *
 * @return a list of [TripsPaymentMethodModel], one per payment method
 */
fun List<AndroidOrderItem.PaymentMethod>.toPaymentMethods(): List<TripsPaymentMethodModel> =
    this.map { paymentMethod ->
        paymentMethod.toPaymentMethod()
    }

/**
 * Maps a single GraphQL payment method to a [TripsPaymentMethodModel], extracting credit card details.
 *
 * Safe to call on a `null` receiver — all fields default to empty values.
 *
 * @return a [TripsPaymentMethodModel] with populated credit card information
 */
fun AndroidOrderItem.PaymentMethod?.toPaymentMethod() = TripsPaymentMethodModel(
    id = this?.id.orEmpty(),
    creditCards = this?.creditCards?.mapNotNull { creditCard ->
        creditCard?.let {
            TripsCreditCardModel(
                cardHolderName = it.cardHolderName.orEmpty(),
                number = it.number.orEmpty(),
                lastFourDigits = it.lastFourDigits.orEmpty(),
                creditCardTypeCode = it.type?.typeEnum.orEmpty(),
                creditCardTypeDescription = it.type?.description.orEmpty(),
                expirationMonth = it.expirationDate?.month,
                expirationYear = it.expirationDate?.year
            )
        }
    }.orEmpty()
)

/**
 * Returns a list of active sleeping room segments with the primary reservation's segment first.
 *
 * Items are sorted via [sortedActiveItems] so non-canceled items with the lowest confirmation
 * number appear first. Only the first sleeping room segment from each item is included.
 *
 * @return ordered list of active sleeping room segments
 */
fun AndroidOrderDetails.activeSleepingRooms() = this.sortedActiveItems().mapNotNull { item ->
    item.productType?.androidCommerceOrderItemProductTypeHotelRoom?.segments
        ?.firstOrNull { segment -> segment?.isSleepingRoom == true }
}

/**
 * Converts the redemption detail's grand total into a [RatePointsPrice].
 *
 * @return a [RatePointsPrice] containing the total free nights and total points
 */
fun AndroidOrderDetails.RedemptionDetail.pointsGrandTotal() = RatePointsPrice(
    freeNights = this.totalFreeNightsPoints?.toString()?.toIntOrNull(),
    points = this.totalPoints?.toString()?.toIntOrNull()
)
