package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

sealed class WishListResultFilterEvent {
    object NavigateBack : WishListResultFilterEvent()
    data class SaveFilter(
            var propertyId: List<String>,
            var selectedFilterCount: String?,
    ) : WishListResultFilterEvent()
}
