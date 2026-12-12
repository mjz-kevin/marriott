package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

/**
 * Mbox Tile Item for Max Properties.
 */
data class HotelDetailsMaxMboxTileItem(
        override val adobeTargetKey: String,
        override val headlineText: String,
        override val analyticsName: String?,
        override val metaTags: String,
        override val category: String,
        override val bodyText: String,
        override val imageUrl: String,
        override val callToActionText: String,
        override val destinationUrl: String,
        private val analytics: BaseAnalytics?,
        private val isLuxury: Boolean,
        private val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {
    val bottomMargin = if (isLuxury) 8.px() else 0.px()
    override fun getLayoutId() = R.layout.trips_item_hotel_details_max_mbox_tile_10
}

/**
 * Mapper for [DEMContent] -> [HotelDetailsMaxMboxTileItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toHotelDetailsMaxMboxTileItem(
        analytics: BaseAnalytics,
        isLuxury: Boolean,
        event: (url: BaseDEMTileItem) -> Unit
) = HotelDetailsMaxMboxTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = headLineText,
        analyticsName = analyticsName,
        metaTags = metaTag,
        category = category,
        bodyText = bodyText,
        imageUrl = imageUrl,
        analytics = analytics,
        callToActionText = callToActionText,
        destinationUrl = destinationUrl,
        isLuxury = isLuxury,
        event = event
)
