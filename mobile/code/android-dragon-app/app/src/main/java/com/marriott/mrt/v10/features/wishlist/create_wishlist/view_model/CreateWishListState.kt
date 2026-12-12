package com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem

/**
 * This is data class for Create Wishlist
 */
data class CreateWishListState(
        val wishlistName: String = "",
        val wishListNameError: String? = null,
        val isLoading: Boolean = false,
        val wishListItems: List<WishListItem> = emptyList(),
        val wishListMode: WishListMode = WishListMode.VIEW,
        @StringRes val titleId: Int? = null,
        @StringRes val rightButtonTextId: Int? = null,
        val newWishlistImageURL: String = "",
        val wishlistMaximumCount: Int = 0
) {
    val shouldDisplayNewWishlistLayout: Boolean
        get() = !isLoading && wishListMode == WishListMode.VIEW && wishListItems.size < wishlistMaximumCount

    val isMaxLimitReached: Boolean
        get() = wishListMode == WishListMode.VIEW && wishListItems.size >= wishlistMaximumCount
}
