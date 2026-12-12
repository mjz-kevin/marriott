package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import javax.inject.Inject

class HomeSignedOutAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val CATEGORY_SEARCH_ANALYTICS_ACTION = "Signed Out Search Category Button"
    }

    override fun pageName(): String = "Home|Signed Out"

    fun trackHomeSignedOutStateJoinClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Join Marriott Bonvoy")
                }
        )
    }

    fun trackHomeSignedOutStateSignInClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "SignInClick").apply {
                uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Sign In")
            }
        )
    }

    fun trackAJOPageOpen() {
        marriottAnalytics.trackAJOPageView(pageName())
    }

    // same as HomeAnalytics , can move to a common method later
    fun searchHubTracking(
            action: String,
            linkDescription: String,
            modalName: String = "",
            map: HashMap<String, String> = hashMapOf()
    ) {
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

    // same as HomeAnalytics , can move to a common method later
    fun enablePointsTracking() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "EnablePointsTapped").apply {
                    toggleType("Book with Points")
                    singleTrackKeyForPage = "${pageName}_EnablePointsTapped"
                }
        )
    }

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
}
