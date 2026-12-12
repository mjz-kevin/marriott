package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent

/**
 * A CardView Tile with headline text, body text and an image
 *
 * https://marriott.invisionapp.com/d/main/#/console/18817242/430370520/inspect
 */
data class ThingsToDoTileItem(
        override val adobeTargetKey: String,
        override val headlineText: String?,
        override val bodyText: String?,
        override val itemIndex: Int,
        override val totalCards: Int,
        override val tileDescription: String,
        override val imageUrl: String?,
        override val destinationUrl: String = "",
        override val analyticsName: String?,
        override val category: String,
        override val metaTags: String,
        private val analytics: BaseAnalytics?,
        private val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        action = event
) {
    override fun getLayoutId() = R.layout.list_item_home_things_to_do_tile_item_10
}

/**
 * Maps a list of [DEMContent] to [ThingsToDoTileItem]s
 *
 * @param event the lambda to execute when each tile is clicked.
 */
fun List<DEMContent>.toThingsToDoTileItems(
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit
) = mapIndexed { index, it ->
    it.toThingsToDoTileItem(
            itemIndex = index + 1,
            totalCards = size,
            analytics = analytics,
            event = event
    )
}

/**
 * Map [DEMContent] to an [ThingsToDoTileItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toThingsToDoTileItem(
        itemIndex: Int,
        totalCards: Int,
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit
) = ThingsToDoTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = headLineText,
        bodyText = bodyText,
        itemIndex = itemIndex,
        totalCards = totalCards,
        tileDescription = listOf(headLineText, bodyText).joinToString(),
        imageUrl = imageUrl,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        metaTags = metaTag,
        category = category,
        analytics = analytics,
        event = event
)
