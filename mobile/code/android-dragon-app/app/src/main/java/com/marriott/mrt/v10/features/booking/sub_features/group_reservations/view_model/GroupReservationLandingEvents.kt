package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model

import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

/**
 * Actions that can be taken from the group reservations landing page.
 */
sealed class GroupReservationLandingEvents {
    data object NavigateBack : GroupReservationLandingEvents()
    data class OpenLink(val url: String) : GroupReservationLandingEvents()
    data object NavigateToHotelDetails : GroupReservationLandingEvents()
    data object NavigateToRoomList : GroupReservationLandingEvents()
    object NavigateToWishListPrompt : GroupReservationLandingEvents()
    data class DisplayErrorMessage(
        val errorMessage: String
    ) : GroupReservationLandingEvents()

    data class DisplayWishlistSavedMessage(
        val wishlistName: String,
        val propertyId: String,
        val primaryImageUrl: String
    ) : GroupReservationLandingEvents()

    data class NavigateToCreateWishList(val propertyId: String, val mode: WishListMode) :
        GroupReservationLandingEvents()
}
