package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model

import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo

data class RoomRateListState(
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

    val isOnePageRlmEnabled: Boolean = false,
    // rooms
    val roomCardListItems: List<Any> = emptyList()
)
