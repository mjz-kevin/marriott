package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AmountFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CurrencyFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.TripItemFields
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel

/**
 * Collects all child ages from every total pricing entry into a single flat list.
 *
 * @return a flat list of child ages (integers) across all total pricing entries
 */
fun List<TripItemFields.TotalPricing>.childrenAges() = map {
    it.childAges?.filterNotNull() ?: emptyList()
}.flatten()

/**
 * Computes the summed origin subtotal across all total pricing entries.
 *
 * Uses the currency metadata from the first entry and sums the values from all entries.
 *
 * @return the aggregated origin subtotal as a [CurrencyFields], or `null` if no origin amounts exist
 */
fun List<TripItemFields.TotalPricing>.originSubtotal(): CurrencyFields? {
    val originSubtotals = this.mapNotNull {
        it.rateAmountsByMode?.grandTotal?.amount?.amountFields?.origin?.currencyFields
    }
    return originSubtotals.firstOrNull()?.let { primaryCurrency ->
        CurrencyFields(
                currency = primaryCurrency.currency,
                value = originSubtotals.sumOf { it.value },
                valueDecimalPoint = primaryCurrency.valueDecimalPoint
        )
    }
}

/**
 * Computes the summed locale subtotal across all total pricing entries.
 *
 * Uses the currency metadata from the first entry and sums the values from all entries.
 *
 * @return the aggregated locale subtotal as a [CurrencyFields], or `null` if no locale amounts exist
 */
fun List<TripItemFields.TotalPricing>.localeSubtotal(): CurrencyFields? {
    val localeSubtotals = this.mapNotNull {
        it.rateAmountsByMode?.grandTotal?.amount?.amountFields?.locale?.currencyFields
    }
    return localeSubtotals.firstOrNull()?.let { primaryCurrency ->
        CurrencyFields(
                currency = primaryCurrency.currency,
                value = localeSubtotals.sumOf { it.value },
                valueDecimalPoint = primaryCurrency.valueDecimalPoint
        )
    }
}

/**
 * Aggregates fee entries from all total pricing objects into a list of [RatePrice].
 *
 * Fees are grouped by their cost type code, and both origin and locale amounts are
 * summed per group. The resulting [RatePrice] entries use formatted decimal values.
 *
 * @return a list of [RatePrice] representing total origin and locale fees per cost type code
 */
fun List<TripItemFields.TotalPricing>.toFeesRatePrices(): List<RatePrice> = this.flatMap {
    it.fees ?: emptyList()
}
        .groupBy { it?.costType?.codeDescriptionFields?.code }
        .map { feesForCode ->
            val firstVal = feesForCode.value.firstOrNull()
            val rateDetails =
                    firstVal?.rateAmountsByMode?.totalFeeItemPerPerQuantity?.amount?.amountFields

            val totalOriginFees = feesForCode.value
                    .filterNotNull()
                    .sumOf {
                        it.rateAmountsByMode?.totalFeeItemPerPerQuantity?.amount
                                ?.amountFields?.origin?.currencyFields
                                ?.value.getOrDefault()
                    }

            val totalLocaleFees = feesForCode.value
                    .filterNotNull()
                    .sumOf {
                        it.rateAmountsByMode?.totalFeeItemPerPerQuantity?.amount
                                ?.amountFields?.locale?.currencyFields
                                ?.value.getOrDefault()
                    }

            RatePrice(
                    originCurrency = rateDetails?.origin?.currencyFields?.currency.orEmpty(),
                    localCurrency = rateDetails?.locale?.currencyFields?.currency.orEmpty(),
                    originValue = Convert.formatToDecimalPlaces(
                            totalOriginFees.toDouble(),
                            rateDetails?.origin?.currencyFields?.valueDecimalPoint
                    ),
                    localValue = Convert.formatToDecimalPlaces(
                            totalLocaleFees.toDouble(),
                            rateDetails?.locale?.currencyFields?.valueDecimalPoint
                    ),
                    code = firstVal?.costType?.codeDescriptionFields?.code.orEmpty(),
                    description = firstVal?.costType?.codeDescriptionFields?.description.orEmpty()
            )
        }

/**
 * Converts a nullable list of [TripItemFields.AddOn] into [RoomAddOn] models.
 *
 * Null entries are filtered out. Each add-on is mapped with its category, status,
 * and date range information.
 *
 * @return a list of [RoomAddOn]; empty if the receiver is `null` or contains only `null` entries
 */
fun List<TripItemFields.AddOn?>?.toRoomAddOns(): List<RoomAddOn> = this
        ?.mapNotNull { addOn ->
            addOn?.let {
                RoomAddOn(
                        id = it.id.orEmpty(),
                        ordinal = it.ordinal.toString(),
                        description = it.description.orEmpty(),
                        categoryCode = it.category?.codeDescriptionFields?.code,
                        categoryDescription = it.category?.codeDescriptionFields?.description,
                        statusCode = it.status?.codeDescriptionFields?.code.orEmpty(),
                        statusDescription = it.status?.codeDescriptionFields?.description.orEmpty(),
                        startDate = it.startDate?.toString().orEmpty(),
                        endDate = it.endDate?.toString().orEmpty()
                )
            }
        }.orEmpty()

/**
 * Maps a hotel room product from the TripItemFields API into a list of [TripsProductDetailsModel].
 *
 * Each rate detail is mapped to its own model. Fields not present in the API response fall
 * back to values from [existingModel], enabling incremental updates.
 *
 * @param existingModel the previously cached product details used as defaults for missing fields
 * @return a list of [TripsProductDetailsModel], one per rate detail; empty if the product is not a hotel room
 */
fun TripItemFields.Product.toProductDetails(
        existingModel: List<TripsProductDetailsModel>?
): List<TripsProductDetailsModel> = this.onHotelRoom?.rateDetails?.mapNotNull { rateDetail ->
    val productId: String = this.id
    TripsProductDetailsModel(
            rateName = rateDetail?.name.getOrDefault(existingModel?.firstOrNull()?.rateName),
            rateDescription = rateDetail?.description.getOrDefault(
                    existingModel?.firstOrNull()?.rateDescription
            ),
            productTerms = this.onHotelRoom?.termsAndConditions?.toProductTerms(productId)
                    ?: existingModel?.firstOrNull()?.productTerms,
            rateSegment = RateSegment(
                    id = rateDetail?.id.getOrDefault(existingModel?.firstOrNull()?.rateSegment?.id),
                    startDate = rateDetail?.startDate.toString().getOrDefault(),
                    planTypeCode = rateDetail?.ratePlanType?.codeDescriptionFields?.code.getOrDefault(
                            existingModel?.firstOrNull()?.rateSegment?.planTypeCode
                    ),
                    planTypeDescription = rateDetail?.ratePlanType?.codeDescriptionFields?.description.getOrDefault(
                            existingModel?.firstOrNull()?.rateSegment?.planTypeDescription
                    ),
                    rateProductAmount = rateDetail?.rateAmounts?.firstOrNull()?.toRatePrice(),
                    ratePoint = rateDetail?.rateAmounts?.firstOrNull().let {
                        RatePointsPrice(
                                freeNights = it?.freeNightsPoints,
                                points = it?.points
                        )
                    },
                    isGuestViewable = rateDetail?.isGuestViewable.getOrDefault(),
                    isFreeNight = rateDetail?.isFreeNight.getOrDefault(),
                    isFNAApplied = !rateDetail?.certificateNumber.isNullOrEmpty(),
                    fnaTopOffPoints = rateDetail?.fnaTopOffPoints.getOrDefault(),
                    marketCode = rateDetail?.marketCode.getOrDefault()
            )
    )
}.orEmpty()

/**
 * Converts a [TripItemFields.RateAmount] to a [RatePrice] with formatted origin and locale values.
 *
 * @return a [RatePrice] with currency, formatted decimal values, and rate mode code/description
 */
fun TripItemFields.RateAmount.toRatePrice() = RatePrice(
        originCurrency = amount?.amountFields?.origin?.currencyFields?.currency.orEmpty(),
        localCurrency = amount?.amountFields?.origin?.currencyFields?.currency.orEmpty(),
        originValue = Convert.formatToDecimalPlaces(
                amount?.amountFields?.origin?.currencyFields?.value?.toDouble(),
                amount?.amountFields?.origin?.currencyFields?.valueDecimalPoint
        ),
        localValue = Convert.formatToDecimalPlaces(
                amount?.amountFields?.locale?.currencyFields?.value?.toDouble(),
                amount?.amountFields?.locale?.currencyFields?.valueDecimalPoint
        ),
        code = rateMode?.codeDescriptionFields?.code.getOrDefault(),
        description = rateMode?.codeDescriptionFields?.description.getOrDefault()
)

/**
 * Maps terms and conditions from the TripItemFields GraphQL fragment to a [ProductTermsModel].
 *
 * The free-cancellation date is `null` because for non-DTT implementations it comes
 * from the individual product rules rather than this top-level field.
 *
 * @param productId the product ID to associate with these terms
 * @return a [ProductTermsModel] populated from the fragment data
 */
fun TripItemFields.TermsAndConditions.toProductTerms(productId: String) = ProductTermsModel(
        productId = productId,
        mustAccept = mustAcceptTermsAndConditions.getOrDefault(),
        verificationRequired = verificationRequired.getOrDefault(),
        productRules = rules?.filterNotNull()?.map {
            ProductTermRules(
                    ruleId = it.type?.codeDescriptionFields?.code.orEmpty(),
                    ruleTitle = it.type?.codeDescriptionFields?.description.orEmpty().titleCase(),
                    ruleDescriptions = it.descriptions?.filterNotNull().orEmpty(),
                    nonRefundable = it.nonRefundable.getOrDefault(),
                    mustAccept = mustAcceptTermsAndConditions.getOrDefault()
            )
        }.orEmpty(),
        productReward = null,
        freeCancellationUntil = null // comes from rules for non-DTT implementations
)

/**
 * Sums the taxes-per-quantity amounts from all total pricing entries into a single [RatePrice].
 *
 * Uses the first entry's currency metadata and aggregates origin and locale values across
 * all entries. Returns an empty [RatePrice] if no tax data is present.
 *
 * @return a [RatePrice] representing the combined tax and fees total
 */
fun List<TripItemFields.TotalPricing>.toTotalTaxRatePrice(): RatePrice {
    val taxAndFees =
            this.mapNotNull { it.rateAmountsByMode?.totalTaxesPerQuantity?.amount?.amountFields }
    val taxAndFeesAmounts = taxAndFees.firstOrNull()?.let { firstAmount ->
        val origin = firstAmount.origin?.currencyFields?.copy(
                value = taxAndFees.sumOf { it.origin?.currencyFields?.value.getOrDefault() }
        )
        val locale = firstAmount.locale?.currencyFields?.copy(
                value = taxAndFees.sumOf { it.locale?.currencyFields?.value.getOrDefault() }
        )

        if (origin != null && locale != null) {
            AmountFields(
                    origin = firstAmount.origin?.copy(currencyFields = origin),
                    locale = firstAmount.locale?.copy(currencyFields = locale)
            )
        } else {
            null
        }
    }

    return RatePrice(
            originCurrency = taxAndFeesAmounts?.origin?.currencyFields?.currency.orEmpty(),
            localCurrency = taxAndFeesAmounts?.locale?.currencyFields?.currency.orEmpty(),
            originValue = Convert.formatToDecimalPlaces(
                    taxAndFeesAmounts?.origin?.currencyFields?.value?.toDouble(),
                    taxAndFeesAmounts?.origin?.currencyFields?.valueDecimalPoint
            ),
            localValue = Convert.formatToDecimalPlaces(
                    taxAndFeesAmounts?.locale?.currencyFields?.value?.toDouble(),
                    taxAndFeesAmounts?.locale?.currencyFields?.valueDecimalPoint
            )
    )
}

/**
 * Maps a single [TripItemFields.PaymentMethod] to a [TripsPaymentMethodModel], extracting credit card details.
 *
 * @return a [TripsPaymentMethodModel] with populated credit card information
 */
fun TripItemFields.PaymentMethod.toPaymentMethod() = TripsPaymentMethodModel(
    id = this.id,
    creditCards = this.creditCards?.filterNotNull()?.map {
        TripsCreditCardModel(
            cardHolderName = it.cardHolderName.orEmpty(),
            number = it.number.orEmpty(),
            lastFourDigits = it.lastFourDigits.orEmpty(),
            creditCardTypeCode = it.type?.codeDescriptionFields?.code.orEmpty(),
            creditCardTypeDescription = it.type?.codeDescriptionFields?.description.orEmpty(),
            expirationMonth = it.expirationDate?.month,
            expirationYear = it.expirationDate?.year
        )
    } ?: emptyList()
)
