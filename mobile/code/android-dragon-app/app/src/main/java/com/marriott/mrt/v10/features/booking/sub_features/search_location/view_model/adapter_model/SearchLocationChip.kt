package com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class to hold special location options for Search Location -> Chips
 * Invision - https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clb5i261v000501793ti0at59/play
 */
enum class SearchLocationChip(
        @StringRes val labelResId: Int,
        @StringRes val locationText: Int,
        @DrawableRes val iconResId: Int,
) {
    NEARBY(labelResId = R.string.NEARBY, locationText = R.string.CURRENT_LOCATION, iconResId = R.drawable.ic_nearby_10),
    CHINA_CITY_PICK_LIST(
            labelResId = R.string.SEARCH_CATEGORY_DESTINATIONS,
            locationText = R.string.SEARCH_CATEGORY_DESTINATIONS,
            iconResId = R.drawable.ic_my_accounts_hotel_owner_10
    ),
}
