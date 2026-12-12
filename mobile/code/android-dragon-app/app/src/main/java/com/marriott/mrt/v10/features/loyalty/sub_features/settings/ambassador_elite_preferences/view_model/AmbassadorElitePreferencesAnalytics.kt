package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * This class track states and actions for Ambassador Elite Preferences under Settings screen.
 */
class AmbassadorElitePreferencesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val PERSONAL_INFO_CLICK_ACTION = "Personal Info Click"
        private const val PERSONAL_INFO_CLICK_CONTEXT = "Personal Info"
        private const val AMBASSADOR_SERVICES_CLICK_ACTION = "Ambassador Services Click"
        private const val AMBASSADOR_SERVICES_CLICK_CONTEXT = "Ambassador Services"
        private const val EXPERIENCES_CLICK_ACTION = "Experiences Click"
        private const val EXPERIENCES_CLICK_CONTEXT = "Experiences"
    }

    override fun pageName(): String = "Settings|Ambassador Elite Preferences"

    fun trackPersonalInfoClick() {
        val action = AnalyticsEvent.Action(pageName(), PERSONAL_INFO_CLICK_ACTION).apply {
            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = PERSONAL_INFO_CLICK_CONTEXT
        }
        action.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, PERSONAL_INFO_CLICK_CONTEXT)
        marriottAnalytics.trackAction(action)
    }

    fun trackAmbassadorServicesClick() {
        val action = AnalyticsEvent.Action(pageName(), AMBASSADOR_SERVICES_CLICK_ACTION).apply {
            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = AMBASSADOR_SERVICES_CLICK_CONTEXT
        }
        action.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, AMBASSADOR_SERVICES_CLICK_CONTEXT)
        marriottAnalytics.trackAction(action)
    }

    fun trackExperiencesClick() {
        val action = AnalyticsEvent.Action(pageName(), EXPERIENCES_CLICK_ACTION).apply {
            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = EXPERIENCES_CLICK_CONTEXT
        }
        action.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, EXPERIENCES_CLICK_CONTEXT)
        marriottAnalytics.trackAction(action)
    }
}
