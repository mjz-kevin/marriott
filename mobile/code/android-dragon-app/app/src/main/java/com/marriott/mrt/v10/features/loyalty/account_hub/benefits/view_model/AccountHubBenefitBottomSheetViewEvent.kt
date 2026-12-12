package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

sealed class AccountHubBenefitBottomSheetViewEvent {
    data object DismissBottomSheet : AccountHubBenefitBottomSheetViewEvent()
    data class OnCtaClicked(val ctaLink: String) : AccountHubBenefitBottomSheetViewEvent()
}

sealed class AccountHubBenefitBottomSheetViewIntent {
    data class LoadingIntent(val isLoading: Boolean) : AccountHubBenefitBottomSheetViewIntent()
}
