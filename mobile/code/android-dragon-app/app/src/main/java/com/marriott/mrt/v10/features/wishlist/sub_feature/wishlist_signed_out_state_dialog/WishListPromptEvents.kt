package com.marriott.mrt.v10.features.wishlist.sub_feature.wishlist_signed_out_state_dialog

sealed class WishListPromptEvents {
    object NavigateToSignIn : WishListPromptEvents()
    object NavigateBack : WishListPromptEvents()
    object NavigateToJoinMarriott : WishListPromptEvents()
}
