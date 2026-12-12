package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

/**
 * To handle the events related to WishListDetailsFragment and
 * WishListOptionsDialogFragment
 */
sealed class WishListDetailsEvent {
    data object NavigateBack : WishListDetailsEvent()
    data class NavigateToWishlistOptionsDialogFragment(
            val title: String,
            val wishListId: String,
            val propertyIds: List<String>
    ) : WishListDetailsEvent()

    data object DeleteWishListEvent : WishListDetailsEvent()
    data object OpenCreateWishListPopup : WishListDetailsEvent()
    data object UndoSelectedMarker : WishListDetailsEvent()
    data object NavigateToHome : WishListDetailsEvent()
    data class NavigateToHotelDetail(val propertyCode: String) : WishListDetailsEvent()
    data object NavigateToFilterFragment : WishListDetailsEvent()
    data class NavigateToHotelDetails(val propertyCode: String) : WishListDetailsEvent()
    data class DisplayAPIErrorMessage(val errorMessage: String?) : WishListDetailsEvent()
    data class DisplayProgressLoader(val isVisible: Boolean) : WishListDetailsEvent()
    data class FavoriteIsClicked(val propertyCode: String) : WishListDetailsEvent()
    data class NavigateToMapView(val wishlistId: String) : WishListDetailsEvent()

}
