package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view.WalletGiftCardView

data class WalletGiftCardItem(
    val giftCard: GiftCardItem,
    val level: RewardLevelTypes.RewardsLevels,
) : WalletDetailComposeItem {

    @Composable
    override fun Content(processIntent: (WalletDetailIntent) -> Unit) {
        WalletGiftCardView(
            item = this,
            processIntent = processIntent,
        )
    }
}
