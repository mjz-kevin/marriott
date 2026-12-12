package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

/**
 * Tile with Hotel name, image and body text
 * Use for RecentlyViewed and RecentStay information tiles.
 *
 * https://marriott.invisionapp.com/d/main/#/console/18817242/430370520/inspect
 */
data class RecentPropertyTileItem(
        val title: String?,
        val subTitle: String? = null,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String?,
        val imageUrl: String?,
        val propertyCode: String,
        private val offerCount: Int,
        val action: RecentPropertyTileAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_recent_property_tile_10
    override fun getItemActionCallback() = action
    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()
}

interface RecentPropertyTileAction : GenericItemActionCallback {
    fun onRecentPropertyClicked(propertyCode: String)
}
