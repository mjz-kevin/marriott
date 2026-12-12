package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model

import com.marriott.mrt.v10.features.home.view_model.HomeUISection

data class HomeSignedOutUIState(
    val isFirstSignIn: Boolean = false,
    val sections: Map<Int, HomeUISection> = emptyMap(),
    val loading: Boolean = true
)
