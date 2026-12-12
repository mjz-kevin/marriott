package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

sealed class SpecialRatesEvents {
    data object CancelRateOptions : SpecialRatesEvents()
    data object ApplyRateOptions : SpecialRatesEvents()
    data object DisplayRetryErrorMessage : SpecialRatesEvents()
    data class NavigateToSearchLocation(val isMGPLocationSearchRedesignEnabled: Boolean) : SpecialRatesEvents()
    data class DisplayErrorMessage(val errorRes: String, val clearInput: Boolean = false) : SpecialRatesEvents()
    data class RateCodeProcessed(val msg: String? = null) : SpecialRatesEvents()
}
