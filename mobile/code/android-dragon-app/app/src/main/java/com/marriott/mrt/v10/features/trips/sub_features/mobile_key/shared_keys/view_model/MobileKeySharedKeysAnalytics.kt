package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.MHR_MOBILE_KEY_USER_TYPE
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.PRIMARY_GUEST
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import javax.inject.Inject

/**
 * Analytics for the MobileKeySharedKeys page.
 */
class MobileKeySharedKeysAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Mobile Key|Shared Keys|Home"

    // overriding to do nothing since we're tracking page view manually on this page
    override fun trackPageView(pageName: String) {}

    fun trackState(marshaCode: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    products(marshaCode)
                }
        )
    }

    fun trackApprovedMessage(smkInviteId: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_NAME).apply {
                    contextData[MarriottAnalyticsConstants.MHR + "sharedmobilekey.primaryguestapproved"] = VAL_1
                    contextData[MarriottAnalyticsConstants.MHR + "sharedmobilekey.inviteID"] = smkInviteId
                    uri(loc = "Body", linkDescription = "Approve Key")
                    contextData[MHR_MOBILE_KEY_USER_TYPE] = PRIMARY_GUEST
                }
        )
    }

    fun trackShareYourKeyButtonClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_NAME).apply {
                    uri(loc = "Body", linkDescription = "Share Your Key")
                    contextData[MHR_MOBILE_KEY_USER_TYPE] = PRIMARY_GUEST
                }
        )
    }

    companion object {
        private const val ACTION_NAME = "SMK Interaction"
    }

}
