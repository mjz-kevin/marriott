package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model

/**
 * To handle the events related to between MemberNumberTooltipDialogFragment and MemberNumberTooltipViewModel
 */
sealed class MemberNumberTooltipEvent {
    data object NavigateBack : MemberNumberTooltipEvent()
    data object NavigateToLookUpMemberNumberFragment : MemberNumberTooltipEvent()
}
