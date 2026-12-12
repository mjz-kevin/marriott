package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

sealed interface SearchResultsAction {
    data object OnBackClick : SearchResultsAction
    data object OnSearchResultsHeaderClick : SearchResultsAction
    data object OnFilterButtonClick : SearchResultsAction
    data object OnSortButtonClick : SearchResultsAction
    data object OnUsePointsClick : SearchResultsAction
    data object OnIncludeTaxesAndFeesToggle : SearchResultsAction
    data class OnMarkerClick(val selectedMarkerId: Int) : SearchResultsAction
    data class RestoreSelectedProperty(val selectedPropertyId: Int) : SearchResultsAction
    data class SearchAreaWithLatLong(val latLng: Pair<Double, Double>) : SearchResultsAction
    data class OnMandatoryFeesDetailsSelect(val propertyCode: String) : SearchResultsAction
    data class OnHotelInfoTileClick(val item: SearchResultsHotelTileItem) : SearchResultsAction
    data class OnGalleryImageClick(
            val item: RoomGalleryTileComposeItem,
            val ratePair: Pair<Int, String>?,
            val propertyLARModel: SelectedPropertyModel.PropertyLARModel
    ) : SearchResultsAction

    data class OnFavoriteClick(val item: SearchResultsHotelTileItem) : SearchResultsAction
    data class OnViewRateButtonClick(val item: SearchResultsHotelTileItem) : SearchResultsAction
    data class OnHotelInfoCardClick(val item: SearchResultsHotelCardTileItem) :
        SearchResultsAction

    data class OnCardViewRateClick(val item: SearchResultsHotelCardTileItem) :
        SearchResultsAction

    data class OnCardFavoriteClick(val item: SearchResultsHotelCardTileItem) :
        SearchResultsAction

    data class OnErrorActionSelect(val isError: Boolean) : SearchResultsAction
    data object OnRewardItemClick : SearchResultsAction
    data object OnTopModalCloseClick : SearchResultsAction
    data object OnTopModalLocationClick : SearchResultsAction
    data object OnTopModalDateClick : SearchResultsAction
    data object OnTopModalRoomGuestsClick : SearchResultsAction
    data object OnTopModalSpecialRatesClick : SearchResultsAction
    data object OnTopModalApplyClick : SearchResultsAction
    data object OnUsePointsToggle : SearchResultsAction
    data class OnQuickAccessFilterClick(val amenity: Amenity) : SearchResultsAction
}