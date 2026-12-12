package com.marriott.mrt.v10.core.analytics

import com.marriott.mrt.R
import com.marriott.mrt.core.analytics.BaseAnalyticsContract
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.features.discovery.loyalty.model.MerchandiseTrackingBlock
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.BranchEvent
import java.util.StringJoiner

/**
 * Base class that all analytics classes should extend. This works with MarriottBaseViewModel and
 * MarriottBaseViewModelFragment to support automatic page view tracking using LifecycleObserver.
 */
abstract class BaseAnalytics(val marriottAnalytics: MarriottAnalytics) : BaseAnalyticsContract {
    companion object {

        private const val HOME_SCREEN = "HOME"
        private const val DISCOVER_SCREEN = "DISCOVER"
        private const val TRIPS_SCREEN = "TRIPS"
        private const val WISHLIST_SCREEN = "WISHLIST"
        private const val ACCOUNT_HUB_SCREEN = "ACCOUNT HUB"

    }

    private val tag: String? by lazy { this.javaClass.simpleName }
    private val trackingDEMTiles = mutableMapOf<String, Pair<BaseDEMTileItem, Long>>()
    private var demTileTimestamp = System.currentTimeMillis()

    /**
     * Implement to return the page name for the given page. When non-null, this page view will
     * automatically be tracked. Return null here for special cases where we may want to handle page
     * view tracking differently.
     */
    abstract fun pageName(): String?

    /**
     * Indicates whether this page's PageView will be allowed to batch with the rest of
     * the Adobe Analytics calls. Defaults to true. See AnalyticsBatcher.kt for more info.
     */
    open fun allowBatching(): Boolean = true

    /**
     * This method is called automatically during onViewCreated() lifecycle events by
     * MarriottBaseViewModelFragment. When [pageName] returns a non-null value, this will call
     * [trackPageView] to track page views.
     */
    override fun onViewCreated() {
        pageName()?.let { name ->
            trackPageView(name)
            marriottAnalytics.resetPageEventTrackingMap(name)
        }

        trackDEMTileImpressions(true)
    }

    /**
     * Method to track the signIn success from the source like Home, Trips, Accounts, Book
     * @param sourceDestinationId - Source Destination Id
     */
    override fun trackSignInSuccessWithSourcePageName(sourceDestinationId: Int) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(getSourcePageName(sourceDestinationId)).apply {
                    contextData[MarriottAnalyticsConstants.MHR + "logins"] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    /**
     * Method to track page views.
     *
     * This method is called automatically during onViewCreated() lifecycle events to track page views
     * when pageName() returns a non-null value. This can also be overridden to avoid this behavior
     * in special scenarios.
     *
     * When pageName() returns a null value, this can be called manually to handle tracking page
     * views for special scenarios.
     */
    open fun trackPageView(pageName: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName = pageName, allowBatching = allowBatching())
        )
    }

    /**
     * Adds the DEM/Mbox tile to the list of tiles that will be used to send mbox impression data.
     * The tile is stored along with a timestamp so the data will only be tracked once.
     *
     * @param key the key to store the tile with. This is provided as a parameter in case a tile
     * ever needs to provide a more unique key for itself.
     * @param demTile the tile to track impression analytics data for
     */
    fun addDEMTileForImpressions(key: String, demTile: BaseDEMTileItem) {
        if (trackingDEMTiles[key] == null) {
            trackingDEMTiles[key] = Pair(demTile, demTileTimestamp)
        }
    }

    /**
     * Call to track impressions for tiles added using [addDEMTileForImpressions]. This is called
     * automatically whenever the viewState is updated. This also updates the timestamp so if the
     * viewState is updated more than once, we won't duplicate impression events for previously
     * tracked tiles.
     *
     * @param trackAll true will track all tiles added regardless of timestamp. This is used when
     * the UI lifecycle is resumed.
     */
    override fun trackDEMTileImpressions(trackAll: Boolean) {
        val demTileItemsToTrack = trackingDEMTiles.values
                .filter { trackAll || it.second == demTileTimestamp }
                .map { it.first }

        val dynamicContentStringJoiner = StringJoiner("|")
        demTileItemsToTrack.forEach { demTileItem ->
            val tileDynamicContent = demTileItem.trackAnalyticsImpression()
            if (tileDynamicContent?.isNotEmpty() == true) {
                dynamicContentStringJoiner.add(tileDynamicContent)
            }
        }

        val dynamicContent: String = dynamicContentStringJoiner.toString()
        if (dynamicContent.isNotEmpty()) {
            marriottAnalytics.trackState(
                    AnalyticsEvent.State(pageName().getOrDefault()).apply {
                        demImpressions(dynamicContent, demTileItemsToTrack)
                    }
            )
        }

        demTileTimestamp = System.currentTimeMillis()
    }

    /**
     * Call to track a click event for a DEM/MBox tile.
     */
    fun trackDEMTileClick(dynamicContent: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    demClick(dynamicContent)
                }
        )
    }

    /**
     * Call to track an impression event for CoBrand tiles.
     */
    fun trackCoBrandTileImpression(
            adobeTargetKey: String,
            linkDescription: String,
            metaTags: String,
            category: String
    ) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    coBrandImpression(adobeTargetKey, linkDescription, metaTags, category)
                }
        )
    }

    /**
     * Call to track a click event for CoBrand tiles.
     */
    fun trackCoBrandTileClick(
        adobeTargetKey: String,
        linkDescription: String,
        metaTags: String,
        category: String
    ) {
        marriottAnalytics.trackState(
            AnalyticsEvent.State(pageName().getOrDefault()).apply {
                uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, linkDescription)
                coBrandClick(adobeTargetKey, linkDescription, metaTags, category)
            }
        )
    }

    /**
     * Call to track a click-to-expand event for CoBrand Spotlight Benefit tile.
     */
    fun trackCoBrandSpotlightExpansionClick(
            adobeTargetKey: String,
            linkDescription: String,
            metaTags: String,
            category: String
    ) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, linkDescription)
                    coBrandSpotlightExpansionClick(adobeTargetKey, linkDescription, metaTags, category)
                }
        )
    }

    /**
     * Utility function for creating and firing branch events in a clean pattern.
     */
    fun logBranchEvent(eventName: BRANCH_STANDARD_EVENT, func: (BranchEvent.() -> Unit)? = null) =
            marriottAnalytics.logBranchEvent(eventName, func)

    /**
     * To track register promotion event
     */
    fun trackRegisterClick(promoTitle: String, promotionId: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName().orEmpty(), "Rewards Summary|Promotions").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, promoTitle)
                    contextData[MarriottAnalyticsConstants.MHR + "promotionregistration"] =
                            promotionId
                }
        )
    }

    private fun getSourcePageName(sourceDestinationId: Int): String {
        return when (sourceDestinationId) {
            R.id.homeFragment -> HOME_SCREEN
            R.id.discoverFragment -> DISCOVER_SCREEN
            R.id.tripsFragment -> TRIPS_SCREEN
            R.id.wishlistFragment -> WISHLIST_SCREEN
            R.id.accountHubFragment -> ACCOUNT_HUB_SCREEN
            else -> ""
        }
    }

    fun trackDEMTileClick(baseAdobeTargetKey: String, tracking: TargetTracking?, position: Int = 1) {
        tracking ?: return

        trackDEMTileClick(
                Value.mboxDynamicContent(
                        lane = baseAdobeTargetKey.getOrDefault(),
                        category = tracking.analyticsCategory.getOrDefault(),
                        analyticsName = tracking.analyticsName.getOrDefault(),
                        metaTags = tracking.metaTags.getOrDefault(),
                        position = position.toString()
                )
        )
    }

    fun trackDEMTileImpression(baseAdobeTargetKey: String, tracking: TargetTracking?, position: Int = 1) {
        tracking ?: return

        val dynamicContent = Value.mboxDynamicContent(
                lane = baseAdobeTargetKey.getOrDefault(),
                category = tracking.analyticsCategory.getOrDefault(),
                analyticsName = tracking.analyticsName.getOrDefault(),
                metaTags = tracking.metaTags.getOrDefault(),
                position = position.toString()
        )
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    contextData[Key.MBOX_MESSAGE_LOAD] = Value.VAL_1
                    contextData[Key.DYNAMIC_CONTENT] = dynamicContent
                }
        )
    }

    protected fun trackClick(
        action: String,
        uriPageName: String? = pageName(),
        section: String? = null,
        uriAction: String = action,
        customData: Map<String, String>? = null,
    ) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(
                pageName = pageName().orEmpty(),
                action = action,
            ).apply {
                contextData[Key.URI] =
                    buildString {
                        append(uriPageName)
                        if (section != null) {
                            append("|$section")
                        }
                        append("|$uriAction")
                    }
                contextData[Key.LINK_CLICKS] = Value.VAL_1
                customData?.run {
                    contextData.putAll(this)
                }
            }
        )
    }

    fun trackCmsMerchandiseClick(
        tracking: MerchandiseTrackingBlock?,
        pageName: String,
        position: Int = 1,
    ) {
        marriottAnalytics.trackState(
            AnalyticsEvent.State(pageName).apply {
                contextData[Key.MBOX_MESSAGE_CLICK] = Value.VAL_1
                contextData[Key.DYNAMIC_CONTENT] = getCmsDynamicContent(
                    lane = tracking?.lane,
                    type = tracking?.type,
                    msg = tracking?.msg,
                    position = position,
                )
            }
        )
    }

    fun trackCmsMerchandiseImpression(
        tracking: MerchandiseTrackingBlock?,
        pageName: String,
        position: Int = 1,
    ) {
        marriottAnalytics.trackState(
            AnalyticsEvent.State(pageName).apply {
                contextData[Key.MBOX_MESSAGE_LOAD] = Value.VAL_1
                contextData[Key.DYNAMIC_CONTENT] = getCmsDynamicContent(
                    lane = tracking?.lane,
                    type = tracking?.type,
                    msg = tracking?.msg,
                    position = position,
                )
            }
        )
    }

    /**
     * Requirements: Even if tracking is null, still need to track impression and click events.
     * And when `lane` is null or empty, set `DYNAMIC_CONTENT` as `null`.
     */
    private fun getCmsDynamicContent(lane: String?, type: String?, msg: String?, position: Int): String =
        if (lane.isNullOrEmpty()) {
            "null"
        } else {
            "$lane,type=${type.orEmpty()},msg=${msg.orEmpty()},pn=$position"
        }

    /**
     * Tracking for handling web page requests
     */
    fun trackForWebTracking(type: String, actionName: String?, pageName: String, params: Map<String, String>?) {
        if (type == "action" && actionName.isNullOrEmpty().not()) {
            marriottAnalytics.trackAction(
                actionEvent = AnalyticsEvent.Action(
                    pageName = pageName,
                    action = actionName,
                ).apply {
                    params?.entries?.forEach {
                        contextData[it.key] = it.value
                    }
                }
            )
        } else if (type == "state") {
            marriottAnalytics.trackState(
                stateEvent = AnalyticsEvent.State(pageName).apply {
                    params?.entries?.forEach {
                        contextData[it.key] = it.value
                    }
                }
            )
        }
    }
}
