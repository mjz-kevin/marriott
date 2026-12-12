package com.marriott.mrt.v10.features.common.mfa.view_model

import androidx.annotation.StringRes

/**
 * This class provides events for clicks present in MFAFragment
 *
 * The events are used in MFAViewModel
 */
sealed class MFAEvents {
    data object NavigateToAppAfterSignIn : MFAEvents()
    data object ADAVerifyCodeFocus : MFAEvents()
    data object ADAInvalidCodeFocus : MFAEvents()
    data object NavigateToNotificationModalFragment : MFAEvents()
    data object NavigateToMarketingConsentFragment : MFAEvents()
    data object DisplaySkipConfirmationDialog : MFAEvents()

    data class DisplayOTPOptionsErrorMessage(val errorMessage: String) : MFAEvents()
    data class NavigateToWebView(val url: String) : MFAEvents()
    data class OpenNativePhoneDialer(val phoneNumber: String) : MFAEvents()
    data class NavigateVisitHelpCenterEvent(val url: String) : MFAEvents()
    data class NavigateBackEvent(
            val displayMessage: String? = null
    ) : MFAEvents()

    data class ShowMessageDialog(
            @StringRes val title: Int,
            @StringRes val body: Int,
            @StringRes val button: Int
    ) : MFAEvents()

    data class NavigateToUpdatePhoneNumberFragment(
            val isMFAEnabled: Boolean,
            val shouldUpdateAuthPref: Boolean
    ) : MFAEvents()
}
