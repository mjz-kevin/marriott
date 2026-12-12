package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.HeaderTile
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

data class AccountHubDemMboxTileItem(
        override val adobeTargetKey: String = "",
        override val headlineText: String? = null,
        override val imageUrl: String = "",
        override val category: String = "",
        override val metaTags: String = "",
        override val destinationUrl: String? = null,
        override val analyticsName: String? = null,
        override val baseUrl: String? = null,
        override val isBrowserAuthRequired: Boolean = false,
        val currentLevelTypeForImageTint: String? = null,
        val isLoading: Boolean = false,
        private val analytics: BaseAnalytics? = null,
        val event: (url: BaseDEMTileItem) -> Unit
) : HeaderTile, BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event,
        isBrowserAuthRequired = isBrowserAuthRequired
) {
    override fun getLayoutId() = 0

    override fun trackAnalyticsClick() {
        analytics?.trackCoBrandTileClick(
                baseAdobeTargetKey.getOrDefault(),
                linkDescription.getOrDefault(),
                metaTags.getOrDefault(),
                category.getOrDefault()
        )
    }

    override fun trackAnalyticsImpression(): String? {
        analytics?.trackCoBrandTileImpression(
                baseAdobeTargetKey.getOrDefault(),
                linkDescription.getOrDefault(),
                metaTags.getOrDefault(),
                category.getOrDefault()
        )
        return super.trackAnalyticsImpression()
    }
}

/**
 * Extension function to create a [AccountHubDemMboxTileItem] from the [DEMContent] we receive. This
 * reduces duplicate code since about half of the data comes directly from DEM, so only the optional
 * and dynamic fields need to be provided.
 */
fun DEMContent.toAccountHubDemMboxTileItem(
        imageUrl: String,
        currentLevelTypeForImageTint: String?,
        tint: Int = 0,
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = AccountHubDemMboxTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = getHeaderLong(),
        imageUrl = imageUrl,
        category = category,
        metaTags = metaTag,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        baseUrl = baseUrl,
        isBrowserAuthRequired = isBrowserAuthRequired,
        currentLevelTypeForImageTint = currentLevelTypeForImageTint,
        analytics = analytics,
        event = event
)
