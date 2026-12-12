package com.marriott.mrt.v10.features.home.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_HERO_BOTTOM
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_HERO_TOP
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import java.util.Objects

/**
 * Redesigned Home Hero tile item. Based on the [layoutHint] value, this item will render
 * the appropriate layout.
 */
data class HomeHeroTileItem(
        override val adobeTargetKey: String?,
        override val category: String,
        override val metaTags: String,
        override val headlineText: String?,
        override val callToActionText: String?,
        override val callToActionText2: String?,
        override val destinationUrl: String?,
        override val destinationUrl2: String?,
        override val imageUrl: String?,
        override val analyticsName: String?,
        override val layoutHint: String,
        override val flexibleLineupAnalyticsCategory: String?,
        val categorySearchList: List<DEMContent>,
        val heroAction: HomeHeroActions? = null,
        val callToActionImageName2: String?,
        private val analytics: BaseAnalytics?,
        private val event: (item: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {

    companion object {
        // Supported layout hints
        private const val HERO_ALT_SEARCH_TOP = "hero_AltSearchTop" // v3
        private const val HERO_ALT_SEARCH_BOTTOM = "hero_AltSearchBottom" // v4
    }

    override fun getLayoutId() = 0

    override fun hashCode(): Int {
        return Objects.hash(callToActionText, imageUrl, destinationUrl, headlineText)
    }

    private val analyticsLocation = when (layoutHint) {
        HERO_ALT_SEARCH_TOP -> LOC_HERO_TOP
        HERO_ALT_SEARCH_BOTTOM -> LOC_HERO_BOTTOM
        else -> ""
    }

    val categorySearchChips = categorySearchList.map {
        CategorySearchChipItem(
                ctaText = it.callToActionText,
                isInverse = layoutHint == HERO_ALT_SEARCH_BOTTOM,
                ctaImageName = it.callToActionImageName,
                destinationUrl = it.destinationUrl,
                analyticsLocation = analyticsLocation
        )
    }

    val contentType: HomeHeroContentType?
        get() = when {
            HomeHeroContentType.OFFER.layoutHints.contains(this.layoutHint) -> HomeHeroContentType.OFFER
            HomeHeroContentType.IMAGE.layoutHints.contains(this.layoutHint) -> HomeHeroContentType.IMAGE
            HomeHeroContentType.SEARCH.layoutHints.contains(this.layoutHint) -> HomeHeroContentType.SEARCH
            else -> null
        }

    enum class HomeHeroContentType(val layoutHints: List<String>) {
        OFFER(listOf("hero_OfferPlacement")),
        IMAGE(listOf("hero_Image", "hero_ImageAndHeadline")),
        SEARCH(listOf("hero_AltSearchBottom"))
    }
}

/**
 * for fallback content , lineUpItems would not be null
 */
@SuppressWarnings("NoEmptyFirstLineInMethodBlock")
fun TargetResponse.toHomeHeroTileItem(analytics: BaseAnalytics? = null): HomeHeroTileItem {
    val content = this.lineUpItems!!.first().sourceContent!!.first()
    return HomeHeroTileItem(
        adobeTargetKey = null,
        category = this.analyticsCategory ?: content.analyticsCategory ?: "",
        metaTags = content.metaTags?.toString() ?: "",
        headlineText = content.headlineText,
        callToActionText = null,
        callToActionText2 = content.callToActionText2,
        destinationUrl = null,
        destinationUrl2 = content.destinationURL2,
        imageUrl = content.imageURL,
        analyticsName = content.analyticsName,
        layoutHint = content.layoutHint!!,
        flexibleLineupAnalyticsCategory = null,
        categorySearchList = emptyList(),
        heroAction = object : HomeHeroActions {

            override fun onSearchBarClicked() {

                /*no-op, used on other screens*/
            }

        },
        callToActionImageName2 = content.callToActionImageName2,
        analytics = analytics,
        event = {}
    )
}

/**
 * Map [DEMContent] to a [HomeHeroTileItem]
 *
 * @param heroAction action to navigate to the destination screen
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toHomeHeroTileItem(
        layoutHint: String,
        categorySearchList: List<DEMContent>,
        analytics: BaseAnalytics,
        flexibleLineupAnalyticsCategory: String?,
        event: (url: BaseDEMTileItem) -> Unit
): HomeHeroTileItem = HomeHeroTileItem(
        adobeTargetKey = adobeTargetKey,
        category = category,
        metaTags = metaTag,
        headlineText = headLineText.orNull(),
        callToActionText = if (callToActionSwapped) null else callToActionText,
        callToActionText2 = if (callToActionSwapped) callToActionText else callToActionText2.orNull(),
        destinationUrl = if (callToActionSwapped) null else destinationUrl,
        destinationUrl2 = if (callToActionSwapped) destinationUrl else destinationUrl2.orNull(),
        imageUrl = imageUrl,
        analyticsName = analyticsName,
        layoutHint = layoutHint,
        categorySearchList = categorySearchList,
        flexibleLineupAnalyticsCategory = flexibleLineupAnalyticsCategory,
        analytics = analytics,
        event = event,
        callToActionImageName2 = callToActionImageName2
)

// TODO remove once all screens that use it have been converted to jetpack compose
interface HomeHeroActions : GenericItemActionCallback {
    fun onSearchBarClicked()
}
