package com.marriott.mrt.v10.features.loyalty.sub_features.settings.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class SettingAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val AMBASSADOR_ELITE_CLICK_ACTION = "Ambassador Elite Click"
        private const val AMBASSADOR_ELITE_CLICK_CONTEXT = "Ambassador Elite"
    }

    override fun pageName(): String = "Settings"

    fun trackToggleSelections(biometricToggle: Boolean, stayNotifyToggle: Boolean, promoToggle: Boolean, hasPhoneNumber: Boolean) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), pageName()).apply {
                    contextData[MarriottAnalyticsConstants.MHR + "settings.preferences"] = "Biomet:${returnToggleCode(biometricToggle)}|StayNotif:${returnToggleCode(stayNotifyToggle)}|Promo:${returnToggleCode(promoToggle)}|Phone:${returnToggleCode(hasPhoneNumber)}"
                }
        )
    }

    fun trackAmbassadorEliteClick() {
        val action = AnalyticsEvent.Action(pageName(), AMBASSADOR_ELITE_CLICK_ACTION).apply {
            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = AMBASSADOR_ELITE_CLICK_CONTEXT
        }
        action.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, AMBASSADOR_ELITE_CLICK_CONTEXT)
        marriottAnalytics.trackAction(action)
    }

    private fun returnToggleCode(toggleState: Boolean): String {
        return if (toggleState) {
            "Y"
        } else {
            "N"
        }
    }

}
