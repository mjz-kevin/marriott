package com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel

sealed class SecurityHubEvent {
    data class NavigateToProtectYourAccount(val isChecked: Boolean) : SecurityHubEvent()
    data class DisplayOtpOptionsErrorMessage(val errorMessage: String) : SecurityHubEvent()
    data class OnMFAToggleSuccess(val isMFAEnabled: Boolean) : SecurityHubEvent()
    data object NavigateBack : SecurityHubEvent()
    data object NavigateToPersonalInformation : SecurityHubEvent()
    data object NavigateToMFAToChangePassword : SecurityHubEvent()
    data object NavigateToChangePassword : SecurityHubEvent()
}
