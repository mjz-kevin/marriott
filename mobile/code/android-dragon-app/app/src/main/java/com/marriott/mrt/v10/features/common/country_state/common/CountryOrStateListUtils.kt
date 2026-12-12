package com.marriott.mrt.v10.features.common.country_state.common

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

object CountryOrStateListUtils {
    const val KEY_COUNTRY_SELECT_RESULT = "CountrySelectResult"
    const val KEY_STATE_SELECT_RESULT = "StateSelectResult"
}

@Parcelize
data class CountryOrStateSelectionData(
        val countryOrStateName: String,
        val countryOrStateCode: String,
        val regionCode: String
) : Parcelable
