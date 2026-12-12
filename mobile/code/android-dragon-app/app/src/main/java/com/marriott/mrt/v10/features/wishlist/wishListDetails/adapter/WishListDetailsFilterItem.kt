package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class WishListDetailsFilterItem(
        val label: String,
        @DrawableRes val labelIcon: Int
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_details_filter_tile_10
}
