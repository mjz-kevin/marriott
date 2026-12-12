package com.marriott.mrt.v10.core.persistence.models.reservation

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRate
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import java.text.DecimalFormat
import kotlin.math.pow

/**
 * Generic Rate Amount Model to host various rate types. total, average nightly, etc
 */
data class RatePrice(
    val originCurrency: String,
    val localCurrency: String,
    val originValue: Double,
    val localValue: Double,
    val code: String? = null,
    val description: String? = null,
    val value: String? = null
) {

    companion object {
        const val RATE_PRICE_CODE_TRIP_INSURANCE = "RATE_PRICE_CODE_TRIP_INSURANCE"
    }

    fun getCurrencyType(): CurrencyType? = originCurrency.getEnumValue<CurrencyType>()

    /**
     * Converts a multi-room RatePrice to a RatePrice per room.
     */
    fun getRatePerRoom(rooms: Int): RatePrice = copy(
        originValue = originValue / rooms,
        localValue = localValue / rooms
    )
}

/**
 * Utility to format the price for display based on the given
 * [currencyFormatter]
 *
 * This is used for MARSHA & EAPI Only because the totals include all rooms
 *
 * @param numberOfRooms to split this cost between -- will display based on the room price when >1
 * @param additionalCost to be shown that has the same currency as this [RatePrice.originCurrency]
 *          added AFTER the division
 */
fun RatePrice.getMultiRoomFormattedDisplay(
    currencyFormatter: DecimalFormat,
    additionalCost: Double? = null,
    numberOfRooms: Int = 1
): String = (originValue / numberOfRooms + additionalCost.getOrDefault())
    .getFormattedDisplay(currencyFormatter, originCurrency)

/**
 * Utility to format the price for display based on the given
 * [currencyFormatter]
 *
 * With DTT & ACRS the totals now come back for 1 Room no longer need to do division.
 *
 * @param additionalCost to be shown that has the same currency as this [RatePrice.originCurrency]
 *          added
 */
fun RatePrice.getFormattedDisplay(
    currencyFormatter: DecimalFormat,
    additionalCost: Double? = null
): String = (originValue + additionalCost.getOrDefault())
    .getFormattedDisplay(currencyFormatter, originCurrency)

/**
 * Utility to grab the average nightly cash rate from the list of rate amounts. Can return null if not found.
 * Will check for the total cash upgrade rate if nightly rate is not present.
 */
fun AndroidHotelRoomRate.RateModes.getAverageNightlyRate(): RatePrice? =
    androidHotelRoomRateModesCash?.averageNightlyRatePerUnit?.androidRateAmountCash?.amount?.androidDttMonetaryAmount?.toRatePrice()
        ?: androidHotelRoomRateModesPointsPlusCashUpgrade?.pointsPlusCashUpgradePerUnit?.androidRateAmountCashAndPoints?.amount?.androidDttMonetaryAmount?.toRatePrice()
        ?: androidHotelRoomRateModesCashAndPoints?.cashAndPointsPerUnit?.androidRateAmountCashAndPoints?.amount?.androidDttMonetaryAmount?.toRatePrice()

/**
 * Looks at the rate amount provided and returns a `RatePrice` if the amount is not null.
 * TODO APP-41395 Check if all fields are needed as we are not getting both back from DTT
 */
fun AndroidDttMonetaryAmount.toRatePrice(): RatePrice =
    RatePrice(
        localCurrency = currency.getOrDefault(),
        originCurrency = currency.getOrDefault(),
        originValue = formatToDecimalPlaces(
            amount as? Int,
            decimalPoint
        ),
        localValue = formatToDecimalPlaces(
            amount as? Int,
            decimalPoint
        ),
        //Code and Description are null as not returned in DTT Monetary Amount
        code = null,
        description = null
    )

/**
 * Looks at the subtotal rate amount provided converts to total rate and returns a `RatePrice` if the amount is not
 * null.
 */
fun AndroidDttMonetaryAmount.toTotalRatePrice(numberOfRooms: Int): RatePrice {
    val subtotalAmount = formatToDecimalPlaces(amount as? Int, decimalPoint).toInt()
    val totalAmount = (subtotalAmount * numberOfRooms).toDouble()
    return RatePrice(
        localCurrency = currency.getOrDefault(),
        originCurrency = currency.getOrDefault(),
        originValue = totalAmount,
        localValue = totalAmount,
        //Code and Description are null as not returned in DTT Monetary Amount
        code = null,
        description = null
    )
}

/**
 * Looks at the rate amount provided converts to daily rate and returns a `RatePrice` if the amount is not null.
 * TODO APP-41395 Check if all fields are needed as we are not getting both back from DTT
 */
fun AndroidDttMonetaryAmount.toDailyRatePrice(numberOfNights: Int): RatePrice {
    val dailyAmount = (amount as? Int)?.div(numberOfNights)
    return RatePrice(
        localCurrency = currency.getOrDefault(),
        originCurrency = currency.getOrDefault(),
        originValue = formatToDecimalPlaces(
            dailyAmount,
            decimalPoint
        ),
        localValue = formatToDecimalPlaces(
            dailyAmount,
            decimalPoint
        ),
        //Code and Description are null as not returned in DTT Monetary Amount
        code = null,
        description = null
    )
}

/**
 * Utility to convert a [CommerceCartProductTypeHotelRoom.FeeDetail] to [RatePrice] object.
 * Used in DTT UXL carts.
 */
fun AndroidCommerceCartProductHotelRoom.FeeDetail.toRatePrice() = RatePrice(
    localCurrency = amount?.androidDttMonetaryAmount?.currency.getOrDefault(),
    originCurrency = amount?.androidDttMonetaryAmount?.currency.getOrDefault(),
    originValue = formatToDecimalPlaces(
        amount?.androidDttMonetaryAmount?.amount as? Int,
        amount?.androidDttMonetaryAmount?.decimalPoint
    ),
    localValue = formatToDecimalPlaces(
        amount?.androidDttMonetaryAmount?.amount as? Int,
        amount?.androidDttMonetaryAmount?.decimalPoint
    ),
    code = code,
    description = description
)

/**
 * Format value to double with decimal
 */
fun formatToDecimalPlaces(originalValue: Int?, places: Int?): Double {
    if (originalValue == null || places == null) {
        return Convert.ERROR_VALUE.toDouble()
    }
    val factor = 10.0.pow(places.toDouble())
    return originalValue.toDouble() / factor
}
