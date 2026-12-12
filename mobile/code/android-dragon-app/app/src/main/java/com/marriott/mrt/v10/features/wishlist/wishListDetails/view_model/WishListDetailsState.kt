package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListDetailsItem

/**
 * Data class for Wishlist Details State
 * @property title - Name of Wishlist
 * @property reviewRating - Rating provided for property
 * @property propertiesSaved - Number of saved properties
 * @property wishListDetailsItems - Property details
 * @property badgeCount - filter selected count
 * @property badgeVisible - handle to make textview visible or invisible
 */
data class WishListDetailsState(
        val title: String? = null,
        val reviewRating: String? = null,
        val propertiesSaved: String = "",
        val isDataLoading: Boolean = true,
        val wishListDetailsItems: List<GenericItem> = listOf(),
        val isMapViewVisible: Boolean = false,
        val selectedMarkerTile: WishListDetailsItem? = null,
        val showMarkerTile: Boolean = false,
        @DrawableRes
        val heartIcon: Int = R.drawable.ic_heart_filled_10,
        val firstLat: Double = 0.0, // First favorite property latitude
        val firstLong: Double = 0.0, // First favorite property longitude
        val badgeCount: String = "0",
        val badgeVisible: Boolean = false,
)
