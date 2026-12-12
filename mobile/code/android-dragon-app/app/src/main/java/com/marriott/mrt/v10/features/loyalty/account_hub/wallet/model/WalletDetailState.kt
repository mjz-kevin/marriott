package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem

data class WalletDetailState(
    val memberCard: WalletMemberCardItem? = null,
    val giftCards: List<WalletGiftCardItem> = emptyList(),
    val rewardsItem: WalletRewardsItem? = null,
    val giftCardsItem: WalletRewardsItem? = null,
    val paymentsItem: WalletRewardsItem? = null,
    val coBrandLoyaltyOfferItems: List<CoBrandLoyaltyOfferItem> = emptyList(),
)
