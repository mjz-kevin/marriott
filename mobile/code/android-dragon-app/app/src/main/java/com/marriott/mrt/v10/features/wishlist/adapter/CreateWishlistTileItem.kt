package com.marriott.mrt.v10.features.wishlist.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Model class which contains the data for Sub Header Tile
 */
data class CreateWishlistTileItem(
        @StringRes val titleRes: Int,
        @StringRes val subTitleRes: Int,
        val action: CreateWishlistButtonItemAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_create_wishlist_tile_10

    override fun getItemActionCallback() = action
}

interface CreateWishlistButtonItemAction : GenericItemActionCallback {
    fun onClickCreateWishlist()
}
