package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_STAY_INFO_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.isPoints
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviateNumber
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Date

/**
 * Used to determine and display the stay information on ReviewReservation.
 */
class ReviewReservationStayInfoItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationStayInfoState>(),
    ReviewReservationDependencyProvider by dependencies {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private var isMGPSearchModalsEnabled: Boolean =
        FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN.defaultValueAsBoolean
    private var isNRPEnabled: Boolean =
        FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS.defaultValueAsBoolean
    private var isModifyRedesign: Boolean =
        FeatureFlagEntry.MRT_MODIFY_CONFIRM_CHANGES_REDESIGN.defaultValueAsBoolean

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationStayInfoContent(
            viewState = viewState,
            onModifyDateRangeClicked = ::onModifyDateRangeClicked,
            onModifyRoomsAndGuestClicked = ::onModifyRoomsAndGuestClicked,
            onModifyRoomsAndRatesClicked = ::onModifyRoomsAndRatesClicked,
            onCustomizeYourStayClicked = ::onCustomizeYourStayClicked,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            isMGPSearchModalsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN,
            )
            isModifyRedesign = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_MODIFY_CONFIRM_CHANGES_REDESIGN,
            )
            isNRPEnabled = shouldShowNRPs()

            combine(
                cartsRepository.cartFlow.distinctUntilChangedBy {
                    it?.grandTotalRate ?: it?.grandTotalPointsRate
                },
                bookingRepository.booking().distinctUntilChangedBy {
                    it.reservation.roomAddOns.hashCode().toString() +
                        it.roomRate.hashCode().toString() +
                        it.reservation.confirmation.hashCode().toString() +
                        it.reservation.isBookingWithPets().hashCode().toString() +
                        it.reservation.nonRoomProducts.hashCode().toString()
                },
            ) { cart, booking ->
                Pair(cart, booking)
            }.collect {
                val cart = it.first ?: return@collect
                updateStayInfo(cart, it.second)
                updateModifyStayInfo(it.second)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationStayInfoState()

    fun onModifyDateRangeClicked() {
        analytics.trackDatesClick()
        dispatchEvent(
            ReviewReservationEvents.NavigateToModifyDateRangeConfirmationDialog(
                isMGPSearchModalsEnabled,
            ),
        )
    }

    fun onModifyRoomsAndGuestClicked() {
        analytics.trackRoomsAndGuestsClick()
        dispatchEvent(
            ReviewReservationEvents.NavigateToModifyRoomsAndGuestConfirmationDialog(
                isMGPSearchModalsEnabled,
            ),
        )
    }

    fun onModifyRoomsAndRatesClicked() {
        analytics.trackRoomTypeClick()
        dispatchEvent(ReviewReservationEvents.NavigateToModifyRoomsAndRatesDialog)
    }

    fun onCustomizeYourStayClicked() {
        dispatchEvent(ReviewReservationEvents.NavigateToCustomizeYourStay)
    }

    private fun updateStayInfo(cart: CartModel, booking: BookingModel) {
        if (isBookingInProgress()) return
        CrashReporter.startTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_STAY_INFO_CONTENT,
        )
        val stayDatesText = getStayDatesText(
            booking.search.startDate.getOrDefault(),
            booking.search.endDate.getOrDefault(),
        )
        val roomsAndGuestsText = tripsContentProvider.getRoomsGuestsAndPetsLabel(
            rooms = cart.numOfItems ?: booking.search.numberOfRooms,
            guests = booking.search.numberOfGuests,
            isPetsIncluded = booking.reservation.isBookingWithPets(),
        )
        val priceSummaryText = cart.grandTotalRate?.let {
            updatedPriceSummaryText(booking, it)
        }
        val nonRoomProductListText = getNonRoomProductsListText(booking.reservation.nonRoomProducts)

        updateState {
            copy(
                priceSummary = priceSummaryText,
                roomType = booking.roomRate.selectedRate?.roomDescription,
                rateName = booking.roomRate.selectedRate?.productRates?.firstOrNull()?.rateName?.orNull(),
                isModifyingReservation = booking.reservation.isExistingReservation(),
                showModifyRedesignedUI = booking.reservation.isExistingReservation() && isModifyRedesign,
                stayDatesText = stayDatesText,
                roomsAndGuestsText = roomsAndGuestsText,
                nonRoomProductsTitleText = if (isNRPEnabled) {
                    contentResolver.getString(R.string.NON_ROOM_PRODUCTS_TITLE)
                } else {
                    null
                },
                nonRoomProductListText = if (isNRPEnabled) {
                    nonRoomProductListText
                } else {
                    null
                },
            )
        }
        endEmbraceTrackingTimer(booking)
    }

    private fun updateModifyStayInfo(booking: BookingModel) {
        if (isBookingInProgress()) return

        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_STAY_INFO_CONTENT,
        )

        val confirmation: ReservationConfirmationModel = booking.reservation.confirmation ?: run {
            updateModifyStateNull()
            endEmbraceTrackingTimer(booking)
            return
        }

        val oldStayDates: String? = confirmation.oldStartDate?.let { start ->
            confirmation.oldEndDate?.let { end ->
                getStayDatesText(start, end)
            }
        }

        val oldRoomsAndGuests = tripsContentProvider.getRoomsGuestsAndPetsLabel(
            confirmation.oldNumberOfRooms,
            confirmation.oldNumberOfGuests,
            confirmation.oldIsTravelingWithPets,
        )

        val oldRoomType = confirmation.oldRoomDescription?.orNull()

        val oldPriceSummary: String? = confirmation.oldTotalPrice?.let {
            updatedPriceSummaryText(
                startDate = Date(confirmation.oldStartDate.getOrDefault()),
                endDate = Date(confirmation.oldEndDate.getOrDefault()),
                isPoints = confirmation.oldTotalPoints.isPoints,
                total = confirmation.oldTotalPoints?.points?.toDouble()
                    ?: it.originValue,
                ratePrice = it,
            )
        }

        val oldNonRoomProductsList = if (isNRPEnabled) {
            getNonRoomProductsListText(confirmation.oldNonRoomProducts)
        } else {
            null
        }

        updateState {
            copy(
                oldStayDates = oldStayDates,
                oldRoomsAndGuests = oldRoomsAndGuests,
                oldRoomType = oldRoomType,
                oldRateName = confirmation.oldRateDescription?.orNull(),
                oldPriceSummary = oldPriceSummary,
                oldNonRoomProductsList = oldNonRoomProductsList,
            )
        }
        endEmbraceTrackingTimer(booking)
    }

    private fun getNonRoomProductsListText(nrps: List<NonRoomProduct>): String =
        if (nrps.isNotEmpty()) {
            nrps.joinToString(" • ") { it.name.orEmpty() }
        } else {
            contentResolver.getString(R.string.NON_ROOM_PRODUCT_NONE_ADDED_TEXT)
        }

    private suspend fun shouldShowNRPs(): Boolean {
        val booking = bookingRepository.booking().first()
        val productId = booking.roomRate.getRateProductId().orEmpty()
        val propertyId = booking.propertyCode.orEmpty()
        val numOfRooms = booking.search.numberOfRooms
        val isModifyFlow = booking.reservation.isExistingReservation()
        val isGroupsFlow = booking.search.isGroupEventSearch

        val nrpEligible = dttBookingUtils.isNRPEligible(propertyId, numOfRooms, isModifyFlow, isGroupsFlow)

        return productsRepository.getProductExtras(
            productId = productId,
            propertyId = propertyId,
        ).observeProducts().filterTerminalValues().first()
            .successValue()?.nonRoomProducts?.isNotEmpty().getOrDefault() &&
            nrpEligible
    }

    private fun getStayDatesText(start: Long, end: Long): String {
        val startDate = Date(start)
        val endDate = Date(end)
        val nightsCount = startDate.calculateNumberOfNights(endDate)
        val numNightsLabel = contentResolver.getQuantityString(
            R.plurals.CAPITAL_NIGHTS_PLURAL,
            nightsCount,
            nightsCount,
        )
        val stayDate = dateResolver.stayDateFormatter(
            startDate = dateResolver.dateToString(startDate).orEmpty(),
            endDate = dateResolver.dateToString(endDate).orEmpty(),
        )
        return "$stayDate ($numNightsLabel)"
    }

    private fun updatedPriceSummaryText(
        booking: BookingModel,
        totalAmount: RatePrice,
    ): String {
        val totalPoints = booking.roomRate.selectedRate?.productRates?.firstOrNull()
            ?.grandTotalPointsRate?.points?.let { if (it > 0) it else null }

        return updatedPriceSummaryText(
            startDate = Date(booking.search.startDate.getOrDefault()),
            endDate = Date(booking.search.endDate.getOrDefault()),
            isPoints = totalPoints != null,
            total = totalPoints?.toDouble() ?: totalAmount.originValue,
            ratePrice = totalAmount,
        )
    }

    private fun endEmbraceTrackingTimer(booking: BookingModel) {
        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_REVIEW_RES_TIMER,
            timePropertyKey = PROPERTY_TIMER_STAY_INFO_CONTENT,
        )
        logInfo("updateStayInfo", "Stay Info Updated", booking)
    }

    private fun updateModifyStateNull() {
        updateState {
            copy(
                oldStayDates = null,
                oldRoomsAndGuests = null,
                oldRoomType = null,
                oldRateName = null,
                oldPriceSummary = null,
                oldNonRoomProductsList = null,
            )
        }
    }

    private fun updatedPriceSummaryText(
        startDate: Date,
        endDate: Date,
        isPoints: Boolean,
        total: Double,
        ratePrice: RatePrice,
    ): String = if (isPoints) {
        "${
            contentResolver.abbreviateNumber(
                decimalFormatterBigNumber.format(total),
            ).orEmpty()
        } ${contentResolver.getString(R.string.POINTS_STAY)}"
    } else {
        val totalAmount = ratePrice.originValue
        val nightsCount = startDate.calculateNumberOfNights(endDate)
        var avgNightlyPrice: String = contentResolver.abbreviateNumber(
            decimalFormatterBigNumber.format(totalAmount / nightsCount),
        ).orEmpty()
        var totalPrice: String =
            contentResolver.abbreviateNumber(decimalFormatter.format(totalAmount)).orEmpty()

        ratePrice.originCurrency.let {
            avgNightlyPrice += " $it"
            totalPrice += " $it"
        }

        listOf(
            contentResolver.getString(R.string.AVERAGE_CURRENCY_PER_NIGHT, avgNightlyPrice),
            contentResolver.getString(R.string.NIGHTS_DETAIL_YEAR_TOTAL_FORMAT, totalPrice),
        ).joinToString()
    }
}

@Composable
internal fun ReviewReservationStayInfoContent(
    viewState: ReviewReservationStayInfoState,
    onModifyDateRangeClicked: () -> Unit,
    onModifyRoomsAndGuestClicked: () -> Unit,
    onModifyRoomsAndRatesClicked: () -> Unit,
    onCustomizeYourStayClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        if (!viewState.showLegacyModifyUI) {
            StayInformationSection(
                viewState = viewState,
                onModifyDateRangeClicked = onModifyDateRangeClicked,
                onModifyRoomsAndGuestClicked = onModifyRoomsAndGuestClicked,
                onModifyRoomsAndRatesClicked = onModifyRoomsAndRatesClicked,
                onCustomizeYourStayClicked = onCustomizeYourStayClicked,
            )
        }

        if (viewState.showLegacyModifyUI) {
            LegacyModifyReservationSection(viewState = viewState)
        }

        if (viewState.showModifyRedesignedUI) {
            RedesignedModifyReservationSection(
                viewState = viewState,
                onModifyDateRangeClicked = onModifyDateRangeClicked,
                onModifyRoomsAndGuestClicked = onModifyRoomsAndGuestClicked,
                onModifyRoomsAndRatesClicked = onModifyRoomsAndRatesClicked,
                onCustomizeYourStayClicked = onCustomizeYourStayClicked,
            )
        }
    }
}

@Composable
private fun StayInformationSection(
    viewState: ReviewReservationStayInfoState,
    onModifyDateRangeClicked: () -> Unit,
    onModifyRoomsAndGuestClicked: () -> Unit,
    onModifyRoomsAndRatesClicked: () -> Unit,
    onCustomizeYourStayClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_medium),
    ) {
        Text(
            text = stringResource(R.string.RESERVATION_REVIEW_STAY_HEADER_TITLE),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier.padding(
                top = generalDimens.space_demi_xlarge,
                bottom = generalDimens.space_medium,
            ),
        )

        if (viewState.showDates) {
            StayInfoClickableRow(
                text = viewState.stayDatesText.orEmpty(),
                onClick = onModifyDateRangeClicked,
            )
        }

        if (viewState.showGuests) {
            StayInfoClickableRow(
                text = viewState.roomsAndGuestsText.orEmpty(),
                onClick = onModifyRoomsAndGuestClicked,
            )
        }

        if (viewState.showRoomType) {
            StayInfoClickableRow(
                text = viewState.roomType.orEmpty(),
                onClick = onModifyRoomsAndRatesClicked,
            )
        }

        if (viewState.showCustomizeYourStay) {
            viewState.nonRoomProductsTitleText?.let { title ->
                StayInfoClickableRow(
                    text = title,
                    onClick = onCustomizeYourStayClicked,
                    topPadding = generalDimens.space_small,
                )
            }

            viewState.nonRoomProductListText?.let { nrpList ->
                Text(
                    text = nrpList,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.padding(bottom = generalDimens.space_large),
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_medium),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

@Composable
private fun LegacyModifyReservationSection(
    viewState: ReviewReservationStayInfoState,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge),
    ) {
        Text(
            text = stringResource(R.string.CONFIRM_CHANGES_UPDATED_RESERVATION_HEADER_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
        )

        viewState.stayDatesText?.let {
            ModifyInfoText(text = it, alternate = false)
        }
        viewState.roomsAndGuestsText?.let {
            ModifyInfoText(text = it, alternate = false)
        }
        viewState.roomType?.let {
            ModifyInfoText(text = it, alternate = false)
        }
        viewState.rateName?.let {
            ModifyInfoText(text = it, alternate = false)
        }
        viewState.priceSummary?.let {
            ModifyInfoText(text = it, alternate = false)
        }

        Text(
            text = stringResource(R.string.CONFIRM_CHANGES_ORIGINAL_RESERVATION_HEADER_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        )

        viewState.oldStayDates?.let {
            ModifyInfoText(text = it, alternate = true)
        }
        viewState.oldRoomsAndGuests?.let {
            ModifyInfoText(text = it, alternate = true)
        }
        viewState.oldRoomType?.let {
            ModifyInfoText(text = it, alternate = true)
        }
        viewState.oldRateName?.let {
            ModifyInfoText(text = it, alternate = true)
        }
        viewState.oldPriceSummary?.let {
            ModifyInfoText(text = it, alternate = true)
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

@Composable
private fun RedesignedModifyReservationSection(
    viewState: ReviewReservationStayInfoState,
    onModifyDateRangeClicked: () -> Unit,
    onModifyRoomsAndGuestClicked: () -> Unit,
    onModifyRoomsAndRatesClicked: () -> Unit,
    onCustomizeYourStayClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_medium),
    ) {
        if (viewState.datesChanged) {
            ModifyChangeListLink(
                overlineRes = R.string.CONFIRM_CHANGES_MODIFY_DATE_CHANGE,
                header = viewState.stayDatesText,
                previousValue = viewState.oldStayDates,
                onClick = onModifyDateRangeClicked,
            )
        }

        if (viewState.guestsChanged) {
            ModifyChangeListLink(
                overlineRes = R.string.CONFIRM_CHANGES_MODIFY_GUEST_CHANGE,
                header = viewState.roomsAndGuestsText,
                previousValue = viewState.oldRoomsAndGuests,
                onClick = onModifyRoomsAndGuestClicked,
            )
        }

        if (viewState.roomTypeChanged) {
            ModifyChangeListLink(
                overlineRes = R.string.CONFIRM_CHANGES_MODIFY_ROOM_TYPE_CHANGE,
                header = viewState.roomType,
                previousValue = viewState.oldRoomType,
                onClick = onModifyRoomsAndRatesClicked,
            )
        }

        if (viewState.stayCustomized) {
            ModifyChangeListLink(
                overlineRes = R.string.CONFIRM_CHANGES_MODIFY_STAY_CUSTOMIZATION_CHANGE,
                header = viewState.nonRoomProductListText,
                previousValue = viewState.oldNonRoomProductsList,
                onClick = onCustomizeYourStayClicked,
            )
        }

        if (viewState.anyModifications) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_medium),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        }
    }
}

@Composable
private fun ModifyChangeListLink(
    overlineRes: Int,
    header: String?,
    previousValue: String?,
    onClick: () -> Unit,
) {
    val previousLabel = previousValue?.let {
        stringResource(R.string.CONFIRM_CHANGES_PREVIOUS_VALUE, it)
    }

    ListLink(
        type = ListLink.Type.SMALL,
        overline = stringResource(overlineRes),
        header1 = header,
        body = previousLabel,
        autosizeText = false,
        horizontalDivider = false,
        onClick = onClick,
    )
}

@Composable
private fun StayInfoClickableRow(
    text: String,
    onClick: () -> Unit,
    topPadding: Dp = generalDimens.space_medium,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(vertical = topPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            modifier = Modifier.weight(1f),
        )

        Icon(
            painter = painterResource(R.drawable.ic_right_arrow_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier.padding(start = generalDimens.space_large),
        )
    }
}

@Composable
private fun ModifyInfoText(
    text: String,
    alternate: Boolean,
) {
    Text(
        text = text,
        type = Text.Type.BODY,
        textSize = if (alternate) Text.Size.X_SMALL else Text.Size.SMALL,
        colorType = if (alternate) Text.ColorType.ALTERNATE else Text.ColorType.DEFAULT,
        modifier = Modifier.padding(top = generalDimens.space_medium),
    )
}

data class ReviewReservationStayInfoState(
    val rateName: String? = null,
    val stayDatesText: String? = null,
    val roomsAndGuestsText: String? = null,
    val roomType: String? = null,
    val nonRoomProductsTitleText: String? = null,
    val nonRoomProductListText: String? = null,
    val isModifyingReservation: Boolean = false,
    val showModifyRedesignedUI: Boolean = false,
    val priceSummary: String? = null,
    val oldStayDates: String? = null,
    val oldRoomsAndGuests: String? = null,
    val oldRoomType: String? = null,
    val oldRateName: String? = null,
    val oldPriceSummary: String? = null,
    val oldNonRoomProductsList: String? = null,
) {
    val showLegacyModifyUI: Boolean = isModifyingReservation && !showModifyRedesignedUI

    val datesChanged: Boolean get() = isModifyingReservation && (stayDatesText != oldStayDates)
    val guestsChanged: Boolean get() = isModifyingReservation && (roomsAndGuestsText != oldRoomsAndGuests)
    val roomTypeChanged: Boolean get() = isModifyingReservation && (roomType != oldRoomType)
    val stayCustomized: Boolean get() = isModifyingReservation && (nonRoomProductListText != oldNonRoomProductsList)
    val anyModifications: Boolean get() = isModifyingReservation &&
        (datesChanged || guestsChanged || roomTypeChanged || stayCustomized)

    val showDates: Boolean get() = (stayDatesText != null) && !datesChanged
    val showGuests: Boolean get() = (roomsAndGuestsText != null) && !guestsChanged
    val showRoomType: Boolean get() = (roomType != null) && !roomTypeChanged
    val showCustomizeYourStay: Boolean get() = (nonRoomProductListText != null) && !stayCustomized
}

@MrtPreview
@Composable
private fun ReviewReservationStayInfoContentPreview() {
    BonvoyTheme {
        ReviewReservationStayInfoContent(
            viewState = ReviewReservationStayInfoState(
                stayDatesText = "Dec 15-19 (1 Night)",
                roomsAndGuestsText = "1 Room, 1 Guest",
                roomType = "1 King Bed, Bay View",
            ),
            onModifyDateRangeClicked = {},
            onModifyRoomsAndGuestClicked = {},
            onModifyRoomsAndRatesClicked = {},
            onCustomizeYourStayClicked = {},
        )
    }
}
