package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.widget.ImageView.ScaleType
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.databinding.ListItemRecentPropertyTile10Binding
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository

/**
 * Horizontal tile with a primary image, title and description and text.  Can represent either recently viewed
 * properties or recently viewed group events.
 *
 * https://marriott.invisionapp.com/d/main/#/console/18817242/430370520/inspect
 *
 * @param type - The [RecentViewedRepository.RecentlyViewedType] that this tile is meant to represent, either property or event.
 * @param title - The string to display on the tile.
 * @param subTitle - The subtitle string to display on the tile.
 * @param itemIndex - The index of this item in the overall display of recent tiles.
 * @param totalCards - The total number of cards in the overall display of recent tiles.
 * @param tileDescription - Description to accompany this tile.
 * @param imageUrl - The URL of the primary image to display.
 * @param itemCode - The identifier of either the recently viewed property (property code) or event (event id).
 * @param itemTypeCode - The identifier for the event type code (corp or group)
 * @param offerCount - Offer count specific to this tile.
 * @param actions - Corresponding actions for this tile item.
 */
data class RecentlyViewedTileItem(
        val type: RecentViewedRepository.RecentlyViewedType,
        val title: String?,
        val subTitle: String? = null,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String?,
        val imageUrl: String?,
        val itemCode: String,
        val itemTypeCode: String? = null,
        private val offerCount: Int,
        val actions: RecentlyViewedTileItemActions
) : GenericItem() {

    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()

    val defaultImageRes: Int =
            when (type) {
                RecentViewedRepository.RecentlyViewedType.PROPERTY -> R.drawable.mbop_default_01
                RecentViewedRepository.RecentlyViewedType.EVENT -> R.drawable.ic_group_event_placeholder
            }

    override fun getLayoutId() = R.layout.list_item_recent_property_tile_10

    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)

        // set scaling type of image based on whether we are showing an image or an icon
        if (type == RecentViewedRepository.RecentlyViewedType.EVENT && imageUrl.isNullOrEmpty()) {
            (binding as ListItemRecentPropertyTile10Binding).recentPropertyImageView.scaleType = ScaleType.CENTER
        } else {
            (binding as ListItemRecentPropertyTile10Binding).recentPropertyImageView.scaleType = ScaleType.CENTER_CROP
        }
    }
}

interface RecentlyViewedTileItemActions : GenericItemActionCallback {
    fun onRecentlyViewedItemClicked(
            type: RecentViewedRepository.RecentlyViewedType,
            itemCode: String,
            itemTypeCode: String?
    )
}
