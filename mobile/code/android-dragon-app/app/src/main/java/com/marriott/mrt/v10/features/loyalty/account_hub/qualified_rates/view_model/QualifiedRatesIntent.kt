package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model

sealed class QualifiedRatesIntent {
    data object NavigateBack : QualifiedRatesIntent()
    data class NavigateToWeb(val configKey: String) : QualifiedRatesIntent()
}
