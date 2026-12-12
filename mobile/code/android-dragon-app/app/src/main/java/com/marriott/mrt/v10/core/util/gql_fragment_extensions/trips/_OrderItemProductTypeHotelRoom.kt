package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.toRatePrice

/**
 * Maps the add-ons attached to this sleeping room segment into a list of [RoomAddOn] models.
 *
 * @param ordinal the 1-based room index used to associate add-ons with a specific room in multi-room bookings
 * @return a list of [RoomAddOn] mapped from this segment's add-on data
 */
fun AndroidCommerceOrderItemProductTypeHotelRoom.Segment.toRoomAddOns(
    ordinal: Int?
): List<RoomAddOn> = addOns.map {
    RoomAddOn(
        id = it.requestCode.orEmpty(),
        ordinal = ordinal?.toString(),
        description = it.description.orEmpty(),
        categoryCode = it.category?.androidLookup?.code,
        categoryDescription = it.category?.androidLookup?.description,
        statusCode = it.status?.rawValue,
        statusDescription = it.status?.rawValue,
        startDate = it.startDate?.toString().orEmpty(),
        endDate = it.endDate?.toString().orEmpty()
    )
}

/**
 * Extracts cash ([RatePrice]) and points ([RatePointsPrice]) from a rate detail.
 *
 * Handles three rate amount shapes: cash-and-points, cash-only, and points-only.
 *
 * @param rateDetail the rate detail containing the rate amount union
 * @return a [Pair] of (cash, points) where either element may be `null`
 */
private fun getProductPointAndCash(
    rateDetail: AndroidCommerceOrderItemProductTypeHotelRoom.RateDetail?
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

/**
 * Maps a hotel room product from the GraphQL API into a list of [TripsProductDetailsModel].
 *
 * Each rate detail within the product is mapped to its own model containing rate segment
 * pricing (cash and/or points) and the associated terms and conditions.
 *
 * @return a list of [TripsProductDetailsModel], one per rate detail; empty if the product is not a hotel room
 */
fun AndroidCommerceOrderItemProductTypeHotelRoom.Product.toProductDetails(): List<TripsProductDetailsModel> =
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
fun AndroidCommerceOrderItemProductTypeHotelRoom.TermsAndConditions.toProductTerms(
    productId: String
) = ProductTermsModel(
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
 * Aggregates fee details from all total pricing entries into a list of [RatePrice].
 *
 * Fees are grouped by their code and the amounts are summed across segments. The resulting
 * [RatePrice] entries use formatted decimal values based on the currency's decimal point.
 *
 * @return a list of [RatePrice] representing the total origin fees per fee code
 */
fun List<AndroidCommerceOrderItemProductTypeHotelRoom.TotalPricing?>.toFeesRatePrices(): List<RatePrice> =
    this.flatMap {
        it?.feeDetails ?: emptyList()
    }.groupBy { it?.code }
        .map { feesForCode ->
            val feeDetail = feesForCode.value.firstOrNull()
            val monetaryAmount = feeDetail?.amount?.androidDttMonetaryAmount

            val totalOriginFees = feesForCode.value
                .filterNotNull()
                .sumOf {
                    it.amount?.androidDttMonetaryAmount?.amount.toString().toDouble()
                }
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
