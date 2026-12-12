package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListMapViewPropertyTypeFilterTile

data class WishListFilterResultState(
        val filterSections: List<GenericItem> = emptyList(),
        val selectedPropertyTypeCount: String? = null,
        val propertyTypeList: List<WishListMapViewPropertyTypeFilterTile> = emptyList(),
        val showResultsButtonText: String = "",
        val isButtonLoading: Boolean = false,
)
