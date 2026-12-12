package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toNonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.toRatePrice

/**
 * Returns the list of items (reservations) sorted by two criteria:
 *
 * 1. Non-canceled items first (items without a cancellation number)
 * 2. Lowest confirmation number via lexicographic sorting
 *
 * @return sorted list of order items; empty if no items exist
 */
fun AndroidOrderInfo.sortedActiveItems() = items?.sortedWith(
        compareBy(
                { !it?.basicInformation?.cancellationNumber.isNullOrEmpty() },
                { it?.basicInformation?.confirmationNumber }
        )
).orEmpty()

/**
 * Computes the actual number of non-canceled rooms in this order.
 *
 * The [AndroidOrderInfo.numberOfRooms] property is not updated when items are canceled,
 * so this counts only the sleeping room quantities from active (non-canceled) items.
 * Falls back to [numberOfRooms] if no active items are found.
 *
 * @return the count of non-canceled rooms
 */
fun AndroidOrderInfo.numberOfRooms() =
        items?.filter { it?.basicInformation?.cancellationNumber.isNullOrEmpty() }
                ?.sumOf { orderItem ->
                    orderItem?.productType?.onCommerceOrderItemProductTypeHotelRoom?.segments?.firstOrNull {
                        it?.isSleepingRoom == true
                    }?.product?.onCommerceOrderProductHotelRoom?.quantity.getOrDefault()
                }.getOrDefault(numberOfRooms)

/**
 * Collects total pricing objects from all sleeping room product segments across all order items.
 *
 * @return a flat list of [AndroidOrderInfo.TotalPricing] from every hotel room product in this order
 */
fun AndroidOrderInfo.getTotalPricingList(): List<AndroidOrderInfo.TotalPricing?> =
        this.items?.flatMap {
            it?.productType?.onCommerceOrderItemProductTypeHotelRoom?.segments?.mapNotNull { segment ->
                segment?.product
            }.orEmpty()
        }?.mapNotNull { prod -> prod.onCommerceOrderProductHotelRoom?.totalPricing }.orEmpty()

/**
 * Maps this [AndroidOrderInfo] to a [Trip] for the given confirmation number.
 *
 * Locates the item whose confirmation number matches [tripId] and extracts the
 * core trip identifiers from its basic information and property data.
 *
 * @param tripId the confirmation number identifying the primary item in this order
 * @return a [Trip] if the matching item has valid basic info and property, or `null` otherwise
 */
fun AndroidOrderInfo.toTrip(tripId: String): Trip? {
    val primaryItem = this.items?.firstOrNull { it?.basicInformation?.confirmationNumber == tripId }
        ?: return null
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
 * Builds a map of active confirmation numbers to their migrated confirmation numbers.
 *
 * Canceled items (those with a cancellation number) are excluded. If no migrated
 * confirmation number exists, the value defaults to an empty string.
 *
 * @return a [Map] of confirmation number to migrated confirmation number for active items
 */
fun AndroidOrderInfo.getMigratedTripIdsByTripId(): Map<String, String> = items
    ?.filter { it?.basicInformation?.cancellationNumber.isNullOrEmpty() }
    ?.associate {
        it?.basicInformation?.confirmationNumber.orEmpty() to it?.basicInformation?.migratedConfirmationNumber.orEmpty()
    }.orEmpty()

/**
 * Maps a hotel room product from the GraphQL API into a list of [TripsProductDetailsModel].
 *
 * Each rate detail within the product is mapped to its own model containing rate segment
 * pricing (cash and/or points) and the associated terms and conditions.
 *
 * @return a list of [TripsProductDetailsModel], one per rate detail; empty if the product is not a hotel room
 */
fun AndroidOrderInfo.Product.toProductDetails(): List<TripsProductDetailsModel> =
    onCommerceOrderProductHotelRoom?.let { product ->
        val productId: String = product.id
        val productTerms = product.termsAndConditions?.toProductTerms(
            productId
        )
        product.rateDetails?.map { rateDetail ->
            val rateProductCashPointsPair = getProductPointAndCash(rateDetail)
            TripsProductDetailsModel(
                rateName = rateDetail?.name.getOrDefault(),
                rateDescription = rateDetail?.description.getOrDefault(),
                productTerms = productTerms,
                rateSegment = RateSegment(
                    id = rateDetail?.id.getOrDefault(),
                    startDate = rateDetail?.startDate.toString().getOrDefault(),
                    planTypeCode = rateDetail?.ratePlanType.getOrDefault(),
                    planTypeDescription = rateDetail?.ratePlanTypeDescription.getOrDefault(),
                    rateProductAmount = rateProductCashPointsPair.first,
                    ratePoint = rateProductCashPointsPair.second,
                    isGuestViewable = this.onCommerceOrderProductHotelRoom?.rate?.isGuestViewable,
                    isFreeNight = rateDetail?.isFreeNight.getOrFalse(),
                    isFNAApplied = rateDetail?.isFna.getOrFalse(),
                    fnaTopOffPoints = rateDetail?.fnaTopOffPoints.toString()
                        .toIntOrNull()
                        .getOrDefault(),
                    marketCode = rateDetail?.marketCode.getOrDefault()
                )
            )
        }
    }.orEmpty()

/**
 * Maps terms and conditions from the GraphQL fragment to a [ProductTermsModel].
 *
 * The free-cancellation date is `null` here because for non-DTT flows it is
 * derived from the individual product rules rather than a top-level field.
 *
 * @param productId the product ID to associate with these terms
 * @return a [ProductTermsModel] populated from the fragment data
 */
fun AndroidOrderInfo.TermsAndConditions.toProductTerms(productId: String) = ProductTermsModel(
        productId = productId,
        mustAccept = mustAcceptTermsAndConditions.getOrDefault(),
        verificationRequired = verificationRequired.getOrDefault(),
        productRules = rules?.mapNotNull { rule ->
            rule?.let {
                ProductTermRules(
                        ruleId = it.type?.androidLookup?.code.orEmpty(),
                        ruleTitle = it.type?.androidLookup?.description.orEmpty().titleCase(),
                        ruleDescriptions = it.descriptions?.filterNotNull().orEmpty(),
                        nonRefundable = it.nonRefundable.getOrDefault(),
                        mustAccept = mustAcceptTermsAndConditions.getOrDefault(),
                )
            }
        }.orEmpty(),
        productReward = null,
        freeCancellationUntil = null // for non-DTT the free cancellation date comes from rules
)

/**
 * Maps a list of GraphQL payment method fragments to [TripsPaymentMethodModel] instances.
 *
 * @return a list of [TripsPaymentMethodModel], one per payment method
 */
fun List<AndroidOrderInfo.PaymentMethod>.toPaymentMethods(): List<TripsPaymentMethodModel> =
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
fun AndroidOrderInfo.PaymentMethod?.toPaymentMethod() = TripsPaymentMethodModel(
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
 * Converts sleeping room segments into a list of [RoomAddOn] models.
 *
 * For multi-room bookings (MRB), if add-ons are identical across segments the duplicates
 * are collapsed so only a single set is returned. Each distinct set receives a 1-based ordinal.
 *
 * @return a de-duplicated list of [RoomAddOn] with ordinals assigned per distinct add-on set
 */
fun List<AndroidOrderInfo.Segment>.toRoomAddOns(): List<RoomAddOn> {
    val addOnSets = this.map { it.addOns.toSet() }.distinct()

    return addOnSets.flatMapIndexed { index, addOns ->
        val ordinal = index + 1
        addOns.map {
            RoomAddOn(
                id = it.requestCode.orEmpty(),
                ordinal = ordinal.toString(),
                description = it.description.orEmpty(),
                categoryCode = it.category?.androidLookup?.code,
                categoryDescription = it.category?.androidLookup?.description,
                statusCode = it.status?.rawValue,
                statusDescription = it.status?.rawValue,
                startDate = it.startDate?.toString().orEmpty(),
                endDate = it.endDate?.toString().orEmpty()
            )
        }
    }
}

/**
 * Maps shared mobile key recipients to a list of [SharedKeyInfoModel].
 *
 * Entries whose status cannot be resolved are excluded.
 *
 * @return a list of [SharedKeyInfoModel] for each valid shared key recipient
 */
fun List<AndroidOrderInfo.SharedKey?>?.toSharedKeysList(): List<SharedKeyInfoModel> =
        this?.mapNotNull { sharedKey ->
            sharedKey?.androidRecipientSharedMobileKey?.toSharedKeyInfo()
        }.orEmpty()

/**
 * Returns a list of active sleeping room segments with the primary reservation's segment first.
 *
 * Items are sorted via [sortedActiveItems] so non-canceled items with the lowest confirmation
 * number appear first. Only the first sleeping room segment from each item is included.
 *
 * @return ordered list of active sleeping room segments
 */
fun AndroidOrderInfo.activeSleepingRooms() = this.sortedActiveItems().mapNotNull { item ->
    item?.productType?.onCommerceOrderItemProductTypeHotelRoom?.segments
            ?.firstOrNull { segment -> segment?.isSleepingRoom == true }
}

/**
 * Extracts selected (booked) non-room product add-ons from this order item.
 *
 * Filters to non-sleeping-room segments and converts their NRP add-on data
 * into [NonRoomProduct] models.
 *
 * @return a list of selected [NonRoomProduct] for this item
 */
fun AndroidOrderInfo.Item.selectedNonRoomProducts(): List<NonRoomProduct> =
        this.productType?.onCommerceOrderItemProductTypeHotelRoom?.segments?.filter { segments ->
            segments?.isSleepingRoom == false
        }?.mapNotNull { segment ->
            segment?.product?.onHotelRoomNrpAddOns?.androidHotelRoomNrpAddOns?.toNonRoomProduct()
        }.orEmpty()

/**
 * Extracts available (not yet booked) non-room product add-ons from this order item.
 *
 * Looks at the sleeping room segment's available add-ons and converts their NRP data
 * into [NonRoomProduct] models.
 *
 * @return a list of available [NonRoomProduct] for this item
 */
fun AndroidOrderInfo.Item.availableNonRoomProducts(): List<NonRoomProduct> =
        this.productType?.onCommerceOrderItemProductTypeHotelRoom?.segments?.firstOrNull { it?.isSleepingRoom == true }
                ?.availableAddOns?.onHotelRoomAvailableAddOns?.nonRoomProductAddOns?.mapNotNull {
                    it.androidHotelRoomNrpAddOns.toNonRoomProduct()
                }.orEmpty()

/**
 * Aggregates fee details from all total pricing entries into a list of [RatePrice].
 *
 * Fees are grouped by their code and the amounts are summed across segments. The resulting
 * [RatePrice] entries use formatted decimal values based on the currency's decimal point.
 *
 * @return a list of [RatePrice] representing the total origin fees per fee code
 */
fun List<AndroidOrderInfo.TotalPricing?>.toFeesRatePrices(): List<RatePrice> = this.flatMap {
    it?.feeDetails ?: emptyList()
}.groupBy { it?.code }
        .map { feesForCode ->
            val feeDetail = feesForCode.value.firstOrNull()
            val monetaryAmount = feeDetail?.amount?.androidDttMonetaryAmount

            val totalOriginFees = feesForCode.value
                    .filterNotNull()
                    .sumOf { it.amount?.androidDttMonetaryAmount?.amount?.toString()?.toDoubleOrNull() ?: 0.0 }
            RatePrice(
                    originCurrency = monetaryAmount?.currency.orEmpty(),
                    localCurrency = monetaryAmount?.currency.orEmpty(),
                    originValue = Convert.formatToDecimalPlaces(
                            totalOriginFees.getOrDefault(),
                            monetaryAmount?.decimalPoint
                    ),
                    localValue = Convert.formatToDecimalPlaces(
                            totalOriginFees.getOrDefault(),
                            monetaryAmount?.decimalPoint
                    ),
                    code = feeDetail?.code.orEmpty(),
                    description = feeDetail?.description.orEmpty()
            )
        }

/**
 * Converts the redemption detail's grand total into a [RatePointsPrice].
 *
 * @return a [RatePointsPrice] containing the total free nights and total points
 */
fun AndroidOrderInfo.RedemptionDetail.pointsGrandTotal() = RatePointsPrice(
        freeNights = this.totalFreeNightsPoints?.toString()?.toIntOrNull(),
        points = this.totalPoints?.toString()?.toIntOrNull()
)

/**
 * Extracts cash ([RatePrice]) and points ([RatePointsPrice]) from a rate detail.
 *
 * Handles three rate amount shapes: cash-and-points, cash-only, and points-only.
 *
 * @param rateDetail the rate detail containing the rate amount union
 * @return a [Pair] of (cash, points) where either element may be `null`
 */
private fun getProductPointAndCash(
        rateDetail: AndroidOrderInfo.RateDetail?
): Pair<RatePrice?, RatePointsPrice?> {
    var rateProductAmount: RatePrice? = null
    var rateProductPoint: RatePointsPrice? = null
    rateDetail?.rate?.let {
        it.onRateAmountCashAndPoints?.let { cashAndPoints ->
            rateProductAmount = cashAndPoints.amount?.androidDttMonetaryAmount?.toRatePrice(
                    rateDetail.id,
                    rateDetail.description
            )
            rateProductPoint = RatePointsPrice(
                    freeNights = cashAndPoints.freeNightsPoints,
                    points = cashAndPoints.points
            )
        } ?: it.onRateAmountCash?.let { cash ->
            rateProductAmount = cash.amount?.androidDttMonetaryAmount?.toRatePrice(
                    rateDetail.id,
                    rateDetail.description
            )
        } ?: it.onRateAmountPoints?.let { points ->
            rateProductPoint = RatePointsPrice(
                    freeNights = points.freeNightsPoints,
                    points = points.points
            )
        }
    }
    return Pair(rateProductAmount, rateProductPoint)
}
