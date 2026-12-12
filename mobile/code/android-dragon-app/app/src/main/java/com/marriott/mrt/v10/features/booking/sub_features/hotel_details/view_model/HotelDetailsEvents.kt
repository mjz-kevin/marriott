package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

/**
 * To handle the events related to between HotelDetailsFragment and HotelDetailsViewModel.kt
 */
sealed class HotelDetailsEvents {
    data object NavigateBack : HotelDetailsEvents()
    data object NavigateToTransit : HotelDetailsEvents()
    data object NavigateToAmenities : HotelDetailsEvents()
    data object NavigateToAccessibility : HotelDetailsEvents()
    data object NavigateToAttractions : HotelDetailsEvents()
    data object NavigateToSpa : HotelDetailsEvents()
    data object NavigateToFitness : HotelDetailsEvents()
    data object NavigateToHousekeeping : HotelDetailsEvents()
    data object DisplayLoadingFailureMessage : HotelDetailsEvents()
    data object NavigateToWishListPrompt : HotelDetailsEvents()
    data object NavigateToYourSearch : HotelDetailsEvents()
    data class NavigateToCustomBrandInfo(val brandCode: String, val pageName: String) : HotelDetailsEvents()
    data object NavigateToCalendar : HotelDetailsEvents()
    data class NavigateToFlexCalendar(
        val isMGPSearchModalsEnabled: Boolean,
        val isFromHotelDetailsOffer: Boolean = false,
    ) : HotelDetailsEvents()
    /**
     * Always navigate to flex dialog calendar, while NavigateToFlexCalendar only navigates to flex
     * dialog calendar when isMGPSearchModalsEnabled is true.
     */
    data object NavigateToFlexDialogCalendar : HotelDetailsEvents()
    data class NavigateToEditGuests(val isMGPSearchModalsEnabled: Boolean) : HotelDetailsEvents()
    data object NavigateToRoomList : HotelDetailsEvents()
    data object NavigateToRoomRateList : HotelDetailsEvents()
    data class NavigateToOfferCalendar(
        val showOfferNudge: Boolean,
        val isMGPYourSearchEnabled: Boolean
    ) : HotelDetailsEvents()
    data class NavigateToDining(val originPageName: String?) : HotelDetailsEvents()
    data class DisplayErrorMessage(val errorMessage: String) : HotelDetailsEvents()
    data class DisplayMessage(val message: String, val isAdded: Boolean) : HotelDetailsEvents()
    data class NavigateToPhotoGallery(val category: String? = null) : HotelDetailsEvents()
    data class NavigateToShare(
            val text: String,
            val pageName: String,
            val propertyCode: String,
            val emailSubject: String
    ) : HotelDetailsEvents()

    data class NavigateToWebView(val url: String, val title: String? = null) : HotelDetailsEvents()
    data class NavigateToDialer(val phoneNumber: String) : HotelDetailsEvents()
    data class NavigateToOfferDetails(
            val offerId: String,
            val pageName: String,
            val isFromHotelDetails: Boolean,
            @DrawableRes val fallbackRes: Int
    ) : HotelDetailsEvents()

    data class StartMapNavigation(
            val lat: Double,
            val long: Double,
            val name: String,
            val address: String,
            val countryCode: String
    ) : HotelDetailsEvents()

    data class NavigateToCreateWishList(val propertyId: String, val wishlistMode: WishListMode) :
        HotelDetailsEvents()

    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : HotelDetailsEvents()
}
