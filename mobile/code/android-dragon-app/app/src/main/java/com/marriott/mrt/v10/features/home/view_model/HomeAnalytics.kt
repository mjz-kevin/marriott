package com.marriott.mrt.v10.features.home.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import javax.inject.Inject

@Deprecated("Use HomeTracker")
class HomeAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val CATEGORY_SEARCH_ANALYTICS_ACTION = "Home Search Category Button"
        private const val GROUP_EVENT_CARD_CLICK_ACTION = "GroupEventCardClick"
        private const val GROUP_EVENT_CARD_LINK_DESCRIPTION = "Group Event Card"
    }

    override fun pageName(): String = "Home"

    override fun allowBatching() = false

    fun trackAJOPageOpen() {
        marriottAnalytics.trackAJOPageView(pageName())
    }

    fun searchHubTracking(action: String, linkDescription: String, modalName: String = "", map: HashMap<String, String> = hashMapOf()) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = action
                ).apply {
                    uri(
                            loc = MarriottAnalyticsConstants.Common.Value.LOC_SEARCH_HUB,
                            linkDescription = linkDescription
                    )
                    if (modalName.isNotEmpty()) {
                        modal(modalName)
                    }
                    map.forEach { key, value ->
                        contextData[key] = value
                    }
                }
        )
    }

    fun enablePointsTracking() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "EnablePointsTapped").apply {
                    toggleType("Book with Points")
                    singleTrackKeyForPage = "${pageName}_EnablePointsTapped"
                }
        )
    }

    /**
     * To track a click event for category search buttons
     */
    fun trackCategorySearchClick(
        buttonCtaText: String,
        analyticsLocation: String,
        parentHeroDEMTileItem: BaseDEMTileItem?
    ) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), CATEGORY_SEARCH_ANALYTICS_ACTION).apply {
                    uri(analyticsLocation, buttonCtaText)
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
        parentHeroDEMTileItem?.trackAnalyticsClick()
    }

    fun trackGroupBookingEventCardClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.ActionCommonClick(
                pageName(),
                MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                GROUP_EVENT_CARD_LINK_DESCRIPTION,
                GROUP_EVENT_CARD_CLICK_ACTION
            )
        )
    }
}
