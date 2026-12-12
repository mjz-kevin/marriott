package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.adapter_model.AmbassadorElitePetsItem

data class AmbassadorElitePetsState(
        val petTypeList: List<String> = emptyList(),
        val petTravelWithYouList: List<String> = emptyList(),
        val isLoading: Boolean = true, //Default display Skeleton View
        val areAllInputsValid: Boolean = true,
        val pets: List<AmbassadorElitePetsItem> = emptyList()
)
