package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.PROPERTY_TIMER_PAYMENTS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Used to display the payment information on that will be associated with the booking.
 *
 * If the user's selection for the payment method is missing or invalid, will display an error
 * directing the user to select a different payment method before proceeding with the reservation.
 *
 * If the user is signed in then will try to pull from their primary saved credit cards.
 * Will display an error if the selected card is expired or the card type is NOT accepted at the hotel.
 */
class ReviewReservationPaymentInfoItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationPaymentInfoState>(),
    ReviewReservationDependencyProvider by dependencies {

    private val customerPaymentsModelState = paymentMethodsRepository.customerPaymentMethods

    private val paymentMethodsFlow = customerPaymentsModelState
        .observePaymentMethods().filterTerminalValues()

    private val freshPaymentMethodsFlow = customerPaymentsModelState
        .observePaymentMethods(hasExpired = cachePolicyNoCache).filterTerminalValues()

    private val tempPaymentMethodFlow = paymentMethodsRepository.temporaryPaymentMethod

    private val dateTimeWithMillisAndTimeZoneFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE)
    }

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationPaymentInfoContent(
            viewState = viewState,
            onPaymentInfoClicked = ::onPaymentInfoClicked,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                bookingRepository.booking().distinctUntilChangedBy {
                    it.roomRate.getRateProductId().hashCode().toString() +
                        it.reservation.paymentMethodId.hashCode().toString() +
                        it.reservation.accertifyTransactionId.hashCode().toString() +
                        it.reservation.inAuthTransactionId.hashCode().toString()
                },
                cartsRepository.cartFlow.distinctUntilChanged(),
                paymentMethodsFlow.distinctUntilChanged(),
                tempPaymentMethodFlow.distinctUntilChanged(),
                authManager.customerIdFlow
            ) { booking, cart, _, _, _ ->
                Pair(booking, cart)
            }.mapNotNull {
                val booking = it.first
                val cart = it.second
                val productId = booking.roomRate.getRateProductId()
                val propertyCode = booking.propertyCode

                if (productId == null || propertyCode == null || cart == null) {
                    null
                } else {
                    Triple(
                        first = booking,
                        second = productId,
                        third = propertyCode,
                    )
                }
            }.collectLatest {
                val paymentInfo = cartsRepository.getExistingCart()?.paymentInfo
                    ?: productsRepository.getProductExtras(
                        productId = it.second,
                        propertyId = it.third
                    ).observeProducts().filterTerminalValues().first().value()?.paymentInfo
                    ?: return@collectLatest

                updatePaymentInfo(booking = it.first, paymentInfo)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationPaymentInfoState()

    /**
     * Navigate to SelectPaymentInfoFragment if user is signed in and has at least one saved payment method.
     * Otherwise, navigate to AddEditPaymentInfo.
     */
    fun onPaymentInfoClicked() {
        analytics.trackPaymentInfoClick()
        lifecycleScope?.launch {
            dispatchEvent(
                if (authManager.customerIdOrEmpty.isNotEmpty() &&
                    customerPaymentsModelState.currentValue.value()?.paymentMethods?.isNotEmpty().getOrFalse()
                ) {
                    ReviewReservationEvents.NavigateToSelectPaymentInformation
                } else {
                    ReviewReservationEvents.NavigateToAddPaymentInformation
                }
            )
        }
    }

    fun isPaymentInvalid(): Boolean = !viewState.hasPaymentMethod ||
        !viewState.isPaymentAcceptedAtProperty || viewState.isPaymentCardExpired

    fun getPaymentCardData() = viewState.paymentCard

    /**
     * Displays an error on the payment info section and scrolls the user to them.
     * Also makes an ADA announcement by focusing on error message.
     */
    fun scrollToPaymentInfoError() {
        dispatchEvent(
            ReviewReservationEvents.NavigateToError(
                index = ReviewReservationViewOrder.POSITION_PAYMENT_INFO,
                viewId = R.id.item_review_reservation_payment_info_layout,
            )
        )
    }

    /**
     * Callback method to Review Reservation screen when CoBrand credit card is added to profile
     * from mbox/chase WebView
     */
    fun handleCoBrandCardAddedToProfile() {
        lifecycleScope?.launch {
            freshPaymentMethodsFlow.first().let { loadingState ->
                if (loadingState.isSuccess) {
                    loadingState.value()?.paymentMethods.getNewlyAddedCoBrandCard()?.let {
                        dispatchEvent(ReviewReservationEvents.DisplayCoBrandCardAddedMessage)
                        bookingRepository.updateReservation { copy(paymentMethodId = it.id) }
                    }
                }
            }
        }
    }

    private suspend fun updatePaymentInfo(
        booking: BookingModel,
        productPaymentInfo: PaymentInfoModel?,
    ) {
        if (authManager.customerIdOrEmpty.isNotEmpty()) {
            CrashReporter.startTransactionTimerProperty(
                transactionTag = TRANSACTION_REVIEW_RES_TIMER,
                timePropertyKey = PROPERTY_TIMER_PAYMENTS,
            )
            customerPaymentsModelState.currentValue.value()?.let {
                initializeSelectedPaymentMethod(
                    model = it,
                    booking = booking,
                )
            }
        }

        refreshPaymentMethod(
            model = mapBookingToPaymentMethod(booking),
            acceptedCardTypes = productPaymentInfo?.acceptedCardTypes.getOrEmpty()
        )

        logInfo("updatePaymentInfo", "Payment Info Updated", booking)
    }

    private suspend fun initializeSelectedPaymentMethod(
        model: PaymentMethodsModel,
        booking: BookingModel,
    ) {
        if (booking.reservation.paymentMethodId == null) {
            val coBrandCard = model.paymentMethods.getNewlyAddedCoBrandCard()
            val preferredCardId =
                coBrandCard?.id ?: model.paymentMethods.firstOrNull(UserPaymentMethodModel::isPreferred)?.id

            preferredCardId?.let {
                bookingRepository.updateReservation { copy(paymentMethodId = it) }
            }
        }
    }

    private fun refreshPaymentMethod(
        model: UserPaymentMethodModel?,
        acceptedCardTypes: List<CreditCardType>,
    ) {
        val paymentCard = model?.let { payment ->
            PaymentCard(
                cardTypeIconResId = CreditCardType.getLogoResConsideringCoBrand(
                    code = payment.issuerType,
                    isCoBrand = payment.isCoBrand,
                ),
                cardType = contentResolver.getString(
                    CreditCardType.getCardNameFromCode(payment.issuerType)
                ),
                cardNumber = payment.formattedLastFourDigits,
                cardLabel = payment.getCardLabel(),
            )
        }

        if (authManager.customerIdOrEmpty.isNotEmpty()) {
            CrashReporter.endTransactionTimerProperty(
                transactionTag = TRANSACTION_REVIEW_RES_TIMER,
                timePropertyKey = PROPERTY_TIMER_PAYMENTS,
            )
        }

        updateState {
            copy(
                hasPaymentMethod = model != null,
                paymentCard = paymentCard,
                isCoBrandCardNew = isCoBrandCardAddedWithin14Days(
                    model?.isCoBrand,
                    model?.createTimestamp
                ),
                isPaymentCardExpired = model?.isExpired().getOrFalse(),
                isPaymentAcceptedAtProperty = if (model != null) {
                    acceptedCardTypes.contains(model.creditCardType).getOrTrue()
                } else {
                    true
                }
            )
        }
    }

    private fun List<UserPaymentMethodModel>?.getNewlyAddedCoBrandCard(): UserPaymentMethodModel? =
        this?.filter {
            it.isCoBrand && isCoBrandCardAddedWithinOneHour(it.createTimestamp)
        }?.maxByOrNull { it.createTimestamp.toString() }

    private fun isCoBrandCardAddedWithin14Days(
        isCoBrand: Boolean?,
        createdTimeStamp: String?,
    ): Boolean {
        if (isCoBrand == true && createdTimeStamp?.isNotEmpty() == true) {
            dateTimeWithMillisAndTimeZoneFormatter.parse(createdTimeStamp)?.toCalendar()?.let {
                val currentDate: LocalDate = LocalDate.now(ZoneId.of("UTC"))
                val createdDate = LocalDate.of(
                    it.get(Calendar.YEAR),
                    it.get(Calendar.MONTH) + 1,
                    it.get(Calendar.DAY_OF_MONTH)
                )
                return ChronoUnit.DAYS.between(createdDate, currentDate) < 15
            }
        }
        return false
    }

    private fun isCoBrandCardAddedWithinOneHour(createdTimeStamp: String?): Boolean {
        if (createdTimeStamp?.isNotEmpty() == true) {
            dateTimeWithMillisAndTimeZoneFormatter.parse(createdTimeStamp)?.let {
                val currentTimeInUTC = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC")
                ).timeInMillis
                return currentTimeInUTC - it.time <= TimeUnit.HOURS.toMillis(1)
            }
        }
        return false
    }
}

@Composable
internal fun ReviewReservationPaymentInfoContent(
    viewState: ReviewReservationPaymentInfoState,
    onPaymentInfoClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Button }
            .clickable(onClick = onPaymentInfoClicked)
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_demi_xlarge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.PAYMENT_INFORMATION_LABEL),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.weight(1f),
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                tint = colors.iconDefault,
                modifier = Modifier.padding(end = generalDimens.space_medium),
            )
        }

        if (!viewState.hasPaymentMethod) {
            Text(
                text = stringResource(R.string.CREDIT_CARD_ERROR_NO_CARD_ON_FILE),
                type = Text.Type.ERROR,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_medium),
            )
        }

        viewState.paymentCard?.let { paymentCard ->
            PaymentCardRow(
                paymentCard = paymentCard,
                isCoBrandCardNew = viewState.isCoBrandCardNew,
            )

            if (viewState.isPaymentCardExpired) {
                PaymentErrorRow(
                    textRes = R.string.CREDIT_CARD_ERROR_CARD_EXPIRED,
                    modifier = Modifier.padding(top = generalDimens.space_small),
                )
            }

            if (!viewState.isPaymentAcceptedAtProperty) {
                PaymentErrorRow(
                    textRes = R.string.CREDIT_CARD_ERROR_NOT_ACCEPTED_AT_PROPERTY,
                    modifier = Modifier.padding(top = generalDimens.space_small),
                )
            }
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
private fun PaymentCardRow(
    paymentCard: PaymentCard,
    isCoBrandCardNew: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(paymentCard.cardTypeIconResId),
            contentDescription = paymentCard.cardType,
            modifier = Modifier.size(
                width = generalDimens.space_demi_xlarge,
                height = generalDimens.space_large,
            ),
        )

        Text(
            text = paymentCard.cardNumber,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(start = generalDimens.space_medium),
        )

        if (isCoBrandCardNew) {
            Text(
                text = stringResource(R.string.INSTANT_CREDIT_CARD_NEW_CARD),
                type = Text.Type.PRICE_SAVINGS,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = generalDimens.space_medium),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        paymentCard.cardLabel?.let { cardLabel ->
            Text(
                text = cardLabel,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
            )
        }
    }
}

@Composable
private fun PaymentErrorRow(
    @StringRes textRes: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert_10),
            contentDescription = null,
            tint = colors.errorText,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(generalDimens.space_large),
        )

        Text(
            text = stringResource(textRes),
            type = Text.Type.ERROR,
            textSize = Text.Size.X_SMALL,
        )
    }
}

data class ReviewReservationPaymentInfoState(
    val hasPaymentMethod: Boolean = false,
    val paymentCard: PaymentCard? = null,
    val isPaymentCardExpired: Boolean = false,
    val isPaymentAcceptedAtProperty: Boolean = true,
    val isCoBrandCardNew: Boolean = false,
)
