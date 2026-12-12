package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.formattedExpiryDate
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationCoBrandItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationSkeletonItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

private val TAG = PaymentInformationViewModel::class.java.simpleName
private const val MAX_ALLOWED_PAYMENT_CARDS_ON_PROFILE = 10

@HiltViewModel
class PaymentInformationViewModel @Inject constructor(
    authManager: AuthManager,
    private val paymentMethodsRepository: PaymentMethodsRepository,
    private val dateResolver: MRTDateResolver,
    private val contentResolver: MRTContentResolver,
    private val coBrandRepository: CoBrandRepository,
    private val analytics: PaymentInformationAnalytics,
) : MarriottBaseComposeViewModel<PaymentInformationState, PaymentInformationEvents, PaymentInformationIntent>(
    baseAnalytics = analytics,
) {

    init {
        if (authManager.customerIdOrEmpty.isNotEmpty()) {
            viewModelScope.launch {
                paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                    .filterSuccessfulValues()
                    .collectLatest(::onPaymentMethodsModelChanged)
            }
            initializeMarketingTile()
        } else {
            TLogger.e(TAG, "User is NOT signed in. Navigating back.")
            sendEvent(PaymentInformationEvents.NavigateBack)
        }
    }

    override fun buildInitialState(): PaymentInformationState = PaymentInformationState(
        listItems = listOf(
            PaymentInformationSkeletonItem(),
            PaymentInformationSkeletonItem(),
            PaymentInformationSkeletonItem(hideDivider = true),
        ),
    )

    override fun processIntent(intent: PaymentInformationIntent) {
        when (intent) {
            PaymentInformationIntent.OnBackClick ->
                sendEvent(PaymentInformationEvents.NavigateBack)

            PaymentInformationIntent.OnAddCardClick ->
                sendEvent(PaymentInformationEvents.NavigateToAddCard)

            is PaymentInformationIntent.OnCardClick ->
                sendEvent(PaymentInformationEvents.NavigateToEditCard(intent.id))

            is PaymentInformationIntent.OnCoBrandTileClick ->
                sendEvent(PaymentInformationEvents.NavigateToCoBrandWebView(intent.destinationUrl))
        }
    }

    private fun onPaymentMethodsModelChanged(model: PaymentMethodsModel) {
        val tileItems = model.paymentMethods.map { it.toTileComposeItem() }
        updateState {
            copy(
                isMaxNumReached = model.paymentMethods.count() >= MAX_ALLOWED_PAYMENT_CARDS_ON_PROFILE,
                listItems = tileItems + currentState.listItems.filterIsInstance<PaymentInformationCoBrandItem>(),
            )
        }
    }

    private fun UserPaymentMethodModel.toTileComposeItem() =
        PaymentInformationTileItem(
            id = id,
            typeIconResId = CreditCardType.getLogoResConsideringCoBrand(
                code = issuerType,
                isCoBrand = isCoBrand,
            ),
            cardType = contentResolver.getString(CreditCardType.getCardNameFromCode(issuerType)),
            cardNumber = formattedLastFourDigits,
            cardLabel = getCardLabel(),
            isPreferred = isPreferred,
            isExpired = isExpired(),
            expireDate = if (!isExpired() && !isExpiring()) {
                formattedExpiryDate(dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY))
            } else {
                null
            },
            expiringDate = if (isExpiring()) {
                formattedExpiryDate(dateResolver.getDateFormatter(R.string.DATE_CARD_EXPIRY))
            } else {
                null
            },
        )

    private fun initializeMarketingTile() = viewModelScope.launch {
        coBrandRepository.loadCoBrandMarketingTile(
            target = TargetMbox.SelectPaymentInfo.SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD,
            analytics = analytics,
        ) { tile ->
            if (tile.destinationUrl?.isNotEmpty() == true) {
                sendEvent(PaymentInformationEvents.NavigateToCoBrandWebView(tile.destinationUrl!!))
            }
        }.value()?.let { tile ->
            updateState {
                copy(
                    listItems = currentState.listItems
                        .filter { it !is PaymentInformationCoBrandItem } +
                        listOf(PaymentInformationCoBrandItem(tile)),
                )
            }
        }
    }
}
