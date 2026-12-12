package com.marriott.mrt.v10.features.wishlist.signed_out_state.view_model

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.wishlist.signed_out_state.WishListSignedOutAnalytics
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class WishlistSignedOutViewModelTest :
    MarriottBaseViewModelTest<WishlistSignedOutViewState, WishlistSignedOutEvents, WishlistSignedOutViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: WishListSignedOutAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): WishlistSignedOutViewModel = WishlistSignedOutViewModel(
            authManager = authManager,
            analytics = analytics
    )

    @Test
    fun `given viewModel initialized  with signIn when building initial state then verify state build correctly`() {
        // given
        every { authManager.isFirstSignIn } returns true
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.isFirstSignIn isEqualTo true
    }

    @Test
    fun `given viewModel initialized  without signIn when building initial state then verify state build correctly`() {
        // given
        every { authManager.isFirstSignIn } returns false
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.isFirstSignIn isEqualTo false
    }

    @Test
    fun `given viewModel initialized with signIn when onPrimaryButtonClicked called then verify NavigateToJoin event`() {
        // given
        every { authManager.isFirstSignIn } returns true
        setupViewModel()
        //when
        viewModel.onPrimaryButtonClicked()
        //then
        verify { analytics.trackWishlistSignedOutStateJoinClick() }
        verifyEvent(
                WishlistSignedOutEvents.NavigateToJoin
        )
    }

    @Test
    fun `given viewModel initialized  without signIn when onPrimaryButtonClicked called then verify NavigateToSignIn event`() {
        // given
        every { authManager.isFirstSignIn } returns false
        setupViewModel()
        //when
        viewModel.onPrimaryButtonClicked()
        //then
        verify { analytics.trackWishlistSignedOutStateSignInClick() }
        verifyEvent(
                WishlistSignedOutEvents.NavigateToSignIn
        )
    }

    @Test
    fun `given viewModel initialized  with signIn when onSecondaryButtonClicked called then verify NavigateToSignIn event`() {
        // given
        every { authManager.isFirstSignIn } returns true
        setupViewModel()
        //when
        viewModel.onSecondaryButtonClicked()
        //then
        verify { analytics.trackWishlistSignedOutStateSignInClick() }
        verifyEvent(
                WishlistSignedOutEvents.NavigateToSignIn
        )
    }

    @Test
    fun `given viewModel initialized  without signIn when onSecondaryButtonClicked called then verify NavigateToJoin event`() {
        // given
        every { authManager.isFirstSignIn } returns false
        setupViewModel()
        //when
        viewModel.onSecondaryButtonClicked()
        //then
        verify { analytics.trackWishlistSignedOutStateJoinClick() }
        verifyEvent(
                WishlistSignedOutEvents.NavigateToJoin
        )
    }
}
