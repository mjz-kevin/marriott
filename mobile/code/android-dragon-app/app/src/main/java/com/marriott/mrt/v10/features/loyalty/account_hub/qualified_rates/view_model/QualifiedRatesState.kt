package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model

data class QualifiedRatesState(
    val qualifiedRates: List<QualifiedRateData> = emptyList()
)

data class QualifiedRateData(
    val rateName: String,
    val manageRateConfigKey: String?
)
