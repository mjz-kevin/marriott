package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.RedeemEarnContent

data class MyAccountSignedOutState(
    val memberBenefitItems: MemberBenefitItems = MemberBenefitItems(),
    val redeemEarnItems: RedeemEarnItems = RedeemEarnItems(),
)

data class MemberBenefitItems(
    val benefitsCardItems: List<MemberBenefitsCardItem> = emptyList(),
    val quickAccessItems: List<SignedOutQuickAccessItem> = initQuickAccessItems(),
)

data class RedeemEarnItems(
    val redeems: List<RedeemEarnContent>? = null,
    val earns: List<RedeemEarnContent>? = null,
)

internal fun initQuickAccessItems() =
    listOf(
        SignedOutQuickAccessItem(
            type = QuickAccessItem.Type.ACCOUNT_ACTIVITY,
            iconRes = R.drawable.ic_wallet,
            title = R.string.REWARDS_PAGE_ACCOUNT_ACTIVITY_TITLE,
        ),
        SignedOutQuickAccessItem(
            type = QuickAccessItem.Type.MY_REWARDS,
            iconRes = R.drawable.ic_my_account_promotion_achieved_10,
            title = R.string.ACCOUNT_HUB_QUICK_ACCESS_MY_REWARDS,
        ),
        SignedOutQuickAccessItem(
            type = QuickAccessItem.Type.MY_TRIPS,
            iconRes = R.drawable.ic_nav_trips_off_10,
            title = R.string.ACCOUNT_HUB_QUICK_ACCESS_MY_TRIPS,
        ),
        SignedOutQuickAccessItem(
            type = QuickAccessItem.Type.WISHLIST,
            iconRes = R.drawable.ic_heart_outlined_wishlist_10,
            title = R.string.ACCOUNT_HUB_QUICK_ACCESS_WISHLIST,
        ),
        SignedOutQuickAccessItem(
            type = QuickAccessItem.Type.CUSTOMER_SUPPORT,
            iconRes = R.drawable.ic_customer_support,
            title = R.string.ACCOUNT_HUB_QUICK_CUSTOMER_SUPPORT,
        )
    )
