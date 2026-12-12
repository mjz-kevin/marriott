package com.marriott.mrt.v10.features.common.main

sealed class MainEvents {
    data object NavigateToLaunchScreenAdsActivity : MainEvents()
    data object StartLogoReveal : MainEvents()
    data object NavigateToOnboardingPhaseOneFragment : MainEvents()
    data object NavigateToEnableNotificationFragment : MainEvents()
    data object NavigateToEnableNotificationNudgeFragment : MainEvents()
    data object NavigateToEnhancedSecurityFragment : MainEvents()
    data object NavigateToPersonalInformationFragment : MainEvents()
    data object NavigateToEnhancedSecurityNudgeFragment : MainEvents()
    data object NavigateToMarketingConsentFragment : MainEvents()
    data class NavigateToMRTCelebrationFragment(
            val celebrationType: Enum<MainViewModel.CelebrationTypes>
    ) : MainEvents()
    data class NavigateToWelcomeCelebrationFragment(
        val celebrationType: MainViewModel.CelebrationTypes
    ) : MainEvents()
    data object NavigateToOnboardingPhaseOneWelcomeScreenFragment : MainEvents()
    data object NavigateToFeatureHighlightsFragment : MainEvents()
    data object NavigateToAnnualEliteProgramFragment : MainEvents()
    data class NavigateToSharedMobileKeyInvitationFragment(val sharedKeyToken: String) : MainEvents()
    data class NavigateToGuestExperienceFragment(
        val confirmationNumber: String,
        val navActionId: String,
        val surveyId: String? = null
    ) : MainEvents()
    data class NavigateToCheckIn(
            val confirmationNumber: String,
            val isRedesignEnabled: Boolean,
    ) : MainEvents()
    data class NavigateToCoBrandWebFragment(
            val webUrl: String
    ) : MainEvents()
    data class NavigateToProfileRefreshNudgeFragment(
            val isPhoneNumberAuthEnabled: Boolean = true
    ) : MainEvents()
}
