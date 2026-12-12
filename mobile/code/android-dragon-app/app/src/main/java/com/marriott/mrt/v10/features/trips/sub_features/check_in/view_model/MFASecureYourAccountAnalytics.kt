package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class MFASecureYourAccountAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val MFA_SECURE_YOUR_ACCOUNT_PAGE_NAME = "Active Stay|Checkin|MFA|Secure Your Account Modal"
        const val MFA_SECURE_YOUR_ACCOUNT_DECLINE_MODAL_PAGE_NAME = "Active Stay|Checkin|MFA Declined Modal"
        const val MFA_ACTIVE_STAY_ON = "Active Stay MFA Turned On"
        const val MFA_ACTIVE_STAY_DECLINED = "Active Stay MFA Declined"
        const val MODAL = "Modal"
        const val ENABLE_MFA_NUDGE = "enableMFANudge"
    }

    override fun pageName(): String = MFA_SECURE_YOUR_ACCOUNT_PAGE_NAME

    fun trackMFASecureYourAccountModalPageLoad() {
        marriottAnalytics.trackState(AnalyticsEvent.State(MFA_SECURE_YOUR_ACCOUNT_PAGE_NAME))
    }

    fun trackMFASecureYourAccountActivated() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(MFA_SECURE_YOUR_ACCOUNT_PAGE_NAME, MFA_ACTIVE_STAY_ON).apply {
                    uri(loc = MarriottAnalyticsConstants.Common.Value.LOC_BODY, linkDescription = ENABLE_MFA_NUDGE)
                }
        )
    }

    fun trackMFA2StepAuthDeclineModalPageLoad() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(
                        MFA_SECURE_YOUR_ACCOUNT_DECLINE_MODAL_PAGE_NAME
                )
        )
    }

    fun trackMFA2StepAuthDeclineSelected() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(MFA_SECURE_YOUR_ACCOUNT_DECLINE_MODAL_PAGE_NAME, MFA_ACTIVE_STAY_DECLINED).apply {
                    uri(loc = MODAL, linkDescription = MFA_ACTIVE_STAY_DECLINED)
                }
        )
    }
}
