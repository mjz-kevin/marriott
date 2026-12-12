package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model.AmbassadorPersonalInfoViewModel.Companion.INITIAL_OCCUPATION_SELECTION_INDEX

/**
 * State class for Ambassador Personal Information Fragment
 * @property occupationList
 */
data class PersonalInformationState(
        val occupationList: List<String> = emptyList(),
        val firstNameErrorMsg: Int? = null,
        val preferredName: String? = null,
        val selectedOccupation: Int? = INITIAL_OCCUPATION_SELECTION_INDEX,
        val partnerNameErrorMsg: Int? = null,
        val partnerName: String? = null,
        val isSaveButtonLoading: Boolean = false,
        val isLoading: Boolean = true, //Default display Skeleton View
        val isPreferredNameInputValid: Boolean = true,
        val additionalInfoChildrenSubText: String? = null,
        val additionalInfoPetsSubText: String? = null
)
