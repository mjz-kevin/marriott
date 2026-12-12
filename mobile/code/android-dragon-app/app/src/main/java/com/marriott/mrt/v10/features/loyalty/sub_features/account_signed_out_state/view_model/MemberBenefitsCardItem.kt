package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.utils.BenefitKeys
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem

data class MemberBenefitsCardItem(
    val levelType: RewardLevelTypes.RewardsLevels,
    @param:StringRes val tierTitle: Int,
    @param:StringRes val tierDesc: Int = R.string.BENEFITS_NEXT_TIER_UNLOCK,
    val tierDescArgs: List<Any> = emptyList(),
    @param:DrawableRes val memberIcon: Int = R.drawable.ic_ico_elitestatus_10,
    val headerBackground: Brush,
    val bodyBackgroundColor: Color,
    val benefitItems: List<BenefitKeys>,
)

data class SignedOutQuickAccessItem(
    val type: QuickAccessItem.Type,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val title: Int,
)
