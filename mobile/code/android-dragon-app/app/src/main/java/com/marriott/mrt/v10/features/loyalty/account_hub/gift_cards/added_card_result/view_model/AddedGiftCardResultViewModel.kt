package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model

import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.formatDate
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils.GiftCardsUtils.getFormattedGiftCardAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddedGiftCardResultViewModel @Inject constructor(
    private val contentResolver: MRTContentResolver,
    private val mrtDateResolver: MRTDateResolver
) : MarriottBaseComposeViewModel<AddedGiftCardResultState, AddedGiftCardResultEvent, AddedGiftCardResultIntent>() {

    override fun buildInitialState() = AddedGiftCardResultState()

    fun buildAddedGiftCardResultData(
        giftCardAmount: String,
        giftCardCurrency: String,
        giftCardExpiry: String
    ) {
        // if gift card amount is being received in proper number format go ahead
        // and convert to Double otherwise use 0.0
        val formattedGiftCardAmount = giftCardAmount.trim().toDoubleOrNull() ?: 0.0
        buildAddGiftCardSuccessData(formattedGiftCardAmount, giftCardCurrency, giftCardExpiry)
    }

    private fun buildAddGiftCardSuccessData(giftCardAmount: Double, giftCardCurrency: String, giftCardExpiry: String) {
        val giftCardFormattedAmount = getFormattedGiftCardAmount(
            currencyCode = giftCardCurrency,
            giftCardAmount = giftCardAmount,
            isCurrencyLabelRequired = false,
            contentResolver = contentResolver
        )
        updateState {
            copy(
                addedCardValue = giftCardFormattedAmount,
                addedCardCurrency = giftCardCurrency,
                addedCardExpiry = formatExpiryDate(giftCardExpiry, mrtDateResolver)
            )
        }
    }

    private fun formatExpiryDate(
        expirationDate: String,
        mrtDateResolver: MRTDateResolver,
    ): String {
        return formatDate(expirationDate, mrtDateResolver).orEmpty()
    }

    override fun processIntent(intent: AddedGiftCardResultIntent) {
        when (intent) {
            AddedGiftCardResultIntent.OnConfirmClick -> sendEvent(AddedGiftCardResultEvent.OnNavigateBack)
        }
    }
}
