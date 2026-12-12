package com.marriott.mrt.v10.features.wishlist.view_model

import com.marriott.components.generic_adapter.GenericItem

data class WishListState(
        val wishListItems: List<GenericItem> = listOf(),
        val isRetry: Boolean = false
)
