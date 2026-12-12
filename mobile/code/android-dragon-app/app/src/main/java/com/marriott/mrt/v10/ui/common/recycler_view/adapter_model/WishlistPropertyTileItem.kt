package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

/**
 * Tile with Hotel name, image and body text
 * Use for Wishlist property information tiles.
 *
 * https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/cllr4iqwf0leo01a03nbm1o0z/play
 */
data class WishlistPropertyTileItem(
        val title: String?,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String?,
        val imageUrl: String?,
        val propertyCode: String,
        private val offerCount: Int,
        val action: WishlistPropertyTileAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_property_tile_item_10
    override fun getItemActionCallback() = action
    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()
}

interface WishlistPropertyTileAction : GenericItemActionCallback {
    fun onWishlistPropertyClicked(propertyCode: String)
}
