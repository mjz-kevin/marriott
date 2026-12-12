package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base

import androidx.annotation.DimenRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A horizontal recyclerview with divider on bottom.
 * This is similar to CarouselBaseTileListItem, with the exception that it allows you
 * to disable the snapping, includes a divider, does not have a header, and does not rely
 * on a type but instead sizes that you pass in.
 */
data class AltCarouselBaseTileListItem(
        val listItems: List<GenericItem> = emptyList(),
        val isDividerVisible: Boolean = false,
        val shouldSnap: Boolean = false,
        val backgroundColor: Int = R.color.content_background,
        val widthBlock: PercentageBlock, //width of individual carousel items, % based on screen width
        val heightBlock: PercentageBlock, //height of carousel item based on % of width of screen
) : GenericItem() {

    enum class PercentageBlock {
        _10,
        _20,
        _30,
        _40,
        _50,
        _60,
        _70,
        _73,
        _80,
        _83,
        _90,
        _100
    }

    @DimenRes
    var tileItemWidthPercent: Int = when (widthBlock) {
        PercentageBlock._10 -> R.dimen.carousel_tile_item_width_ten_percent
        PercentageBlock._20 -> R.dimen.carousel_tile_item_width_twenty_percent
        PercentageBlock._30 -> R.dimen.carousel_tile_item_width_thirty_percent
        PercentageBlock._40 -> R.dimen.carousel_tile_item_width_forty_percent
        PercentageBlock._50 -> R.dimen.carousel_tile_item_width_fifty_percent
        PercentageBlock._60 -> R.dimen.carousel_tile_item_width_sixty_percent
        PercentageBlock._70 -> R.dimen.carousel_tile_item_width_seventy_percent
        PercentageBlock._73 -> R.dimen.carousel_tile_item_width_seventy_three_percent
        PercentageBlock._80 -> R.dimen.carousel_tile_item_width_eighty_percent
        PercentageBlock._83 -> R.dimen.carousel_tile_item_width_eighty_three_percent
        PercentageBlock._90 -> R.dimen.carousel_tile_item_width_ninety_percent
        PercentageBlock._100 -> R.dimen.carousel_tile_item_width_hundred_percent
    }

    override fun getLayoutId(): Int = when (heightBlock) {
        PercentageBlock._10 -> R.layout.platform_list_item_alt_carousel_tile_10_percent_10
        PercentageBlock._20 -> R.layout.platform_list_item_alt_carousel_tile_20_percent_10
        PercentageBlock._30 -> R.layout.platform_list_item_alt_carousel_tile_30_percent_10
        PercentageBlock._40 -> R.layout.platform_list_item_alt_carousel_tile_40_percent_10
        PercentageBlock._50 -> R.layout.platform_list_item_alt_carousel_tile_50_percent_10
        PercentageBlock._60 -> R.layout.platform_list_item_alt_carousel_tile_60_percent_10
        PercentageBlock._70 -> R.layout.platform_list_item_alt_carousel_tile_70_percent_10
        PercentageBlock._73 -> R.layout.platform_list_item_alt_carousel_tile_73_percent_10
        PercentageBlock._80 -> R.layout.platform_list_item_alt_carousel_tile_80_percent_10
        PercentageBlock._83 -> R.layout.platform_list_item_alt_carousel_tile_83_percent_10
        PercentageBlock._90 -> R.layout.platform_list_item_alt_carousel_tile_90_percent_10
        PercentageBlock._100 -> R.layout.platform_list_item_alt_carousel_tile_100_percent_10
    }
}
