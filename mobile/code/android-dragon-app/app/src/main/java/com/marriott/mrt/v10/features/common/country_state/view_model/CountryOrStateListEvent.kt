package com.marriott.mrt.v10.features.common.country_state.view_model

sealed class CountryOrStateListEvent {
    data object CancelEvent : CountryOrStateListEvent()
    data class CountryOrStateSelectEvent(
            val countryOrStateCode: String,
            val countryOrStateName: String,
            val regionCode: String
    ) : CountryOrStateListEvent()

    data class StateSelectEvent(val stateCode: String, val stateName: String) :
        CountryOrStateListEvent()
}
