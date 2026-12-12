package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model

/**
 * To handle the events related to between sealed class Fragment and
 * sealed class ViewModel
 */
sealed class ProtectYourAccountDialogEvent {
    object NavigateCloseEvent : ProtectYourAccountDialogEvent()
    object NavigateToNotificationModalFragment : ProtectYourAccountDialogEvent()
    object NavigateToMarketingConsentFragment : ProtectYourAccountDialogEvent()
    data class NavigateToMFAFragment(val navigateTo: String?) : ProtectYourAccountDialogEvent()
}
