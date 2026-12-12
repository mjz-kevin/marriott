package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model

sealed class PrivacyAccountMgmtEvents {
    data object NavigateBack : PrivacyAccountMgmtEvents()
    data object NavigateToTermsAndCondition : PrivacyAccountMgmtEvents()
    data object NavigateToCancelOrDeleteAccount : PrivacyAccountMgmtEvents()
    data object NavigateOpenSourceLicenses : PrivacyAccountMgmtEvents()
    data object NavigateToCnPersonalizedRecommendation : PrivacyAccountMgmtEvents()
    data class NavigateToDataPrivacyCenter(val url: String) : PrivacyAccountMgmtEvents()
    data class NavigateToCnPrivacySummary(val url: String) : PrivacyAccountMgmtEvents()
    data class NavigateToCaliforniaStatement(val url: String) : PrivacyAccountMgmtEvents()
    data class NavigateToYourPrivacyRights(val url: String) : PrivacyAccountMgmtEvents()
}
