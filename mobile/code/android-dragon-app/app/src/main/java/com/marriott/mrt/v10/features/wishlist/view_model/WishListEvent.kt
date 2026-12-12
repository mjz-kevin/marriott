package com.marriott.mrt.v10.features.wishlist.view_model

import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

sealed class WishListEvent {
    object ShowMaxWishlistLimitReachedMessage : WishListEvent()
    data class NavigateToWishListDetails(
            val wishListId: String,
            val propertyIds: List<String>,
            val title: String
    ) : WishListEvent()

    data class DisplayErrorMessage(val errorMessage: String?) : WishListEvent()
    data class DisplayProgressLoader(val isVisible: Boolean) : WishListEvent()
    data class NavigateToCreateWishList(
        val propertyId: String,
        val wishlistMode: WishListMode,
        val isCreateNewWishlist: Boolean
    ) : WishListEvent()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : WishListEvent()
    data class NavigateToHotelDetails(val propertyCode: String) : WishListEvent()
    object NavigateBack : WishListEvent()
}
