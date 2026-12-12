package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.MHR_MOBILE_KEY_USER_TYPE
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.PRIMARY_GUEST
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import javax.inject.Inject

/**
 * Analytics for the ShareYourKey page.
 */
class ShareYourKeyAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Mobile Key|Shared Keys|Share Your Key"

    fun trackInvitationButtonClicked(smkInviteId: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_NAME).apply {
                    contextData[MarriottAnalyticsConstants.MHR + "sharedmobilekey.invitesent"] = VAL_1
                    contextData[MarriottAnalyticsConstants.MHR + "sharedmobilekey.inviteID"] = smkInviteId
                    uri("Body", "Create Invite")
                    contextData[MHR_MOBILE_KEY_USER_TYPE] = PRIMARY_GUEST
                }
        )
        logBranchEvent(BRANCH_STANDARD_EVENT.SHARE)
    }

    companion object {
        private const val ACTION_NAME = "SMK Interaction"
    }

}
