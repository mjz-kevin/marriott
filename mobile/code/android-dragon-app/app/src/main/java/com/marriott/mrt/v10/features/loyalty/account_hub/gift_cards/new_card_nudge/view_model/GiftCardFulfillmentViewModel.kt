package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardFulfillmentData
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.formatDate
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils.getFormattedGiftCardAmount
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase.MyGiftCardsCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GiftCardFulfillmentViewModel @Inject constructor(
    private val contentResolver: MRTContentResolver,
    private val mrtDateResolver: MRTDateResolver,
    private val myGiftCardsCountUseCase: MyGiftCardsCountUseCase,
) : MarriottBaseComposeViewModel<GiftCardFulfillmentState, GiftCardFulfillmentEvent, GiftCardFulfillmentIntent>() {

    override fun buildInitialState() = GiftCardFulfillmentState()

    fun buildGiftCardFulfillmentData(
        giftCardAmount: String,
        giftCardCurrency: String,
        fulfillmentData: GiftCardFulfillmentData
    ) {
        // if gift card amount is being received in proper number format go ahead
        // and convert to Double otherwise use 0.0
        val formattedGiftCardAmount = giftCardAmount.trim().toDoubleOrNull() ?: 0.0
        buildGiftCardFulfillSuccessData(
            giftCardAmount = formattedGiftCardAmount,
            giftCardCurrency = giftCardCurrency,
            fulfillmentData = fulfillmentData
        )

        viewModelScope.launch {
            myGiftCardsCountUseCase.markGiftCardsAsSeen()
        }
    }

    private fun buildGiftCardFulfillSuccessData(
        giftCardAmount: Double,
        giftCardCurrency: String,
        fulfillmentData: GiftCardFulfillmentData
    ) {
        val giftCardFormattedAmount = getFormattedGiftCardAmount(
            currencyCode = giftCardCurrency,
            giftCardAmount = giftCardAmount,
            isCurrencyLabelRequired = false,
            contentResolver = contentResolver
        )

        updateState {
            copy(
                giftCardAmount = giftCardFormattedAmount,
                giftCardCurrency = giftCardCurrency,
                giftCardExpiry = formatExpiryDate(fulfillmentData.expiration.orEmpty(), mrtDateResolver),
                receivedFrom = fulfillmentData.senderName.orEmpty(),
                receivedGiftCardMessage = fulfillmentData.message.orEmpty(),
            )
        }
    }

    private fun formatExpiryDate(
        expirationDate: String,
        mrtDateResolver: MRTDateResolver,
    ): String {
        return formatDate(expirationDate, mrtDateResolver).orEmpty()
    }

    override fun processIntent(intent: GiftCardFulfillmentIntent) {
        when (intent) {
            GiftCardFulfillmentIntent.OnConfirmClick -> sendEvent(GiftCardFulfillmentEvent.OnNavigateBack)
        }
    }
}
