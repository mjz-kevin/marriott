package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model

import com.marriott.mrt.v10.core.util.RewardLevelTypes

sealed interface MemberCardIntent {
    data object OnTooltipIconClicked : MemberCardIntent
    data object NavigateBack : MemberCardIntent
    data object NavigateToFAQ : MemberCardIntent
    data class NavigateToBenefitsDetail(val level: RewardLevelTypes.RewardsLevels) : MemberCardIntent
}
