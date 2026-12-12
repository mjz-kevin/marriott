package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel

import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenu

sealed class ProfileHubEvent {
    data object EnterAnimationCompleted : ProfileHubEvent()
    data class ProfileMenuNavigation(val profileHubMenu: ProfileHubMenu) : ProfileHubEvent()
    data class NavigateToMemberSupport(val memberSupportUrl: String) : ProfileHubEvent()
    data object NavigateToWalletScreen : ProfileHubEvent()
    data object NavigateToLifetimeStatusScreen : ProfileHubEvent()
    data object NavigateToAddPaymentCardScreen : ProfileHubEvent()
    data object NavigateToPersonalInformation : ProfileHubEvent()
    data object NavigateToDebugMenu : ProfileHubEvent()
    data object NavigateBack : ProfileHubEvent()
    data class ShowSuccessEvent(val successMessage: String?) : ProfileHubEvent()
    data class NavigateToVerifyPhonePage(val phone: String, val message: String) : ProfileHubEvent()
    data class NavigateToWebPage(val url: String) : ProfileHubEvent()
    data class CopyMemberNumberToClipboard(val text: String) : ProfileHubEvent()
    data class NavigateToMessageDialogFragment(
            val titleRes: Int,
            val bodyRes: Int,
            val buttonRes: Int,
            val button2Res: Int,
            val isTitleCenterAligned: Boolean
    ) : ProfileHubEvent()
}
