package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A tile containing a title and subtitle in vertical orientation
 */
data class TitleSubtitleTileItem(
        val title: String,
        val subtitle: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.platform_item_title_subtitle_10
}
