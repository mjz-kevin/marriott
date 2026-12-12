package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.MHR_MOBILE_KEY_USER_TYPE
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.SHARED_KEY_GUEST
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class SharedMobileKeyAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    companion object {
        private const val SMK_TOKEN = "sharedmobilekey.inviteID"
        private const val SMK_INTERACTION_ACTION_NAME = "SMK Interaction"
    }

    override fun pageName() = "Mobile Key|Shared Keys|"

    /**
     * Tracks event when recipient accepts a shared key invite.
     *
     * @param sharedKeyToken the shared key token.
     */
    fun trackSharedKeyAccepted(sharedKeyToken: String?) {
        val pageName = "${pageName()}Recipient Accepted"
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName,
                        action = SMK_INTERACTION_ACTION_NAME
                ).apply {
                    // user type is shared key guest since this action is only from recipient flow
                    contextData[MHR_MOBILE_KEY_USER_TYPE] = SHARED_KEY_GUEST
                    contextData["mhr.sharedmobilekey.recipientaccepted"] = "1"
                    contextData["$MHR$SMK_TOKEN"] = sharedKeyToken.orEmpty()
                    uri(loc = "Body", linkDescription = "Recipient Accepted")
                }
        )
    }

    /**
     * Tracks page view for recipient shared key inline message.
     *
     * @param sharedKeyToken the shared key token.
     * @param roomNumber the room number.
     * @param propertyCode the property code.
     */
    fun trackSharedKeyInlineMessage(
            sharedKeyToken: String,
            roomNumber: String,
            propertyCode: String,
    ) {
        val pageName = "${pageName()}Recipient Key Waiting"
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName).apply {
                    // user type is shared key guest since this action is only from recipient flow
                    contextData[MHR_MOBILE_KEY_USER_TYPE] = SHARED_KEY_GUEST
                    contextData["${MHR}sharedmobilekey.inviteID"] = sharedKeyToken
                    contextData["${MHR}roomNumber"] = roomNumber
                    products(propertyCode)
                }
        )
    }
}
