package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.common.quick_action_horizontal_item.QuickActionHorizontalGenericItem

class EarnRedeemQuickWaysToEarnRewardsInReachTileItem(
        val tileItems: List<QuickActionHorizontalGenericItem>
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_quick_ways_to_earn_rewards_in_reach_item_10
}
