package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model

import com.marriott.mrt.v10.core.persistence.models.ambassador.HotelBrand

data class AmbassadorEliteServicePageState(
        val contactMethodList: List<AmbassadorEliteServiceContactMethodItem> = emptyList(),
        val contactTimeList: List<AmbassadorEliteServiceContactTimeItem> = emptyList(),
        val hotelBrandList: List<HotelBrand> = emptyList(),
        val showContactTimes: Boolean = false,
        val selectedBusinessHotelBrandCodeList: Set<String> = emptySet(),
        val selectedLeisureHotelBrandCodeList: Set<String> = emptySet(),
        val isSaveButtonLoading: Boolean = false,
        val showExitConfirmationDialog: Boolean = false
)

data class AmbassadorEliteServiceContactMethodItem(
        val label: String,
        val code: String,
        val selected: Boolean = false
)

data class AmbassadorEliteServiceContactTimeItem(
        val label: String,
        val code: String,
        val isChecked: Boolean = false,
)