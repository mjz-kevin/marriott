package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.adapter_model

/**
 * [AmbassadorElitePetsItem] data class for to build the
 * AmbassadorELitePetsFragment List Ambassador Elite Preferences Object
 *
 */
data class AmbassadorElitePetsItem(
        val petNameHint: String,
        val petTypeHint: String,
        var petName: String,
        val petTypes: List<String>?,
        val petOptions: List<String>?,
        var petTypeListSelection: Int = 0,
        var petTravelsWithYouListSelection: Int = 0,
        var isLoading: Boolean = false,
        val errorMessage: Int? = null,
)
