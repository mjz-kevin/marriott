package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class WishlistDetailsEmptyItem(
        val action: WishlistDetailsEmptyTileAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_empty_wishlist_details_10

    override fun getItemActionCallback(): GenericItemActionCallback = action
}

interface WishlistDetailsEmptyTileAction : GenericItemActionCallback {
    fun onClickStartBrowsing()
}
