package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * This class track states and actions for Ambassador Elite Children info.
 */
class AmbassadorEliteChildrenAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val SAVE_CLICK_ACTION = "Save Click"
        private const val SAVE_CLICK_CONTEXT = "Save"
    }

    override fun pageName(): String = "Settings|Ambassador|Personal - Children"

    fun trackSaveButtonClick() {
        val action = AnalyticsEvent.Action(pageName(), SAVE_CLICK_ACTION).apply {
            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = SAVE_CLICK_CONTEXT
        }
        action.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, SAVE_CLICK_CONTEXT)
        marriottAnalytics.trackAction(action)
    }
}
