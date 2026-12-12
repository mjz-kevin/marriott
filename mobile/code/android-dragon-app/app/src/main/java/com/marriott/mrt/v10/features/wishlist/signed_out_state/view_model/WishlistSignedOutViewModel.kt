package com.marriott.mrt.v10.features.wishlist.signed_out_state.view_model

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.wishlist.signed_out_state.WishListSignedOutAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WishlistSignedOutViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val analytics: WishListSignedOutAnalytics
) : MarriottBaseViewModel<WishlistSignedOutViewState, WishlistSignedOutEvents>(analytics) {

    override fun buildInitialState() = WishlistSignedOutViewState(isFirstSignIn = authManager.isFirstSignIn)

    /**
     * Called by UI when the primary large button is clicked. Will either go to join or sign in
     */
    fun onPrimaryButtonClicked() {
        if (authManager.isFirstSignIn) {
            sendEvent(WishlistSignedOutEvents.NavigateToJoin)

            /**
             * Analytics to track join click
             */
            analytics.trackWishlistSignedOutStateJoinClick()
        } else {
            sendEvent(WishlistSignedOutEvents.NavigateToSignIn)

            /**
             * Analytics to track signIn click
             */
            analytics.trackWishlistSignedOutStateSignInClick()
        }
    }

    /**
     * Called by UI when the small text button is clicked. Will either go to join or sign in
     */
    fun onSecondaryButtonClicked() {
        if (authManager.isFirstSignIn) {
            sendEvent(WishlistSignedOutEvents.NavigateToSignIn)

            /**
             * Analytics to track signIn click
             */
            analytics.trackWishlistSignedOutStateSignInClick()
        } else {
            sendEvent(WishlistSignedOutEvents.NavigateToJoin)

            /**
             * Analytics to track join click
             */
            analytics.trackWishlistSignedOutStateJoinClick()
        }
    }
}
