package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class RewardHeaderMessageTileItem(
        val headerMessage: String,
        val awardsCount: String?
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_account_reward_header_with_badge_tile_10
}
