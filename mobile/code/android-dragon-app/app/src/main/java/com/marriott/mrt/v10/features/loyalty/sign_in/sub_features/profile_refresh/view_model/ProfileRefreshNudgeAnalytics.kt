package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICKS
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.URI
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_MODAL
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.uri
import javax.inject.Inject

class ProfileRefreshNudgeAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Yearly Profile Checkup Nudge Screen"

    companion object {
        private const val ACTION_CLOSE_BUTTON = "Close Button"
        private const val ACTION_PREFIX = "Personal Info Modals"
        private const val ACTION_CONFIRMATION_BUTTON = "Confirmation Button"
        private const val ACTION_ADD_MY_PHONE_NUMBER_BUTTON = "Add My Phone Number Button"
        private const val ACTION_EDIT_INFORMATION_BUTTON = "Edit Information Button"
        private const val ACTION_VERIFY_PHONE_NUMBER_BUTTON = "Verify Phone Number Button"
        private const val LINK_DESCRIPTION_CONFIRMATION_BUTTON = "Confirmation CTA"
        private const val LINK_DESCRIPTION_ADD_PHONE_BUTTON = "Add My Phone Number CTA"
        private const val LINK_DESCRIPTION_EDIT_BUTTON = "Edit Information CTA"
        private const val LINK_DESCRIPTION_VERIFY_BUTTON = "Verify Phone Number CTA"
        private const val LINK_DESCRIPTION_CLOSE_BUTTON = "Close CTA"
    }

    /**
     * To track analytics for skip when user click on "X"
     */
    fun trackProfileRefreshCloseClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_CLOSE_BUTTON).apply {
                    contextData[URI] = uri(pageName() + "| $ACTION_PREFIX" + "｜$ACTION_CLOSE_BUTTON", LOC_MODAL, LINK_DESCRIPTION_CLOSE_BUTTON)
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * To track on "confirm" button in the nudge
     */
    fun trackProfileRefreshConfirmationButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_CONFIRMATION_BUTTON).apply {
                    contextData[URI] =
                            uri(pageName() + "| $ACTION_PREFIX" + "｜$ACTION_CONFIRMATION_BUTTON", LOC_MODAL, LINK_DESCRIPTION_CONFIRMATION_BUTTON)
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * To track on "Add My Phone Number" button in the nudge
     */
    fun trackAddMyPhoneNumberButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_ADD_MY_PHONE_NUMBER_BUTTON).apply {
                    contextData[URI] =
                            uri(pageName() + "| $ACTION_PREFIX" + "｜$ACTION_ADD_MY_PHONE_NUMBER_BUTTON", LOC_MODAL, LINK_DESCRIPTION_ADD_PHONE_BUTTON)
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * To track on "edit personal information" button in the nudge
     */
    fun trackProfileRefreshEditButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_EDIT_INFORMATION_BUTTON).apply {
                    contextData[URI] =
                            uri(pageName() + "| $ACTION_PREFIX" + "｜$ACTION_EDIT_INFORMATION_BUTTON", LOC_MODAL, LINK_DESCRIPTION_EDIT_BUTTON)
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * To track on "Verify" button in the nudge
     */
    fun trackProfileRefreshVerifyPhoneButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACTION_VERIFY_PHONE_NUMBER_BUTTON).apply {
                    contextData[URI] =
                            uri(pageName() + "| $ACTION_PREFIX" + "｜$ACTION_VERIFY_PHONE_NUMBER_BUTTON", LOC_MODAL, LINK_DESCRIPTION_VERIFY_BUTTON)
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

}
