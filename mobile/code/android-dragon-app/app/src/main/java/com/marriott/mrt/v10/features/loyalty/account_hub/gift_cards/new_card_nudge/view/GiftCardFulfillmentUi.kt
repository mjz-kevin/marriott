package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model.GiftCardFulfillmentIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model.GiftCardFulfillmentState

internal object GiftCardFulfillmentUi : BaseComposeUI<GiftCardFulfillmentState, GiftCardFulfillmentIntent>() {
    @Composable
    override fun BuildUI(
        state: GiftCardFulfillmentState,
        processIntent: (GiftCardFulfillmentIntent) -> Unit,
    ) {
        GiftCardFulfillmentBottomSheet(
            giftCardAmount = state.giftCardAmount,
            giftCardCurrency = state.giftCardCurrency,
            giftCardExpiry = state.giftCardExpiry,
            receivedFrom = state.receivedFrom,
            receivedGiftCardMessage = state.receivedGiftCardMessage
        ) {
            processIntent(GiftCardFulfillmentIntent.OnConfirmClick)
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardFulfillmentUiPreview() {
    BonvoyTheme {
        GiftCardFulfillmentUi.BuildUI(GiftCardFulfillmentState()) { }
    }
}
