package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import android.view.View
import android.widget.TextView
import com.marriott.components.view_extensions.setTextFromResourceId
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.FilterType
import com.marriott.mrt.v10.core.util.ADAUtils.buildSectionContentDescription

/**
 * An image, label, and checkbox for the selectable amenities the user can filter by on the
 * WishListResultFiltersFragment screen.
 */
data class WishListFilterAmenityTileItem(
        val amenity: Amenity,
        private val amenityLabel: String?,
        private val initialIsChecked: Boolean = false,
        override val initialIsEnabled: Boolean = true,
) : WishListFilterCheckBoxTileItem(
        label = amenityLabel,
        iconResId = amenity.iconResId,
        initialIsChecked = initialIsChecked,
        initialIsEnabled = initialIsEnabled
) {
    /**
     * Returns the header layout for any [WishListFilterCheckBoxTileItem].
     * For the sections that have no header, returns null.
     */
    override fun getHeaderLayoutId(): Int? {
        return when (amenity.filterPosition?.filterType) {
            FilterType.ACTIVITIES, FilterType.TRANSPORTATION,
            FilterType.BUSINESS_AND_EVENTS
            -> R.layout.loyalty_list_item_wishlist_map_filter_subheader_tile_10

            else -> null
        }
    }

    /**
     * Set the title within the header view, if relevant.
     */
    override fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        amenity.filterPosition?.filterType?.headingResId?.let {
            view.findViewById<TextView>(R.id.item_booking_filter_subheader_title_text_view)
                    ?.setTextFromResourceId(it)

            return view.buildSectionContentDescription(it, sectionCount)
        }

        return null
    }

    override fun sectionMatcher() = amenity.filterPosition?.filterType?.ordinal ?: getLayoutId()
}
