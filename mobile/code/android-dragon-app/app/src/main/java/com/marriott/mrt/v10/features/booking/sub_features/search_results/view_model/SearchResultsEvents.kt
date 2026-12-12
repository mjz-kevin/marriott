package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import com.marriott.mrt.v10.core.persistence.models.filter.FilterChipType
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

/**
 * To handle the events related to between SearchResultsFragment and SearchResultsViewModel.kt
 */
sealed class SearchResultsEvents {
    data object NavigateBack : SearchResultsEvents()
    data object NavigateToSearchResultsFilters : SearchResultsEvents()
    data object NavigateToHotelDetails : SearchResultsEvents()
    data object LocationDisabledError : SearchResultsEvents()
    data object LocationPermissionError : SearchResultsEvents()
    data object NavigateToFreeNightAwardsInfo : SearchResultsEvents()
    data object NavigateToWishListPrompt : SearchResultsEvents()
    data class NavigateToLocation(val shouldPopUpTo: Boolean = false) : SearchResultsEvents()
    data class NavigateToRoomsAndGuests(val applyChangesToSearch: Boolean = true) : SearchResultsEvents()
    data class NavigateToCalendar(val applyChangesToSearch: Boolean = true) : SearchResultsEvents()
    data object NavigateToFlexCalendar : SearchResultsEvents()
    data object NavigateToSpecialRates : SearchResultsEvents()
    data object NavigateToRoomList : SearchResultsEvents()
    data class DisplayMaxOccupancyMessage(val message: String) : SearchResultsEvents()
    data class DisplayMessage(val message: String) : SearchResultsEvents()
    data class DisplayLARFailureRetryMessage(val message: String, val onRetry: () -> Unit) :
        SearchResultsEvents()
    data class NavigateToDialer(val phoneNumber: String) : SearchResultsEvents()
    data class NavigateToSingleChoiceFilter(val filterChipType: FilterChipType) :
        SearchResultsEvents()
    data class NavigateToCreateWishList(val propertyId: String, val mode: WishListMode) :
        SearchResultsEvents()
    data class DisplayWishlistSavedMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : SearchResultsEvents()
    data class NavigateToFeeDescription(val propertyId: String) : SearchResultsEvents()
    data class ShowLocationRationaleDialog(
            val titleRes: Int,
            val contentRes: Int,
            val buttonRes: Int
    ) : SearchResultsEvents()
    data class DisplayErrorMessage(val stringResId: Int) : SearchResultsEvents()
}
