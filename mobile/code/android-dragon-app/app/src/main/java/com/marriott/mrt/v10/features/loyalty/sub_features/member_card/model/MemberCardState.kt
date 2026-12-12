package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model

import com.marriott.mrt.v10.core.util.RewardLevelTypes

/*
* UI State for the Member Card Fragment
* @Property memberName: Name of the Member, memberRewardNumber: Reward number of the member
*/
data class MemberCardState(
    val memberName: String = "",
    val memberRewardNumber: String = "",
    val qrCodeData: String? = null,
    val level: RewardLevelTypes.RewardsLevels = RewardLevelTypes.RewardsLevels.BASIC,
)
