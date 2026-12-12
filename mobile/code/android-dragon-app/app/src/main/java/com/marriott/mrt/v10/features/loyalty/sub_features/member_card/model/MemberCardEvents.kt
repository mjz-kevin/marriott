package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model

/*
*  This is the Event passed to MemberCardFragment from MemberCardViewModel
* */
sealed interface MemberCardEvents {
    data class NavigateToProgramBenefits(val levelCode: String?) : MemberCardEvents
    data object NavigateBack : MemberCardEvents
    data object DisplayTooltipBottomSheet : MemberCardEvents
    data class NavigateToWeb(val url: String) : MemberCardEvents
}
