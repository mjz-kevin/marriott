package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.view

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel.GiftCardRedemptionIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel.GiftCardRedemptionState

internal class GiftCardRedemptionUI : BaseComposeUI<GiftCardRedemptionState, GiftCardRedemptionIntent>() {
    @Composable
    override fun BuildUI(
        state: GiftCardRedemptionState,
        processIntent: (GiftCardRedemptionIntent) -> Unit,
    ) {
        GiftCardRedemptionBottomSheet(
            dontShowAgain = state.dontShowAgain,
            processIntent = processIntent
        )
    }
}
