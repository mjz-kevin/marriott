package com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model

import com.marriott.mrt.v10.features.wishlist.common.WishListUtils

sealed class CreateWishListEvent {
    data object WishListSaved : CreateWishListEvent()
    data object NavigateBack : CreateWishListEvent()
    data object DismissDialog : CreateWishListEvent()
    data object PerformHapticFeedback : CreateWishListEvent()
    data class PostSelectedWishlistData(
            val selectedWishlist: WishListUtils.SelectedWishListData
    ) : CreateWishListEvent()

    data class DisplayErrorMessage(val errorMessage: String?) : CreateWishListEvent()
    data class RemoteUpdateStatus(val success: Boolean) : CreateWishListEvent()
}
