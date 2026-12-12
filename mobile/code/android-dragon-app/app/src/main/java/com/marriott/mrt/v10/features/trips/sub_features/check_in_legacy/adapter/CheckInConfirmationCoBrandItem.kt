package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CoBrandBaseDEMTileItem

/**
 * Generic Item for Check In Confirmation CoBrand Item
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInConfirmationCoBrandItem(
        override val adobeTargetKey: String,
        override val analyticsName: String? = null,
        override val destinationUrl: String,
        override val category: String,
        override val metaTags: String,
        override val headlineText: String?,
        override val bodyText: String?,
        private val analytics: BaseAnalytics?,
        val event: (item: BaseDEMTileItem) -> Unit
) : CoBrandBaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {

    override fun getLayoutId() = R.layout.nomad_layout_check_in_co_brand_item_old_10

    /**
     * Adding equals to ignore baseAnalytics so we can do a diff/ compare
     * on the genericItem
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CheckInConfirmationCoBrandItem

        if (adobeTargetKey != other.adobeTargetKey) return false
        if (analyticsName != other.analyticsName) return false
        if (destinationUrl != other.destinationUrl) return false
        if (category != other.category) return false
        if (metaTags != other.metaTags) return false
        if (headlineText != other.headlineText) return false
        if (bodyText != other.bodyText) return false

        return true
    }

    /**
     * Adding hashcode to ignore baseAnalytics so we can do a diff/ compare
     * on the genericItem
     */
    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + adobeTargetKey.hashCode()
        result = 31 * result + (analyticsName?.hashCode() ?: 0)
        result = 31 * result + destinationUrl.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + metaTags.hashCode()
        result = 31 * result + (headlineText?.hashCode() ?: 0)
        result = 31 * result + (bodyText?.hashCode() ?: 0)
        return result
    }
}

/**
 * Extension function to create a [CheckInConfirmationCoBrandItem] from the [DEMContent] we receive. This
 * reduces duplicate code since about half of the data comes directly from DEM, so only the optional
 * and dynamic fields need to be provided.
 */
fun DEMContent.toCheckInConfirmationCoBrandItem(
        destinationUrl: String,
        analytics: BaseAnalytics?,
        event: (item: BaseDEMTileItem) -> Unit
) = CheckInConfirmationCoBrandItem(
        adobeTargetKey = adobeTargetKey,
        analyticsName = analyticsName,
        destinationUrl = destinationUrl,
        category = category,
        metaTags = metaTag,
        headlineText = getHeaderMedium(),
        bodyText = getDescriptionLong(),
        analytics = analytics,
        event = event
)
