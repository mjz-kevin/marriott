package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformListItemCardVerticalSquareTileItem10Binding
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository

/**
 * Square tile with a primary image, optional decoration logo, and text.  Can represent either recently viewed
 * properties or recently viewed group events.
 *
 * https://www.figma.com/design/aXDmeFFbtJxuP191VJwQ4T/Book-Overview?node-id=7150-17928&t=O2L3h0fzgBImgHB2-0
 *
 * @param type - The [RecentViewedRepository.RecentlyViewedType] that this tile is meant to represent, either property or event.
 * @param title - The string to display on the tile.
 * @param itemIndex - The index of this item in the overall display of recent tiles.
 * @param totalCards - The total number of cards in the overall display of recent tiles.
 * @param tileDescription - Description to accompany this tile.
 * @param imageUrl - The URL of the primary image to display.
 * @param itemCode - The identifier of either the recently viewed property (property code) or event (event id).
 * @param imageDecorationImageRes - Resource ID used to optionally display a logo decoration over the primary image.
 * @param imageDecorationDescription - Description for the optional image decoration.
 * @param actions - Corresponding actions for this tile item.
 */
data class LocationInputRecentlyViewedTileItem(
        val type: RecentViewedRepository.RecentlyViewedType,
        val title: String,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String,
        val imageUrl: String?,
        val itemCode: String,
        @DrawableRes val imageDecorationImageRes: Int? = null,
        val imageDecorationDescription: String? = null,
        val actions: LocationInputRecentlyViewedTileItemActions
) : GenericItem() {

    val defaultImageRes: Int =
            when (type) {
                RecentViewedRepository.RecentlyViewedType.PROPERTY -> R.drawable.mbop_default_01
                RecentViewedRepository.RecentlyViewedType.EVENT -> R.drawable.ic_group_event_placeholder
            }

    override fun getItemId() = title.hashCode()

    override fun getLayoutId() = R.layout.platform_list_item_card_vertical_square_tile_item_10

    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)

        // set scaling type of image based on whether we are showing an image or an icon
        if (type == RecentViewedRepository.RecentlyViewedType.EVENT && imageUrl.isNullOrEmpty()) {
            (binding as PlatformListItemCardVerticalSquareTileItem10Binding).smallSquareTileItemImageView.scaleType = ImageView.ScaleType.CENTER
        } else {
            (binding as PlatformListItemCardVerticalSquareTileItem10Binding).smallSquareTileItemImageView.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }
}

interface LocationInputRecentlyViewedTileItemActions : GenericItemActionCallback {
    fun onRecentlyViewedItemClicked(
            type: RecentViewedRepository.RecentlyViewedType,
            itemCode: String
    )
}
