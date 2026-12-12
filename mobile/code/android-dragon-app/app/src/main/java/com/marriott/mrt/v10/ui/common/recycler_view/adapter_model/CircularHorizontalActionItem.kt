package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemExperiencesDetailsItem

/**
 * A single, contained UI component that is easy to scan and communicate the action when tapped.
 * This is grouped in a horizontal alignment.
 *
 * [Figma](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=26891-623954&m=dev)
 */
data class CircularHorizontalActionItem(
        override val adobeTargetKey: String? = null,
        override val analyticsName: String? = null,
        override val category: String? = null,
        override val metaTags: String? = null,
        override val itemIndex: Int? = null,
        override val imageUrl: String? = null,
        override val headlineText: String? = null,
        override val bodyText: String? = null,
        override val totalCards: Int? = null,
        override val tileDescription: String? = null,
        override val callToActionText: String? = null,
        override val destinationUrl: String? = null,
        override val baseUrl: String? = null,
        override val imageAltTag: String? = null,
        override val isLoyaltyOffer: Boolean = false,
        override val layoutHint: String? = null,
        override val offerTag: String? = null,
        override val showOfferTag: Boolean = false,
        override val offerIcon: String? = null,
        override val showBadgeIcon: Boolean = false,
        @DrawableRes val itemIconResId: Int? = null,
        @DrawableRes val itemIconTint: Int? = null,
        val analytics: BaseAnalytics? = null,
        val event: (url: BaseDEMTileItem) -> Unit,
        private val displayWithCardImageView: Boolean = false
) : BaseDEMTileItem(
        adobeTargetKey = adobeTargetKey,
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        itemIndex = itemIndex,
        imageUrl = imageUrl,
        headlineText = headlineText,
        bodyText = bodyText,
        destinationUrl = destinationUrl,
        baseUrl = baseUrl,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        action = event
) {
    override fun getLayoutId() = if (displayWithCardImageView) {
        R.layout.list_item_circular_horizontal_item_card_image_10
    } else {
        R.layout.list_item_circular_horizontal_item_10
    }
}

fun List<DEMContent>.toCircularHorizontalActionItems(
        analytics: BaseAnalytics?,
        displayWithCardImageView: Boolean = false,
        event: (url: BaseDEMTileItem) -> Unit
): List<CircularHorizontalActionItem> = map { demContent ->
    demContent.toCircularHorizontalActionItem(
            analytics = analytics,
            displayWithCardImageView = displayWithCardImageView,
            event = event
    )
}

fun DEMContent.toCircularHorizontalActionItem(
        analytics: BaseAnalytics?,
        displayWithCardImageView: Boolean = false,
        event: (url: BaseDEMTileItem) -> Unit
) = CircularHorizontalActionItem(
        adobeTargetKey = adobeTargetKey,
        imageUrl = imageUrl,
        headlineText = headLineText,
        bodyText = bodyText,
        category = category,
        metaTags = metaTag,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        baseUrl = baseUrl,
        analytics = analytics,
        event = event,
        displayWithCardImageView = displayWithCardImageView
)

fun List<EarnRedeemExperiencesDetailsItem>.toCircularHorizontalActionItems(
        contentResolver: MRTContentResolver,
        action: (BaseDEMTileItem) -> Unit
): List<CircularHorizontalActionItem> {
    return mapIndexed { index, itemData ->
        CircularHorizontalActionItem(
                itemIndex = index,
                itemIconResId = itemData.iconResId,
                itemIconTint = itemData.iconTint,
                destinationUrl = itemData.destinationUrl,
                headlineText = itemData.titleResId?.let { contentResolver.getString(it) },
                bodyText = itemData.subTitleResId?.let {
                    if (itemData.earningPoints != -1 && itemData.requiredSpendAmount != -1) {
                        contentResolver.getString(
                                it,
                                itemData.earningPoints,
                                itemData.requiredSpendAmount
                        )
                    } else {
                        contentResolver.getString(it)
                    }
                },
                event = action
        )
    }
}
