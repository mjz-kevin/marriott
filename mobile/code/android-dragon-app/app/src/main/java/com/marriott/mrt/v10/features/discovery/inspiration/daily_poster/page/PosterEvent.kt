package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

sealed class PosterEvent {
    data object NavigateBackEvent : PosterEvent()
    data class NavigateToWeb(val url: String = "", val title: String = "") : PosterEvent()
    data class DisplayErrorMessage(val message: String) : PosterEvent()
    data object NavigateToWishListPrompt : PosterEvent()
    data class NavigateToCreateWishList(val propertyId: String, val wishlistMode: WishListMode) : PosterEvent()
    data class DisplayConfirmationMessage(val defaultWishList: String, val propertyId: String) : PosterEvent()
}