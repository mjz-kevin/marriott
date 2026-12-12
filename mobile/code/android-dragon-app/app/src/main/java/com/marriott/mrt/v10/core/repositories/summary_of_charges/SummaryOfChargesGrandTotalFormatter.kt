package com.marriott.mrt.v10.core.repositories.summary_of_charges

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.StringConstants.NEW_LINE_SINGLE
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import java.text.DecimalFormat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Formats the booking grand total for summary-of-charges UI and the review-reservation book-now button.
 */
@Singleton
class SummaryOfChargesGrandTotalFormatter @Inject constructor(
    private val contentResolver: MRTContentResolver,
) {
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * @param isForBookNowButton when true, returns an empty string if the total is not cash-only
     */
    fun getGrandTotalText(
        booking: BookingModel,
        totalAmount: RatePrice?,
        pointsPrice: RatePointsPrice?,
        isForBookNowButton: Boolean = false,
    ): String {
        val amountString = totalAmount?.getFormattedDisplay(decimalFormatter).orEmpty()
        val onlyCash = !booking.isBookingWithPoints() && totalAmount?.originValue.getOrDefault() > 0

        return when {
            onlyCash -> amountString
            isForBookNowButton -> ""

            else -> {
                val pointsSuffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
                val pointsString = pointsPrice?.points?.getFormattedPointsDisplay(
                    pointsFormatter = decimalFormatterBigNumber,
                    suffix = pointsSuffix,
                )

                listOfNotNull(
                    pointsString?.takeIf(String::isNotEmpty),
                    amountString.takeIf { totalAmount?.originValue.getOrDefault() > 0 },
                ).joinToString("$NEW_LINE_SINGLE+")
            }
        }
    }
}
