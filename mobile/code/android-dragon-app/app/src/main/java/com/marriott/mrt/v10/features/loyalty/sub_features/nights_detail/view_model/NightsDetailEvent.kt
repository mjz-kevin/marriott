package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model

import androidx.annotation.StringRes

/**
 * To handle the events related to between NightsDetailFragment and
 * NightsDetailViewModel
 */
sealed class NightsDetailEvent {

    data object NavigateBack : NightsDetailEvent()
    data object NavigateToLifetimeStatus : NightsDetailEvent()
    data object NavigateToAccountActivity : NightsDetailEvent()
    data class NavigateToBenefits(val benefitLevel: String) : NightsDetailEvent()
    data class OpenNightsDetailTooltip(@StringRes val tooltipHeaderLabelRes: Int) : NightsDetailEvent()
    data class OpenMissingStayTooltip(@StringRes val tooltipHeaderLabelRes: Int) : NightsDetailEvent()
    data class NightsDetailOnFirstFailureEvent(val errorMessage: String?) : NightsDetailEvent()
    data class NightsDetailBearWithUsMessagingLearnMore(val learnMoreUrl: String?) : NightsDetailEvent()
}
