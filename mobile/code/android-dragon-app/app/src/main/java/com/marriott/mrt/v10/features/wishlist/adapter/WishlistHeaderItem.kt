package com.marriott.mrt.v10.features.wishlist.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class WishlistHeaderItem(
        val action: AddToWishlistButtonItemAction
) : GenericItem() {

    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_header_10

    override fun getItemActionCallback(): GenericItemActionCallback = action

}

interface AddToWishlistButtonItemAction : GenericItemActionCallback {
    fun onClickAddToWishlist()
}
