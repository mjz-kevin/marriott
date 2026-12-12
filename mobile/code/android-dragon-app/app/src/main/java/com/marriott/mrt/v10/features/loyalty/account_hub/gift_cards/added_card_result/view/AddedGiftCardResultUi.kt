package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model.AddedGiftCardResultIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model.AddedGiftCardResultState

internal object AddedGiftCardResultUi : BaseComposeUI<AddedGiftCardResultState, AddedGiftCardResultIntent>() {
    @Composable
    override fun BuildUI(
        state: AddedGiftCardResultState,
        processIntent: (AddedGiftCardResultIntent) -> Unit,
    ) {
        AddedGiftCardResultBottomSheet(
            giftCardAmount = state.addedCardValue,
            giftCardCurrency = state.addedCardCurrency,
            giftCardExpiry = state.addedCardExpiry
        ) {
            processIntent(AddedGiftCardResultIntent.OnConfirmClick)
        }
    }
}

@MrtPreview
@Composable
private fun AddedGiftCardResultUiPreview() {
    BonvoyTheme {
        AddedGiftCardResultUi.BuildUI(AddedGiftCardResultState()) { }
    }
}
