package com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject

class OneClickJoinAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path｜Reservation confirmation｜Create Account Modal"

    companion object {
        private const val ACTION_CREATE_ACCOUNT_BUTTON = "Create Account Button"
        private const val ACTION_SIGN_IN_LINK = "Sign In Link"
        private const val ACTION_CLOSE_MODAL_BUTTON = "Close Modal Button"
        private const val ACTION_EDIT_PERSONAL_INFORMATION = "Edit Personal Information"
        private const val ACTION_COMMUNICATION_CONSENT = "Communication Consent"
        private const val ACTION_COMMUNICATION_CONSENT_TAPPED = "CommunicationConsentTapped"
    }

    /**
     * Track on join click in One Click Join dialog
     */
    fun trackJoinClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_CREATE_ACCOUNT_BUTTON).apply {
                    contextData[Key.URI] = pageName() + "｜$ACTION_CREATE_ACCOUNT_BUTTON"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    /**
     * Track on Sign In click in One Click Join dialog
     */
    fun trackSignInClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_SIGN_IN_LINK).apply {
                    contextData[Key.URI] = pageName() + "｜$ACTION_SIGN_IN_LINK"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    /**
     * Track on edit personal info click in One Click Join dialog
     */
    fun trackCommonConsentToggleTapped() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_COMMUNICATION_CONSENT_TAPPED).apply {
                    toggleType(ACTION_COMMUNICATION_CONSENT)
                }
        )
    }

    /**
     * Track on edit personal info click in One Click Join dialog
     */
    fun trackEditPersonalInfoClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_EDIT_PERSONAL_INFORMATION).apply {
                    contextData[Key.URI] = pageName() + "｜$ACTION_EDIT_PERSONAL_INFORMATION"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    /**
     * Track on Cancel click in One Click Join dialog
     */
    fun trackCancelClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_CLOSE_MODAL_BUTTON).apply {
                    contextData[Key.URI] = pageName() + "｜$ACTION_CLOSE_MODAL_BUTTON"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }
}
