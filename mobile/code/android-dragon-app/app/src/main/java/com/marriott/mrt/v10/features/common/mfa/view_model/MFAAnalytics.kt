package com.marriott.mrt.v10.features.common.mfa.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class MFAAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val BaseName = "Account Profile|Display Consumer Profile|"
        const val PAGE_OTP_OPTIONS = BaseName + "OTP Options"
        const val PAGE_OTP_SUBMIT = BaseName + "OTP Submit"
        private const val LOGIN_TYPE_USERNAME_PASSWORD = "Username or Password"
        private const val LOGIN_TYPE_FINGERPRINT = "Biometrics"
        private const val ACTION_USER_TAPS_LOGIN_BUTTON = "User taps Login Button"
        private const val ACTION_FINGERPRINT_LOGIN = "Login Initiated by Biometric"
        private const val USER_KEY = "user."
        private const val SIGN_MFA = "Sign In"
    }

    override fun pageName(): String? = null

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackState(pageName: String) {
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName))
    }

    fun trackSuccessLogin(hasUserTapped: Boolean) {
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
                AnalyticsEvent.Action(SIGN_MFA, action).apply {
                    contextData[USER_KEY + "loginSuccess"] = Value.VAL_1
                    contextData[MHR + "logins"] = Value.VAL_1
                    contextData[MHR + "loginType"] = loginType
                    contextData[USER_KEY + "loginAPIResponse"] = "LOGIN_SUC_200_MFA"
                }
        )
    }

    fun trackFailureLogin(loginResponseCode: String, hasUserTapped: Boolean) {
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
                AnalyticsEvent.Action(SIGN_MFA, action)
                        .apply {
                            contextData[USER_KEY + "loginFailed"] = Value.VAL_1
                            contextData[MHR + "loginType"] = loginType
                            contextData[USER_KEY + "loginAPIResponse"] = loginResponseCode
                        }
        )
    }
}
