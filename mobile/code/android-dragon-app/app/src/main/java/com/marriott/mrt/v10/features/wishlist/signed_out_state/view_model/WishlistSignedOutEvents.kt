package com.marriott.mrt.v10.features.wishlist.signed_out_state.view_model

sealed class WishlistSignedOutEvents {
    object NavigateToSignIn : WishlistSignedOutEvents()
    object NavigateToJoin : WishlistSignedOutEvents()
}
