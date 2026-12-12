package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class ActionableShareAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val EXTRA_LOCATION = "extra_location"
        const val EXTRA_MARSHA_CODE = "extra_marsha_code"
    }

    //Setting null here since we need different page name
    override fun pageName(): String? = null

    fun trackActionShareOption(pageName: String, location: String, description: String, shareOption: String, marsha: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "SharedAction").apply {
                    val linkDescription: String = if (description.isNotEmpty()) "Share|$description|$shareOption" else "Share|$shareOption"
                    uri(loc = location, linkDescription = linkDescription)
                    if (marsha.isNotEmpty()) {
                        contextData[MarriottAnalyticsConstants.MHR + "product"] = ";$marsha"
                    }
                }
        )
    }

    /**
     * fun that tracks the action, when share options are shown to user.
     */
    fun trackActionOpenShare(pageName: String, location: String = MarriottAnalyticsConstants.Common.Value.LOC_FOOTER) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "SharedAction").apply {
                    val linkDescription: String = "Share"
                    uri(loc = location, linkDescription = linkDescription)
                }
        )
    }

    /**
     * fun that tracks the action when Popup Menu item clicked
     */
    fun trackActionPopupMenu(
            pageName: String,
            location: String = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
            linkDescription: String
    ) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "").apply {
                    uri(location, linkDescription)
                }
        )
    }

}
