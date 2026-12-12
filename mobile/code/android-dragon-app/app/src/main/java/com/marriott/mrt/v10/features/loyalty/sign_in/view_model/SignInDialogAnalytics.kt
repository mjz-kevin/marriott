package com.marriott.mrt.v10.features.loyalty.sign_in.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import javax.inject.Inject

class SignInDialogAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val LOGIN_TYPE_USERNAME_PASSWORD = "Username or Password"
        private const val LOGIN_TYPE_FINGERPRINT = "Biometrics"
        private const val ACTION_USER_TAPS_LOGIN_BUTTON = "User taps Login Button"
        private const val ACTION_FINGERPRINT_LOGIN = "Login Initiated by Biometric"
        private const val USER_KEY = "user."
    }

    override fun pageName(): String = "Sign In"

    fun trackSignInButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "SignInButtonClick").apply {
                    contextData[MHR + "loginVisits "] = Value.VAL_1
                }
        )
    }

    fun trackActiveYourAccountButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Activate Your Account CTA").apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName|Activate Your Account CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    fun trackSignInSuccess(hasUserTapped: Boolean) {
        logBranchEvent(BRANCH_STANDARD_EVENT.COMPLETE_REGISTRATION)
        trackSuccessLogin(hasUserTapped)
    }

    fun trackAPIError(hasUserTapped: Boolean, loginResponseCode: String) {
        var action = ""
        var loginType = ""

        if (hasUserTapped) {
            action = ACTION_USER_TAPS_LOGIN_BUTTON
            loginType = LOGIN_TYPE_USERNAME_PASSWORD
        } else {
            action = ACTION_FINGERPRINT_LOGIN
            loginType = LOGIN_TYPE_FINGERPRINT
        }
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    contextData[USER_KEY + "loginFailed"] = Value.VAL_1
                    contextData[MHR + "loginType"] = loginType
                    contextData[USER_KEY + "loginAPIResponse"] = loginResponseCode
                }
        )
    }

    /**
     * This method tracks based on error message shown when a user gets the force change password error
     */
    fun trackFCPError() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "FCP Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "Login Page:FCPError:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    /**
     * This method tracks the login based on how user logged In. Either Username and Password or
     * Biometric
     */
    fun trackLogin(hasUserTapped: Boolean) {
        if (hasUserTapped) {
            trackLoginTypeAndAttempt(LOGIN_TYPE_USERNAME_PASSWORD, ACTION_USER_TAPS_LOGIN_BUTTON)
        } else {
            trackLoginTypeAndAttempt(LOGIN_TYPE_FINGERPRINT, ACTION_FINGERPRINT_LOGIN)
        }
    }

    private fun trackLoginTypeAndAttempt(loginType: String, action: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    contextData[MHR + "loginType"] = loginType
                    contextData[MHR + "loginAttempt"] = Value.VAL_1
                }
        )
    }

    private fun trackSuccessLogin(hasUserTapped: Boolean) {
        var action = ""
        var loginType = ""

        if (hasUserTapped) {
            action = ACTION_USER_TAPS_LOGIN_BUTTON
            loginType = LOGIN_TYPE_USERNAME_PASSWORD
        } else {
            action = ACTION_FINGERPRINT_LOGIN
            loginType = LOGIN_TYPE_FINGERPRINT
        }

        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    contextData[USER_KEY + "loginSuccess"] = Value.VAL_1
                    contextData[MHR + "logins"] = Value.VAL_1
                    contextData[MHR + "loginType"] = loginType
                    contextData[USER_KEY + "loginAPIResponse"] = "LOGIN_SUC_200"
                }
        )
    }

}
