package com.marriott.mrt.v10.features.booking.sub_features.home.view_model.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

/**
 * A DEM CardView with a title, hotel logo, and image as background with
 * two layouts Square, Landscape
 */
data class ExplorePropertyTileItem(
        override val adobeTargetKey: String,
        override val headlineText: String,
        override val imageUrl: String,
        val brandCode: String,
        @DrawableRes val hotelLogoImageRes: Int,
        override val destinationUrl: String?,
        override val analyticsName: String?,
        override val itemIndex: Int,
        override val totalCards: Int,
        override val tileDescription: String,
        override val metaTags: String,
        override val category: String,
        override val isBrowserAuthRequired: Boolean,
        private val isLandscape: Boolean,
        private val analytics: BaseAnalytics?,
        private val event: (obj: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        action = event,
        isBrowserAuthRequired = isBrowserAuthRequired
) {

    companion object {
        const val BRAND_CODE_LONGER_STAYS_HOMES_VILLAS = "HV"
    }

    override fun getLayoutId() = if (isLandscape) {
        R.layout.list_item_booking_home_explore_property_landscape_tile_item_10
    } else {
        R.layout.list_item_booking_home_explore_property_square_tile_item_10
    }
}

/**
 * Maps a list of [DEMContent] to [ExplorePropertyTileItem]s
 *
 * @param event the lambda to execute when each tile is clicked.
 */
fun List<DEMContent>.toExplorePropertyTileItems(
        isLandscape: Boolean = false,
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit,
): List<ExplorePropertyTileItem> = mapIndexed { index, it ->
    it.toExplorePropertyTileItem(
            isLandscape = isLandscape,
            itemIndex = index + 1,
            totalCards = size,
            analytics = analytics,
            event = event
    )
}

/**
 * Map [DEMContent] to an [ExplorePropertyTileItem]
 *
 * @param isLandscape if the tile should display in landscape, otherwise square
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toExplorePropertyTileItem(
        isLandscape: Boolean = false,
        itemIndex: Int,
        totalCards: Int,
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit
) = ExplorePropertyTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = MainApplication.instance.brandInfo.getBrandName(brandCode) ?: headLineText,
        itemIndex = itemIndex,
        totalCards = totalCards,
        tileDescription = MainApplication.instance.brandInfo.getBrandName(brandCode)
                ?: headLineText,
        imageUrl = imageUrl,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        brandCode = brandCode,
        hotelLogoImageRes = MainApplication.instance.brandInfo.getBrandLogoWithoutExclusions(brandCode).getOrDefault(),
        isLandscape = isLandscape,
        metaTags = metaTag,
        category = category,
        analytics = analytics,
        event = event,
        isBrowserAuthRequired = isBrowserAuthRequired
)
