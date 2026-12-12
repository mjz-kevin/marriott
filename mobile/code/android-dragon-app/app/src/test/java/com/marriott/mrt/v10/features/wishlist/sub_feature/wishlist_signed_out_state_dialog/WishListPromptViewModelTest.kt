package com.marriott.mrt.v10.features.wishlist.sub_feature.wishlist_signed_out_state_dialog

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import org.junit.Test

class WishListPromptViewModelTest :
    MarriottBaseViewModelTest<WishListPromptState, WishListPromptEvents, WishListPromptViewModel>() {
    override fun viewModelProvider(): WishListPromptViewModel = WishListPromptViewModel()

    @Test
    fun `given viewModel initialized when onCloseClicked then verify NavigateBack event`() {
        //given
        setupViewModel()
        //when
        viewModel.onCloseClicked()
        //then
        verifyEvent(
                WishListPromptEvents.NavigateBack
        )
    }

    @Test
    fun `given viewModel initialized when onJoinMarriottClicked then verify NavigateToJoinMarriott event`() {
        //given
        setupViewModel()
        //when
        viewModel.onJoinMarriottClicked()
        //then
        verifyEvent(
                WishListPromptEvents.NavigateToJoinMarriott
        )
    }

    @Test
    fun `given viewModel initialized when onSignInButtonClicked then verify NavigateToSignIn event`() {
        //given
        setupViewModel()
        //when
        viewModel.onSignInButtonClicked()
        //then
        verifyEvent(
                WishListPromptEvents.NavigateToSignIn
        )
    }
}
