package com.marriott.mrt.v10.features.wishlist.sub_feature.wishlist_signed_out_state_dialog

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WishListPromptViewModel @Inject constructor() : MarriottBaseViewModel<WishListPromptState, WishListPromptEvents>() {

    override fun buildInitialState() = WishListPromptState()

    fun onCloseClicked() {
        sendEvent(WishListPromptEvents.NavigateBack)
    }

    fun onJoinMarriottClicked() {
        sendEvent(WishListPromptEvents.NavigateToJoinMarriott)
    }

    fun onSignInButtonClicked() {
        sendEvent(WishListPromptEvents.NavigateToSignIn)
    }

}
