package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 *  View model for MemberNumberTooltipDialogFragment
 *  */
@HiltViewModel
class MemberNumberTooltipViewModel @Inject constructor() : MarriottBaseViewModel<MemberNumberTooltipState, MemberNumberTooltipEvent>() {
    override fun buildInitialState(): MemberNumberTooltipState = MemberNumberTooltipState()

    fun onBackClicked() {
        sendEvent(MemberNumberTooltipEvent.NavigateBack)
    }

    fun onLookUpMemberNumberFragmentClicked() {
        sendEvent(MemberNumberTooltipEvent.NavigateToLookUpMemberNumberFragment)
    }
}
