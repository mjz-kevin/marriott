package com.marriott.mrt.v10.features.common.launch_ads.view_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject

class LaunchScreenAdsAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "LaunchAds"

    companion object {
        private const val ACTION_SKIP = "Skip CTA"
    }

    /**
     *Call to track impressions for launch ads.
     * This is called when each time launch ads are displayed
     */
    fun trackAnalyticsState(
            baseAdobeTargetKey: String,
            category: String,
            analyticsName: String,
            metaTags: String,
            itemIndex: Int,
    ) {
        val dynamicContent = Value.mboxDynamicContent(
                lane = baseAdobeTargetKey.getOrDefault(),
                category = category.getOrDefault(),
                analyticsName = analyticsName.getOrDefault(),
                metaTags = metaTags.getOrDefault(),
                position = itemIndex.getOrDefault(1).toString()
        )
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    contextData[Key.MBOX_MESSAGE_LOAD] = Value.VAL_1
                    contextData[Key.DYNAMIC_CONTENT] = dynamicContent
                }
        )
    }

    /**
     * Call to track a click event for a launch ads
     */
    fun trackLaunchAdsCTAClick(
            baseAdobeTargetKey: String,
            category: String,
            analyticsName: String,
            metaTags: String,
            itemIndex: Int,
    ) {
        trackDEMTileClick(
                Value.mboxDynamicContent(
                        lane = baseAdobeTargetKey.getOrDefault(),
                        category = category.getOrDefault(),
                        analyticsName = analyticsName.getOrDefault(),
                        metaTags = metaTags.getOrDefault(),
                        position = itemIndex.getOrDefault(1).toString()
                )
        )
    }

    /**
     * Call to track a click event for skipping
     */
    fun trackLaunchAdsSkipClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_SKIP).apply {
                    uri(Value.LOC_BODY, ACTION_SKIP)
                }
        )
    }
}
