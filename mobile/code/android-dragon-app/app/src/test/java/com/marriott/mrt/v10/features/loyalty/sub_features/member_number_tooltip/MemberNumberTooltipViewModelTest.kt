package com.marriott.mrt.v10.features.loyalty.sub_features.member_number_tooltip

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipViewModel
import org.junit.Test

class MemberNumberTooltipViewModelTest :
    MarriottBaseViewModelTest<MemberNumberTooltipState, MemberNumberTooltipEvent, MemberNumberTooltipViewModel>() {
    override fun viewModelProvider() = MemberNumberTooltipViewModel()

    @Test
    fun `given user clicks on back then correct event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(MemberNumberTooltipEvent.NavigateBack)
    }

    @Test
    fun `given user clicks on navigate to lookup member fragment then correct event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onLookUpMemberNumberFragmentClicked()

        //then
        verifyEvent(MemberNumberTooltipEvent.NavigateToLookUpMemberNumberFragment)
    }

}
