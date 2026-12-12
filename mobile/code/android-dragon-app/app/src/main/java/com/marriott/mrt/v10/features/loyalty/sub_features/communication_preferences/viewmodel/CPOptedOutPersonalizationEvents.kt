package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

sealed class CPOptedOutPersonalizationEvents {
    data object DismissDialog : CPOptedOutPersonalizationEvents()
    data class DisplayErrorEvent(val errorMessage: String) : CPOptedOutPersonalizationEvents()
}
