package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListComposeItem

data class RoomListState(
    val isToolbarVisible: Boolean = false,
    val isPropertyLoading: Boolean = true,
    val isRefreshing: Boolean = false,

        // property info
    val brandCode: String? = null,
    val brandName: String? = null,
    val propertyHasUniqueLogo: Boolean = false,
    val brandLogo: Int? = null,
    val propertyCode: String? = null,
    val hotelImageUrl: String? = null,
    val imageCaption: String? = null,
    val hotelName: String? = null,
    val hotelNameContentDescription: String? = null,

        //custom brand
    val customBrandHeaderInfo: CustomBrandHeaderInfo? = null,

        // header info
    val datesSelected: String = "",
    val roomsAndGuestsSelected: String = "",
    val isError: Boolean = false,

        //Filter
    val selectedFilters: List<String> = emptyList(),

        // rooms
    val roomCardListItems: List<RoomListComposeItem> = emptyList(),
    val roomListChipsState: RoomListChipsState = RoomListChipsState(),
    // For only MBop offer room cards
    val offerCardListItems: List<RoomListComposeItem> = emptyList(),
    // True if hasOffer in Room List page && Offer Toggle on
    val isShowingOfferOnlyRooms: Boolean = false
)
