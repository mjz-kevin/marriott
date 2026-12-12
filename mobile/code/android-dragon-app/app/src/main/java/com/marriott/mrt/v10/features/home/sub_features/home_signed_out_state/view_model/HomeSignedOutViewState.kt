package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model

import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel

data class HomeSignedOutViewState(
    val isMaximumSpecialRatesSelected: Boolean = false,
    val isSearchHubCollapsed: Boolean = true,
    val searchModel: SearchModel = SearchModel(),
    val heroDEMItem: DEMContent? = null,
) {
    fun copyFrom(
        searchModel: SearchModel,
        maxSelectableRates: Int
    ) = copy(
        isMaximumSpecialRatesSelected = searchModel.areMaxRateCodesSelected(maxSelectableRates),
        searchModel = searchModel
    )
}