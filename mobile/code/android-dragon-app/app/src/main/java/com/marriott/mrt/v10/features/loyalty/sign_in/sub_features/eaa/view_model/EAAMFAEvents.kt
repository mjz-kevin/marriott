package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model

import androidx.annotation.StringRes

sealed class EAAMFAEvents {
    data object NavigateToApp : EAAMFAEvents()
    data object ADAVerifyCodeFocus : EAAMFAEvents()
    data object ADAInvalidCodeFocus : EAAMFAEvents()
    data class NavigateBackEvent(
            val isFirstSignIn: Boolean,
            val displayMessage: String? = null
    ) : EAAMFAEvents()

    data class DisplayOTPOptionsErrorMessage(val errorMessage: String) : EAAMFAEvents()
    data class NavigateToTermsAndConditions(val url: String) : EAAMFAEvents()
    data class OpenNativePhoneDialer(val phoneNumber: String) : EAAMFAEvents()
    data class NavigateVisitHelpCenterEvent(val url: String) : EAAMFAEvents()
    data class ShowMessageDialog(
            @StringRes val title: Int,
            @StringRes val body: Int,
            @StringRes val button: Int
    ) : EAAMFAEvents()

    data class NavigateToWebView(val url: String) : EAAMFAEvents()

}
