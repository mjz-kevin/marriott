package com.marriott.mrt.v10.core.persistence.models.reservation

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.isGreaterThanOrEqual
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.network.services.products.response.RateDetails
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.getRatePoint
import com.marriott.mrt.core.network.v3.services.common.models.RateAmount.toRateProductAmount
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.adapter_model.RateSplitDiscountTileItem
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Segments of a rate/stay. Typically broken down on a per-night basis
 *
 * @param isGuestViewable - indicates whether this rate type should be suppressed
 * @param isFreeNight - indicates whether the night was free (ex. 5th free night)
 */
data class RateSegment(
    val id: String,
    val startDate: String,
    val planTypeCode: String,
    val planTypeDescription: String,
    val rateProductAmount: RatePrice?,
    val ratePoint: RatePointsPrice?,
    val isGuestViewable: Boolean? = null,
    val isFreeNight: Boolean,
    val isFNAApplied: Boolean,
    val fnaTopOffPoints: Int?,
    val marketCode: String?
)

/**
 * eAPI Version
 * Rate segments are typically one night. Its a chunk of the stay that provides price and number of nights for that segment.
 */
fun RateDetails.toRateSegment() =
    RateSegment(
        id = id,
        startDate = startDate,
        planTypeCode = ratePlanType.code.orEmpty(),
        planTypeDescription = ratePlanType.description,
        ratePoint = rateAmountsList.getRatePoint(),
        rateProductAmount = rateAmountsList.firstOrNull()?.toRateProductAmount(),
        isFreeNight = freeNight,
        isFNAApplied = !certificateNumber.isNullOrEmpty(),
        fnaTopOffPoints = fnaTopOffPoints,
        marketCode = marketCode
    )

/**
 * Utility to format a price represented as a [Double] for display based on the given [currencyFormatter]
 */
fun Double.getFormattedDisplay(
    currencyFormatter: DecimalFormat,
    currency: String
): String = "${currencyFormatter.format(this)} $currency"

/**
 * Utility to format the points for display based on the given
 * [pointsFormatter]
 */
fun Int.getFormattedPointsDisplay(
    pointsFormatter: DecimalFormat,
    suffix: String
): String = "${pointsFormatter.format(this)} $suffix"

/**
 * Utility to get the formatted, original cost of this rate segment in points, cash, or both.
 */
private fun RateSegment.getOriginalRateText(
    currencyFormatter: DecimalFormat,
    pointsFormatter: DecimalFormat,
    contentResolver: MRTContentResolver,
    rateToUse: RatePrice?
): String {
    val pointsCost = ratePoint?.points
    val cashCost = rateProductAmount?.originValue
    return mutableListOf<String>().apply {
        when {
            pointsCost != null -> {
                rateToUse?.takeIf { cashCost.isGreaterThan(0.0) == true }
                    ?.getFormattedDisplay(currencyFormatter)?.let { add(it) }
                val originalPointsCost = ratePoint?.freeNights?.plus(
                    ratePoint.points.getOrDefault()
                )?.zeroOrNegativeToNull()
                val suffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
                originalPointsCost?.getFormattedPointsDisplay(pointsFormatter, suffix)
                    ?.let { add(it) }
            }

            cashCost.isGreaterThanOrEqual(0.0) == true -> {
                rateToUse?.getFormattedDisplay(currencyFormatter)?.let { add(it) }
            }
        }
    }.joinToString(" + ")
}

/**
 * Utility to get the formatted discount amount of this rate segment in points for
 * when a certificate is used.
 */
fun RateSegment.getPointsDiscountAmountText(
    pointsFormatter: DecimalFormat,
    contentResolver: MRTContentResolver,
    isFNAApplied: Boolean
): String? {
    val suffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
    return when {
        isFreeNight -> {
            ratePoint?.freeNights?.zeroOrNegativeToNull() ?: ratePoint?.points
        }

        isFNAApplied -> {
            ratePoint?.points?.minus(this.fnaTopOffPoints.getOrDefault())
        }

        else -> null
    }?.getFormattedPointsDisplay(pointsFormatter, suffix)
}

/**
 * Utility to get the formatted, actual amount of this rate segment in either cash, points, or both.
 * Used in (1) FNA top-off scenarios if the certificate does NOT fully cover the stay
 * OR (2) if the user receives points as a partial credit towards a free night
 */
private fun RateSegment.getActualAmountText(
    currencyFormatter: DecimalFormat,
    pointsFormatter: DecimalFormat,
    contentResolver: MRTContentResolver,
    rateToUse: RatePrice?,
    isFNAApplied: Boolean
): String? {
    val actualPointsCost = if (!isFNAApplied) {
        this.getPointsUpgradeCost()
    } else {
        this.fnaTopOffPoints?.zeroOrNegativeToNull()
    }
    val hasDiscount = this.isFreeNight || isFNAApplied
    val actualCashCost: RatePrice? =
        if (hasDiscount && !rateToUse?.originCurrency.isNullOrBlank()) {
            rateToUse
        } else {
            null
        }
    return StringBuilder().apply {
        actualPointsCost?.let {
            val suffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
            this.append(actualPointsCost.getFormattedPointsDisplay(pointsFormatter, suffix))
        }
        actualCashCost?.getFormattedDisplay(currencyFormatter)?.let {
            if (this.isNotEmpty()) {
                this.append(" + ")
            }
            this.append(it)
        }
    }.toString().orNull()
}

/**
 * Returns the upgrade cost, if applicable.
 * The upgrade cost is if the user is getting points credit towards a free night
 * but still has to pay some points.
 */
fun RateSegment.getPointsUpgradeCost(): Int? = if (this.ratePoint?.freeNights.isGreaterThan(
        0
    ) == true
) {
    this.ratePoint?.points?.zeroOrNegativeToNull()
} else {
    null
}

/**
 * Utility to get the total formatted original price amount of this rate segment in points for
 * when a certificate is used or the user receives a free night.
 */
fun List<RateSegment>.getOriginalPointsPriceAmount(
    pointsFormatter: DecimalFormat,
    contentResolver: MRTContentResolver,
    grandTotalPointsRate: RatePointsPrice?,
    numberOfRooms: Int,
    fnaAppliedToNights: List<String>
): String? {
    val suffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
    var originalPrice = grandTotalPointsRate?.points.getOrDefault()
    this.forEach {
        if (it.isFreeNight) {
            originalPrice += numberOfRooms * (
                it.ratePoint?.freeNights
                    ?: it.ratePoint?.points.getOrDefault()
                )
        } else if (fnaAppliedToNights.contains(it.startDate)) {
            originalPrice += it.ratePoint?.points?.minus(
                it.fnaTopOffPoints.getOrDefault()
            ).getOrDefault()
        }
    }
    if (originalPrice == grandTotalPointsRate?.points) {
        return null // do NOT display original points price if there were no discounts
    }
    return originalPrice.zeroOrNegativeToNull()?.getFormattedPointsDisplay(pointsFormatter, suffix)
}

/**
 * Builds the row in the summary of the charges & rate variation indicating the night of the stay and the cost
 * in cash, points, or both.
 *
 * Displays with a strikethrough if the user saved any points using FNAs or free nights.
 * Note that FNA is NOT combinable with mixed cash and points, but free nights IS.
 */
fun RateSegment.getNightlyBreakdownText(
    decimalFormatter: DecimalFormat,
    decimalFormatterBigNumber: DecimalFormat,
    dateResolver: MRTDateResolver,
    segmentDateFormatter: SimpleDateFormat,
    contentResolver: MRTContentResolver,
    rateToUse: RatePrice?
): RateSplitDiscountTileItem {
    val originalRate = getOriginalRateText(
        decimalFormatter,
        decimalFormatterBigNumber,
        contentResolver,
        rateToUse
    )
    val actualAmount = getActualAmountText(
        decimalFormatter,
        decimalFormatterBigNumber,
        contentResolver,
        rateToUse,
        isFNAApplied
    )

    val discountReason = when {
        isFreeNight -> R.string.SUMMARY_CHARGES_DISCOUNT_FREE_NIGHT
        isFNAApplied -> R.string.SUMMARY_CHARGES_DISCOUNT_AWARD_USED
        else -> Int.MIN_VALUE
    }
    val discountAmount =
        getPointsDiscountAmountText(decimalFormatterBigNumber, contentResolver, isFNAApplied)
    val originalRateContentDescription = contentResolver.getString(
        if (discountAmount != null) {
            R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT
        } else {
            R.string.SUMMARY_CHARGES_CURRENT_PRICE_ALT_TEXT
        },
        originalRate
    )
    val discountAmountContentDescription: String? = discountAmount?.let {
        contentResolver.getString(R.string.SUMMARY_CHARGES_DISCOUNT_ALT_TEXT, it)
    }
    val actualAmountContentDescription: String? = actualAmount?.let {
        contentResolver.getString(R.string.SUMMARY_CHARGES_ACTUAL_PRICE_ALT_TEXT, it)
    }

    return RateSplitDiscountTileItem(
        date = segmentDateFormatter.format(
            dateResolver.genericDateParse(startDate)
                ?: Date()
        ),
        originalRate = originalRate,
        originalRateContentDescription = originalRateContentDescription,
        discountReason = discountReason,
        discountAmount = discountAmount,
        discountAmountContentDescription = discountAmountContentDescription,
        actualAmount = actualAmount,
        actualAmountContentDescription = actualAmountContentDescription
    )
}
