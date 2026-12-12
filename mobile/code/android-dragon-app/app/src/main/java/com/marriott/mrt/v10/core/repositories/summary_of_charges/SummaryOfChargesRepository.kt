package com.marriott.mrt.v10.core.repositories.summary_of_charges

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyMixedRateModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyPointsRateModel
import com.marriott.mrt.v10.core.persistence.models.carts.NightlyRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getMultiRoomFormattedDisplay
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import java.text.DecimalFormat
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors and modifiers for summary of charges
 */
@Singleton
class SummaryOfChargesRepository @Inject constructor(
    private val exchangeRateRepository: ExchangeRateRepository,
    private val dateResolver: MRTDateResolver,
    private val contentResolver: MRTContentResolver,
    private val grandTotalFormatter: SummaryOfChargesGrandTotalFormatter,
) {
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }

    private val pointsSuffix by lazy {
        contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
    }

    fun getGrandTotalText(
        booking: BookingModel,
        totalAmount: RatePrice?,
        pointsPrice: RatePointsPrice?,
        isForBookNowButton: Boolean = false,
    ): String = grandTotalFormatter.getGrandTotalText(
        booking = booking,
        totalAmount = totalAmount,
        pointsPrice = pointsPrice,
        isForBookNowButton = isForBookNowButton,
    )

    /**
     * Create list of [SummaryOfChargesUiItem] making up the summary of charges in the order below
     *      Nightly Breakdown (Cash, Points, Mixed Rates)
     *      Non Room Products if any chosen
     *      Fees Including Mandatory Fees if exists
     *      Taxes
     *      Total Per Room if MRB
     *      Grand Total
     *      Preferred Currency if different from Hotel Currency
     */
    suspend fun createSummaryOfCharges(
        booking: BookingModel,
        cart: CartModel,
    ): List<SummaryOfChargesUiItem> {
        val content = mutableListOf<SummaryOfChargesUiItem>()

        // nightly breakdown
        content += mutableListOf<SummaryOfChargesUiItem>().apply {
            cart.nightlyRates.forEach { nightlyRate ->
                getNightlyBreakdownText(nightlyRateModel = nightlyRate)?.let {
                    add(it)
                }
            }
        }

        // Add NRPs
        content += getNonRoomProductItems(
            cart = cart
        )

        // Add Fees
        content += getFeeTileItems(
            cart = cart
        )

        // Add Taxes
        content += getTaxesAndFees(
            cart = cart,
            booking = booking
        )

        // Add Total per room If MRB
        val totalPerRoomItem = getTotalPerRoom(
            cart = cart,
            booking = booking
        )
        val isTotalPerRoomDisplayed = totalPerRoomItem != null
        totalPerRoomItem?.let { totalPerRoom ->
            content += totalPerRoom
        }
        // Add Grand total row
        // We SHOULD always have total but in error cases dont show total
        // TODO: APP-36431 Error Handling
        createBookingTotalPriceTileItem(
            booking = booking,
            cart = cart,
            isTotalPerRoomDisplayed = isTotalPerRoomDisplayed,
        ).let { grandTotal ->
            content += grandTotal
        }

        // Add Preferred Currency (if different from hotel currency)
        getPreferredCurrency(
            booking = booking,
            cart = cart
        )?.let { preferredCurrency ->
            content += preferredCurrency
        }

        return content
    }

    /**
     * Gets the nightly breakdown for the Summary of Charges including the date and the rate
     * which can be a Cash rate, Points rate, or Mixed Cash and Points Rate
     *
     * @return [SummaryOfChargesUiItem] this will either be a [SummaryOfChargesUiItem.RateSplit] for cash or [SummaryOfChargesUiItem.RateSplitDiscount]
     *         for points and mixed rates
     */
    private fun getNightlyBreakdownText(nightlyRateModel: NightlyRateModel): SummaryOfChargesUiItem? = when {
        nightlyRateModel.cashRate != null -> {
            getCashNightlyBreakdown(
                date = nightlyRateModel.date,
                cashRate = nightlyRateModel.cashRate
            )
        }

        nightlyRateModel.pointsRate != null -> {
            getPointsNightlyBreakdown(
                date = nightlyRateModel.date,
                pointsRate = nightlyRateModel.pointsRate
            )
        }

        nightlyRateModel.mixedRate != null -> {
            getMixedRateNightlyBreakdown(
                date = nightlyRateModel.date,
                mixedRate = nightlyRateModel.mixedRate
            )
        }

        else -> {
            null // This should never happen
        }
    }

    /**
     * Converts Cash Rate into [SummaryOfChargesUiItem.RateSplit]
     */
    private fun getCashNightlyBreakdown(date: String, cashRate: RatePrice): SummaryOfChargesUiItem.RateSplit =
        SummaryOfChargesUiItem.RateSplit(
            label = dateFormatter.format(dateResolver.genericDateParse(date) ?: Date()),
            rate = cashRate.getFormattedDisplay(decimalFormatter)
        )

    /**
     * Converts Mixed Cash & Points Rates to [SummaryOfChargesUiItem.RateSplitDiscount]
     */
    private fun getMixedRateNightlyBreakdown(
        date: String,
        mixedRate: NightlyMixedRateModel
    ): SummaryOfChargesUiItem.RateSplitDiscount {
        val originalMixedRateAmount = mutableListOf<String>().apply {
            mixedRate.cashRate?.getFormattedDisplay(decimalFormatter)?.let { add(it) }
            mixedRate.points?.getFormattedPointsDisplay(decimalFormatterBigNumber, pointsSuffix)
                ?.let { add(it) }
        }.joinToString(" + ")

        val originalMixedRateAmountContentDescription = contentResolver.getString(
            R.string.SUMMARY_CHARGES_CURRENT_PRICE_ALT_TEXT,
            originalMixedRateAmount
        )

        /**
         * Currently for Mixed Rates there is no discount this is used for Points Rates where
         * user has free nights or FNAs. Therefore, Discount Reason is set to min value as there is
         * no discount and other discount and actual fields are null as the original rate is
         * all that is needed.
         */
        return SummaryOfChargesUiItem.RateSplitDiscount(
            date = dateFormatter.format(dateResolver.genericDateParse(date) ?: Date()),
            originalRate = originalMixedRateAmount,
            originalRateContentDescription = originalMixedRateAmountContentDescription,
            discountReason = Int.MIN_VALUE,
            discountAmount = null,
            discountAmountContentDescription = null,
            actualAmountLabel = null,
            actualAmount = null,
            actualAmountContentDescription = null
        )
    }

    /**
     * Converts a Points Rate to [SummaryOfChargesUiItem.RateSplitDiscount]
     */
    private fun getPointsNightlyBreakdown(
        date: String,
        pointsRate: NightlyPointsRateModel
    ): SummaryOfChargesUiItem.RateSplitDiscount {
        val originalPointsAmount = pointsRate.originalPoints?.getFormattedPointsDisplay(
            decimalFormatterBigNumber,
            pointsSuffix
        ).getOrDefault()

        val fnaTopOff = pointsRate.fnaTopOff?.zeroOrNegativeToNull()

        val actualPointsAmount = fnaTopOff?.getFormattedPointsDisplay(
            decimalFormatterBigNumber,
            pointsSuffix
        )

        val actualPointsAmountLabel =
            fnaTopOff?.let {
                contentResolver.getString(R.string.SUMMARY_CHARGES_UPGRADE_COST)
            }

        val discountReason = when {
            pointsRate.isFreeNight == true -> R.string.SUMMARY_CHARGES_DISCOUNT_FREE_NIGHT
            pointsRate.isFreeNightAward == true -> R.string.SUMMARY_CHARGES_DISCOUNT_AWARD_USED
            else -> Int.MIN_VALUE
        }

        val discountPointsAmount = getDiscountedPointsAmountText(pointsRate)

        val originalPointsAmountContentDescription = contentResolver.getString(
            if (discountPointsAmount != null) {
                R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT
            } else {
                R.string.SUMMARY_CHARGES_CURRENT_PRICE_ALT_TEXT
            },
            originalPointsAmount
        )

        val actualPointsAmountContentDescription: String? = actualPointsAmount?.let {
            contentResolver.getString(R.string.SUMMARY_CHARGES_ACTUAL_PRICE_ALT_TEXT, it)
        }

        val discountPointsAmountContentDescription: String? = discountPointsAmount?.let {
            contentResolver.getString(R.string.SUMMARY_CHARGES_DISCOUNT_ALT_TEXT, it)
        }

        return SummaryOfChargesUiItem.RateSplitDiscount(
            date = dateFormatter.format(dateResolver.genericDateParse(date) ?: Date()),
            originalRate = originalPointsAmount,
            originalRateContentDescription = originalPointsAmountContentDescription,
            discountReason = discountReason,
            discountAmount = discountPointsAmount,
            discountAmountContentDescription = discountPointsAmountContentDescription,
            actualAmountLabel = actualPointsAmountLabel,
            actualAmount = actualPointsAmount,
            actualAmountContentDescription = actualPointsAmountContentDescription
        )
    }

    /**
     * Get the discounted points rate text for Points Rates if there is a Free Night or FNA applied
     */
    private fun getDiscountedPointsAmountText(pointsRate: NightlyPointsRateModel): String? {
        return when {
            pointsRate.isFreeNight == true -> {
                pointsRate.originalPoints
            }

            pointsRate.isFreeNightAward == true -> {
                pointsRate.originalPoints?.minus(pointsRate.fnaTopOff.getOrDefault())
            }

            else -> null
        }?.getFormattedPointsDisplay(decimalFormatterBigNumber, pointsSuffix)
    }

    /**
     * Get a list of the [SummaryOfChargesUiItem.RateSplit] items one for each non-room product associated with the reservation
     */
    private fun getNonRoomProductItems(
        cart: CartModel
    ): List<SummaryOfChargesUiItem.RateSplit> = cart.nonRoomProducts.flatMap { entry ->
        // Calculate rate if nonRoomProduct cost is greater than 0, otherwise display 'Included' text
        entry.value.map { product ->
            val nrpRate = if (product.getNrpRate()?.originValue.isGreaterThan(0.0) == true) {
                product.getNrpRate()?.getFormattedDisplay(
                    currencyFormatter = decimalFormatter
                )
            } else {
                contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
            }

            // create rate/label item
            SummaryOfChargesUiItem.RateSplit(
                label = product.name.orEmpty(),
                rate = nrpRate.orEmpty()
            )
        }
    }

    /**
     * Get a list of the [SummaryOfChargesUiItem.RateSplit] items one for each fees associated with the reservation
     */
    private fun getFeeTileItems(
        cart: CartModel
    ): List<SummaryOfChargesUiItem.RateSplit> =
        cart.fees.map {
            /**
             * For DTT we do not want to do division for number of rooms as the fees come for
             * just 1 room.
             */
            val rate = it.getFormattedDisplay(
                currencyFormatter = decimalFormatter
            )

            SummaryOfChargesUiItem.RateSplit(
                label = it.description.orEmpty(),
                rate = rate
            )
        }

    /**
     * Get Taxes and Fees [SummaryOfChargesUiItem.RateSplit] Item
     */
    private fun getTaxesAndFees(cart: CartModel, booking: BookingModel): SummaryOfChargesUiItem.RateSplit =
        if (cart.totalTaxesAndFees != null && cart.totalTaxesAndFees.originValue > 0) {
            SummaryOfChargesUiItem.RateSplit(
                label = contentResolver.getString(
                    R.string.RESERVATION_REVIEW_ESTIMATED_TAXES_AND_FEES
                ),
                rate = cart.totalTaxesAndFees.getMultiRoomFormattedDisplay(
                    currencyFormatter = decimalFormatter,
                    numberOfRooms = booking.search.numberOfRooms
                )
            )
        } else {
            // No T&F show Included instead of 0
            SummaryOfChargesUiItem.RateSplit(
                label = contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                rate = contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
            )
        }

    /**
     * Get the total per room [SummaryOfChargesUiItem.RateSplit] item if multi room booking
     */
    private fun getTotalPerRoom(cart: CartModel, booking: BookingModel): SummaryOfChargesUiItem.RateSplit? =
        if (booking.search.isMultiRoom() && cart.grandTotalRate != null) {
            val formattedPricePerRoom = getPricePerRoomText(
                cart = cart,
                booking = booking,
                totalAmount = cart.grandTotalRate,
                pointsPrice = cart.grandTotalPointsRate
            )
            SummaryOfChargesUiItem.RateSplit(
                label = contentResolver.getString(
                    R.string.SUMMARY_CHARGES_PRICE_PER_ROOM,
                    cart.numOfItems ?: booking.search.numberOfRooms
                ),
                rate = formattedPricePerRoom,
                isDividerVisible = true,
                isAlternateStyle = true
            )
        } else {
            null
        }

    /**
     * Get total per room text for the summary of charges section in the hotel currency.
     */
    private fun getPricePerRoomText(
        cart: CartModel,
        booking: BookingModel,
        totalAmount: RatePrice,
        pointsPrice: RatePointsPrice?,
    ): String {
        val numOfRooms = if (cart.numOfItems == null || cart.numOfItems == 0) {
            booking.search.numberOfRooms
        } else {
            cart.numOfItems
        }

        /**
         * Check to see if this is a points or mixed rate because DTT returns 0 for points even
         * when the rate is a cash only rate.
         */
        val pointsPerRoom = if (
            booking.isBookingWithPoints() ||
            booking.isBookingWithCashAndPoints() ||
            booking.isBookingRedemptionWithPointsUpgrade()
        ) {
            pointsPrice?.points?.div(numOfRooms)
        } else {
            null
        }

        val pointsString = pointsPerRoom?.getFormattedPointsDisplay(
            pointsFormatter = decimalFormatterBigNumber,
            suffix = pointsSuffix
        )

        val amountString = totalAmount.getMultiRoomFormattedDisplay(
            currencyFormatter = decimalFormatter,
            numberOfRooms = numOfRooms
        )

        val onlyPoints = pointsPerRoom != null && totalAmount.originValue <= 0
        val onlyCash = pointsPerRoom == null && totalAmount.originValue > 0

        return when {
            onlyPoints -> pointsString.orEmpty()
            onlyCash -> amountString
            else -> "$pointsString\n+$amountString" // Mixed Rate
        }
    }

    /**
     * Returns a [SummaryOfChargesUiItem.TotalPrice] that includes the views for the grand total.
     * It will be displayed in the hotel's default currency.
     *
     * @param booking Booking Model
     * @param cart Cart Model
     * @param isTotalPerRoomDisplayed true if MRB and total per room is showing don't show divider as it is shown above total per room
     */
    private fun createBookingTotalPriceTileItem(
        booking: BookingModel,
        cart: CartModel,
        isTotalPerRoomDisplayed: Boolean,
    ): SummaryOfChargesUiItem.TotalPrice {
        val displayText = grandTotalFormatter.getGrandTotalText(
            booking = booking,
            totalAmount = cart.grandTotalRate,
            pointsPrice = cart.grandTotalPointsRate,
        )

        val pointsBeforeDiscount = getPointsBeforeDiscount(
            cart = cart,
            numberOfRooms = booking.search.numberOfRooms
        )
        val pointsBeforeDiscountContentDescription: String? = pointsBeforeDiscount?.let { points ->
            contentResolver.getString(R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT, points)
        }

        return SummaryOfChargesUiItem.TotalPrice(
            description = contentResolver.getString(
                R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
            ),
            pointsBeforeDiscount = pointsBeforeDiscount,
            pointsBeforeDiscountContentDescription = pointsBeforeDiscountContentDescription,
            amount = displayText,
            isDividerVisible = !isTotalPerRoomDisplayed
        )
    }

    /**
     * Get the points value before discount if free nights or FNAs applied
     */
    private fun getPointsBeforeDiscount(cart: CartModel, numberOfRooms: Int): String? {
        /**
         * Using grand total points which is the amount shown as the total to the user
         * this number has the free nights and or fnas already taken out
         */
        var pointsBeforeDiscount = cart.grandTotalPointsRate?.points.getOrDefault()

        cart.nightlyRates.forEach { nightlyRate ->
            when {
                // Add The Free Night Points to the total
                nightlyRate.pointsRate?.isFreeNight == true -> {
                    pointsBeforeDiscount += numberOfRooms * (nightlyRate.pointsRate.originalPoints.getOrDefault())
                }

                nightlyRate.pointsRate?.isFreeNightAward == true -> {
                    pointsBeforeDiscount += nightlyRate.pointsRate.originalPoints.getOrDefault()
                        .minus(nightlyRate.pointsRate.fnaTopOff.getOrDefault())
                }
            }
        }

        if (pointsBeforeDiscount == cart.grandTotalPointsRate?.points.getOrDefault()) {
            return null // do NOT display original points price if there were no discounts
        }

        return pointsBeforeDiscount.zeroOrNegativeToNull()?.getFormattedPointsDisplay(
            decimalFormatterBigNumber,
            pointsSuffix
        )
    }

    /**
     * Get Preferred Currency [SummaryOfChargesUiItem.RateSplitInfo] if currency is different than hotels currency
     */
    private suspend fun getPreferredCurrency(
        booking: BookingModel,
        cart: CartModel
    ): SummaryOfChargesUiItem.RateSplitInfo? {
        // Add Preferred Currency If different than hotel currency
        val showPreferredCurrencyConversion =
            !booking.search.isPreferredCurrencySameAsHotel(
                cart.grandTotalRate?.originCurrency.getOrDefault()
            )

        return if (showPreferredCurrencyConversion) {
            cart.grandTotalRate?.let { totalAmount ->
                getPreferredCurrencyTotalText(
                    booking = booking,
                    totalAmount = totalAmount
                )?.let {
                    SummaryOfChargesUiItem.RateSplitInfo(
                        label = contentResolver.getString(
                            R.string.SUMMARY_CHARGES_PREFERRED_CURRENCY
                        ),
                        rate = it
                    )
                }
            }
        } else {
            null
        }
    }

    /**
     * Get grand total text in the user's preferred currency for the summary of charges section.
     *
     * @param booking
     * @param totalAmount grand-total from CartModel's rate amounts
     * @return total string value
     */
    private suspend fun getPreferredCurrencyTotalText(
        booking: BookingModel,
        totalAmount: RatePrice
    ): String? = booking.search.currencyCode?.let { preferredCurrency ->
        val convertedPrice =
            exchangeRateRepository.convertRatePrice(totalAmount, preferredCurrency)
        if (convertedPrice.originValue > 0.0) {
            convertedPrice.getFormattedDisplay(decimalFormatter)
        } else {
            null
        }
    }
}
