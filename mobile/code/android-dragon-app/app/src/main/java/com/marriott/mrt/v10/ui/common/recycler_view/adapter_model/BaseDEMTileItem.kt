package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.core.net.toUri
import com.google.android.gms.common.internal.Objects
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.networking.dem.response.BulletItems

// TODO once Jetpack Compose conversion is complete, remove GenericItem parent class
/**
 *  An abstract super class for all the item classes representing DEM content.This class implements
 *  the common attributes all DEM item class should have.
 *
 *  Items extending this will automatically track their "impressions" and click events for
 *  analytics. This tracking requires the following fields to be populated by the constructor:
 *  [analyticsName], [category], [metaTags], [baseAdobeTargetKey], [baseItemIndex], [baseAnalytics].
 *  Note that [baseAdobeTargetKey] and [baseItemIndex] are intentionally not open for overriding
 *  because these need to be populated in this base classes init block to support the automatic
 *  analytics tracking.
 */
abstract class BaseDEMTileItem(
        open val adobeTargetKey: String? = null,
        open val analyticsName: String?,
        open val category: String?,
        open val metaTags: String?,
        open val itemIndex: Int? = null,
        open val imageUrl: String? = null,
        open val headlineText: String? = null,
        open val bodyText: String? = null,
        open val totalCards: Int? = null,
        open val tileDescription: String? = null,
        open val callToActionText: String? = null,
        open val callToActionText2: String? = null,
        open val destinationUrl: String? = null,
        open val destinationUrl2: String? = null,
        open val baseUrl: String? = null,
        open val offerTag: String? = null,
        open val layoutHint: String? = null,
        open val flexibleLineupAnalyticsCategory: String? = null,
        open val imageAltTag: String? = null,
        open val isLoyaltyOffer: Boolean = false,
        open val isBrowserAuthRequired: Boolean = false,
        open val offerIcon: String? = null,
        open val showBadgeIcon: Boolean = false,
        open val showOfferTag: Boolean = false,
        open val sectionHeaderText: String? = null,
        open val sectionFooterText: String? = null,
        open val bullets: List<BulletItems>? = null,
        protected val baseAdobeTargetKey: String?,
        protected val baseItemIndex: Int?,
        protected val baseAnalytics: BaseAnalytics?,
        val action: (obj: BaseDEMTileItem) -> Unit
) : GenericItem(), DEMTileAction {

    companion object {
        private const val MCD_QUERY_PARAMETER_KEY = "mcd"
    }

    init {
        addToTrackAnalyticsImpressions()
    }

    open val linkDescription: String?
        get() {
            return try {
                val destination = destinationUrl?.toUri()
                if (destination?.isHierarchical == true) {
                    destination.getQueryParameter(MCD_QUERY_PARAMETER_KEY) ?: analyticsName
                } else {
                    analyticsName
                }
            } catch (e: Exception) {
                TLogger.e("BaseDEMTileItem", "Error parsing URL: $destinationUrl", e)
                analyticsName
            }
        }

    override fun onItemClicked() {
        trackAnalyticsClick()
        action(this)
    }

    override fun getItemActionCallback(): DEMTileAction = this

    override fun hashCode(): Int {
        return Objects.hashCode(imageUrl, headlineText, bodyText, callToActionText, destinationUrl)
    }

    /**
     * This method is called when [BaseDEMTileItem] is constructed. It adds this item to the list of
     * DEM/Adobe items to automatically track impressions for. If an item needs to track impressions
     * manually in a unique way, it can override this method to modify this default behavior.
     *
     * Note: because this is called from the base class init block, some child constructor values
     * may not be set yet depending on how this is called/used.
     */
    open fun addToTrackAnalyticsImpressions() {
        baseAnalytics?.addDEMTileForImpressions("$baseAdobeTargetKey-$baseItemIndex", this)
    }

    /**
     * This method is called when the [onItemClicked] tile action is triggered. By default this
     * will call [baseAnalytics] trackDEMTileClick(), but if an item needs to track a click in a
     * unique way it can override this method to handle it or just to prevent the default tracking.
     */
    open fun trackAnalyticsClick() {
        baseAnalytics?.trackDEMTileClick(getAnalyticsDynamicContentValue())
    }

    /**
     * This method is called by [BaseAnalytics.trackDEMTileImpressions] when the View State is
     * updated. By default this will return the mhr.dynamiccontent analytics value for this tile.
     * Overriding this will allow individual tiles to do additional impression tracking if needed
     * and/or returning null here will exclude the tile from the app-wide MBox/DEM impression tracking.
     */
    open fun trackAnalyticsImpression(): String? = getAnalyticsDynamicContentValue()

    /**
     * Provides the mhr.dynamiccontent value that will be provided with click and impressions events
     * for this tile. If a specific tile needs to modify what data is tracked, it can override this
     * method and customize the value for both the click and impression tracking. If only one of
     * those needs to be customized, you can override the specific [trackAnalyticsClick] or
     * [trackAnalyticsImpression] method.
     */
    open fun getAnalyticsDynamicContentValue() = Value.mboxDynamicContent(
            lane = baseAdobeTargetKey.getOrDefault(),
            category = category.getOrDefault(),
            analyticsName = analyticsName.getOrDefault(),
            metaTags = metaTags.getOrDefault(),
            position = itemIndex.getOrDefault(1).toString()
    )
}

interface DEMTileAction : GenericItemActionCallback {
    fun onItemClicked()
}
