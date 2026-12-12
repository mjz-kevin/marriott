package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_PRICING_SUMMARY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getMultiRoomFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getNightlyBreakdownText
import com.marriott.mrt.v10.core.persistence.models.reservation.getOriginalPointsPriceAmount
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesTileView
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import kotlin.collections.forEach

private const val SKELETON_WIDTH_FRACTION_MEDIUM = 0.5f
private const val SKELETON_WIDTH_FRACTION_NARROW = 0.7f

/**
 * Used to determine and display the summary of charges for this reservation in hotel currency.
 * Consists of a per room nightly breakdown of the rates and any taxes / fees associated with the booking.
 *
 * This is the Compose version, migrated from the XML-based [ReviewReservationSummaryOfChargesItem].
 */
class ReviewReservationSummaryOfChargesItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationSummaryOfChargesState>(),
    ReviewReservationDependencyProvider by dependencies {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val segmentDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationSummaryOfChargesContent(
            viewState = viewState,
            processIntent = processIntent,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                cartsRepository.cartFlow.distinctUntilChangedBy {
                    it?.id.hashCode().toString() + it?.totalTaxesAndFees.hashCode().toString() +
                        it?.grandTotalRate.hashCode().toString() + it?.grandTotalPointsRate.hashCode().toString()
                },
                productRateDetailsFlow.distinctUntilChangedBy { it?.rateSegments },
                bookingRepository.booking().distinctUntilChanged()
            ) { cartModel, productDetails, booking ->
                Triple(cartModel, productDetails, booking)
            }.collectLatest {
                setInitialized(false)
                val cart = it.first
                val productRateDetails = it.second
                if (cart == null || productRateDetails == null) {
                    showSkeletonLoader()
                    return@collectLatest
                }
                updateSummaryOfCharges(cart, productRateDetails, it.third)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationSummaryOfChargesState()

    private var summaryOfChargesList: List<SummaryOfChargesUiItem> = emptyList()

    fun getSummaryOfChargesListItems(): List<SummaryOfChargesUiItem> = summaryOfChargesList

    /**
     * Function to build the summary of charges list in Hotel Currency.
     */
    suspend fun buildSummaryOfCharges(
        booking: BookingModel,
        cart: CartModel,
        productDetails: ProductRateDetailsModel
    ): List<SummaryOfChargesUiItem> = buildSummaryOfChargesUi(booking, cart, productDetails)

    suspend fun buildSummaryOfChargesUi(
        booking: BookingModel,
        cart: CartModel,
        productDetails: ProductRateDetailsModel
    ): List<SummaryOfChargesUiItem> = if (dttBookingUtils.isDTTEnabled(booking)) {
        summaryOfChargesRepository.createSummaryOfCharges(
            booking = booking,
            cart = cart,
        )
    } else {
        getBreakdown(
            cart = cart,
            booking = booking,
            productDetails = productDetails
        )
    }

    private suspend fun getBreakdown(
        cart: CartModel,
        booking: BookingModel,
        productDetails: ProductRateDetailsModel
    ): List<SummaryOfChargesUiItem> {
        val content = mutableListOf<SummaryOfChargesUiItem>()

        content += buildNightlyBreakdown(productDetails)

        content += getFeeTileItems(cart, booking)

        content += if (cart.totalTaxesAndFees != null) {
            SummaryOfChargesUiItem.RateSplit(
                contentResolver.getString(
                    R.string.RESERVATION_REVIEW_ESTIMATED_TAXES_AND_FEES
                ),
                cart.totalTaxesAndFees.getMultiRoomFormattedDisplay(
                    decimalFormatter, numberOfRooms = booking.search.numberOfRooms
                )
            )
        } else {
            SummaryOfChargesUiItem.RateSplit(
                contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
            )
        }

        val totalPerRoomItem =
            if (booking.search.isMultiRoom() && cart.grandTotalRate != null) {
                val formattedPricePerRoom = getPricePerRoomText(
                    booking,
                    cart.grandTotalRate,
                    cart.grandTotalPointsRate
                )
                SummaryOfChargesUiItem.RateSplit(
                    label = contentResolver.getString(
                        R.string.SUMMARY_CHARGES_PRICE_PER_ROOM,
                        booking.search.numberOfRooms
                    ),
                    rate = formattedPricePerRoom,
                    isDividerVisible = true,
                    isAlternateStyle = true
                )
            } else {
                null
            }
        totalPerRoomItem?.let { content += it }
        val isLineDisplayed = totalPerRoomItem != null

        cart.grandTotalRate?.let { total ->
            val showPreferredCurrencyConversion =
                !booking.search.isPreferredCurrencySameAsHotel(
                    total.originCurrency
                )
            content += getGrandTotal(
                booking, total, cart, productDetails, isLineDisplayed,
                showPreferredCurrencyConversion
            )
        }

        return content
    }

    private fun getFeeTileItems(
        cart: CartModel,
        booking: BookingModel
    ): List<SummaryOfChargesUiItem.RateSplit> = mutableListOf<SummaryOfChargesUiItem.RateSplit>().apply {
        val genericFees = cart.fees.map {
            SummaryOfChargesUiItem.RateSplit(
                label = it.description.orEmpty(),
                rate = it.getMultiRoomFormattedDisplay(
                    currencyFormatter = decimalFormatter,
                    numberOfRooms = booking.search.numberOfRooms
                )
            )
        }
        addAll(genericFees)

        cart.defaultCharge?.let {
            add(
                SummaryOfChargesUiItem.RateSplit(
                    label = it.description.orEmpty(),
                    rate = it.getMultiRoomFormattedDisplay(
                        currencyFormatter = decimalFormatter,
                        numberOfRooms = booking.search.numberOfRooms
                    )
                )
            )
        }

        cart.defaultServiceCharge?.let {
            add(
                SummaryOfChargesUiItem.RateSplit(
                    label = it.description.orEmpty(),
                    rate = it.getMultiRoomFormattedDisplay(
                        currencyFormatter = decimalFormatter,
                        numberOfRooms = booking.search.numberOfRooms
                    )
                )
            )
        }
    }

    private suspend fun getGrandTotal(
        booking: BookingModel,
        total: RatePrice,
        cart: CartModel,
        productDetails: ProductRateDetailsModel,
        isLineDisplayed: Boolean,
        showPreferredCurrencyConversion: Boolean,
    ): List<SummaryOfChargesUiItem> = mutableListOf<SummaryOfChargesUiItem>().apply {
        val displayText = summaryOfChargesRepository.getGrandTotalText(
            booking = booking,
            totalAmount = total,
            pointsPrice = cart.grandTotalPointsRate,
        )

        val fnaAppliedToNights: List<String> =
            if (dttBookingUtils.isDTTEnabled(booking)) {
                cart.nightlyRates.filter { it.pointsRate?.isFreeNightAward == true }
                    .map { it.date }
            } else {
                productDetails.rateSegments.filter { it.isFreeNight }
                    .map { it.startDate }
            }

        val pointsBeforeDiscount = productDetails.rateSegments.getOriginalPointsPriceAmount(
            decimalFormatterBigNumber,
            contentResolver,
            cart.grandTotalPointsRate,
            booking.search.numberOfRooms,
            fnaAppliedToNights
        )
        val pointsBeforeDiscountContentDescription: String? = pointsBeforeDiscount?.let {
            contentResolver.getString(R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT, it)
        }
        add(
            SummaryOfChargesUiItem.TotalPrice(
                description = contentResolver.getString(
                    R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
                ),
                pointsBeforeDiscount = pointsBeforeDiscount,
                pointsBeforeDiscountContentDescription = pointsBeforeDiscountContentDescription,
                amount = displayText,
                isDividerVisible = !isLineDisplayed
            )
        )

        if (showPreferredCurrencyConversion) {
            getPreferredCurrencyTotalText(booking, total, exchangeRateRepository)?.let {
                val preferredCurrencyTile = SummaryOfChargesUiItem.RateSplitInfo(
                    label = contentResolver.getString(
                        R.string.SUMMARY_CHARGES_PREFERRED_CURRENCY
                    ),
                    rate = it
                )
                add(preferredCurrencyTile)
            }
        }
    }

    private suspend fun updateSummaryOfCharges(
        cart: CartModel,
        productRateDetailsModel: ProductRateDetailsModel,
        booking: BookingModel
    ) {
        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_PRICING_SUMMARY
        )
        val summaryOfCharges = buildSummaryOfChargesUi(booking, cart, productRateDetailsModel)
        summaryOfChargesList = summaryOfCharges

        updateState {
            copy(
                chargesListItems = summaryOfCharges,
                isLoading = false
            )
        }
        CrashReporter.endTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_PRICING_SUMMARY
        )

        logInfo(
            methodName = "updateBalancesPricingSummaryAndRoomPreferences",
            message = "Summary of Charges Updated - Book Now Enabled",
            booking = booking
        )
    }

    private fun showSkeletonLoader() = updateState {
        copy(
            chargesListItems = emptyList(),
            isLoading = true
        )
    }

    private fun getPricePerRoomText(
        booking: BookingModel,
        totalAmount: RatePrice,
        pointsPrice: RatePointsPrice?,
    ): String {
        val pointsPerRoom = pointsPrice?.points?.getAveragePerRoom(booking)
        val pointsSuffix =
            contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
        val pointsString = pointsPerRoom?.getFormattedPointsDisplay(
            decimalFormatterBigNumber,
            pointsSuffix
        )

        val amountString = totalAmount.getMultiRoomFormattedDisplay(
            currencyFormatter = decimalFormatter,
            numberOfRooms = booking.search.numberOfRooms
        )

        val onlyPoints = pointsPerRoom != null && totalAmount.originValue <= 0
        val onlyCash = pointsPerRoom == null && totalAmount.originValue > 0
        return when {
            onlyPoints -> pointsString.orEmpty()
            onlyCash -> amountString
            else -> "$pointsString\n+$amountString"
        }
    }

    private suspend fun getPreferredCurrencyTotalText(
        booking: BookingModel,
        totalAmount: RatePrice,
        exchangeRateRepository: ExchangeRateRepository
    ): String? = booking.search.currencyCode?.let { preferredCurrency ->
        val convertedPrice =
            exchangeRateRepository.convertRatePrice(totalAmount, preferredCurrency)
        if (convertedPrice.originValue > 0.0) {
            convertedPrice.getFormattedDisplay(decimalFormatter)
        } else {
            null
        }
    }

    private fun buildNightlyBreakdown(
        productDetails: ProductRateDetailsModel,
    ): MutableList<SummaryOfChargesUiItem> = mutableListOf<SummaryOfChargesUiItem>().apply {
        productDetails.rateSegments.forEach { rateSegment ->
            val tileItem = rateSegment.getNightlyBreakdownText(
                decimalFormatter,
                decimalFormatterBigNumber,
                dateResolver,
                segmentDateFormatter,
                contentResolver,
                rateSegment.rateProductAmount
            )
            add(
                SummaryOfChargesUiItem.RateSplitDiscount(
                    date = tileItem.date,
                    discountReason = tileItem.discountReason,
                    originalRate = tileItem.originalRate,
                    originalRateContentDescription = tileItem.originalRateContentDescription,
                    discountAmount = tileItem.discountAmount,
                    discountAmountContentDescription = tileItem.discountAmountContentDescription,
                    actualAmountLabel = tileItem.actualAmountLabel,
                    actualAmount = tileItem.actualAmount,
                    actualAmountContentDescription = tileItem.actualAmountContentDescription,
                    isDividerVisible = tileItem.isDividerVisible
                )
            )
        }
    }

    private fun Int.getAveragePerRoom(
        booking: BookingModel
    ): Int = this / booking.search.numberOfRooms
}

@Composable
internal fun ReviewReservationSummaryOfChargesContent(
    viewState: ReviewReservationSummaryOfChargesState,
    processIntent: ReviewReservationIntentLambda,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(vertical = generalDimens.space_demi_xlarge)
    ) {
        Text(
            text = stringResource(R.string.RESERVATION_REVIEW_SUMMARY_CHARGES_HEADER_TITLE),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(bottom = generalDimens.space_small)
        )

        if (viewState.isLoading) {
            SummaryOfChargesSkeletonLoader()
        } else {
            viewState.chargesListItems.forEach { item ->
                SummaryOfChargesTileView(
                    item = item,
                    onRateSplitInfoClicked = {
                        processIntent(ReviewReservationIntent.OnRateSplitInfoClicked)
                    },
                )
            }
        }
    }
}

@Composable
private fun SummaryOfChargesSkeletonLoader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge)
    ) {
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_WIDTH_FRACTION_MEDIUM)
                .height(10.dp)
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth(SKELETON_WIDTH_FRACTION_NARROW)
                .padding(top = generalDimens.space_large)
                .height(generalDimens.space_medium)
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_large)
                .height(160.dp)
        )
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_large)
                .height(12.dp)
        )
    }
}

data class ReviewReservationSummaryOfChargesState(
    val chargesListItems: List<SummaryOfChargesUiItem> = emptyList(),
    val isLoading: Boolean = true
)

@MrtPreview
@Composable
private fun ReviewReservationSummaryOfChargesContentPreview() {
    BonvoyTheme {
        ReviewReservationSummaryOfChargesContent(
            viewState = ReviewReservationSummaryOfChargesState(
                chargesListItems = listOf(
                    SummaryOfChargesUiItem.RateSplit(
                        label = "Jan 23 - 24",
                        rate = "349.00 USD"
                    ),
                    SummaryOfChargesUiItem.RateSplitDiscount(
                        date = "Jan 24 - 25",
                        discountReason = R.string.SUMMARY_CHARGES_DISCOUNT_AWARD_USED,
                        originalRate = "35,000 Points",
                        originalRateContentDescription = "35,000 Points original rate",
                        discountAmount = "25,000 Points",
                        discountAmountContentDescription = "25,000 Points discount",
                        actualAmountLabel = "Upgrade Cost",
                        actualAmount = "10,000 Points",
                        actualAmountContentDescription = "10,000 Points actual cost"
                    ),
                    SummaryOfChargesUiItem.RateSplit(
                        label = "Taxes and Fees",
                        rate = "45.00 USD"
                    ),
                    SummaryOfChargesUiItem.TotalPrice(
                        description = "Total Stay",
                        amount = "394.00 USD"
                    ),
                    SummaryOfChargesUiItem.RateSplitInfo(
                        label = "Estimated Total in Preferred Currency",
                        rate = "2,888.73 USD"
                    )
                ),
                isLoading = false
            ),
            processIntent = {}
        )
    }
}
