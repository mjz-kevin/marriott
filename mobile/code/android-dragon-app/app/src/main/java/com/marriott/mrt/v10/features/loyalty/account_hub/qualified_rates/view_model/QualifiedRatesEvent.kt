package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model

sealed class QualifiedRatesEvent {
    data object NavigateBack : QualifiedRatesEvent()
    data class NavigateToWeb(val url: String) : QualifiedRatesEvent()
}
