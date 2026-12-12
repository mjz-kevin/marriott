package com.marriott.mrt.v10.features.common.country_state.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.common.country_state.adapter.CountryOrStateListItem

data class CountryListState(
        @StringRes val titleId: Int,
        val countryNameFilterResult: List<CountryOrStateListItem> = emptyList(),
)
