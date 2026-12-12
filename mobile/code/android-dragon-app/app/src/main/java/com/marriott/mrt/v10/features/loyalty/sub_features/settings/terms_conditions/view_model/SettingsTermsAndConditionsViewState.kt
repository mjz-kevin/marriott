package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view.SettingsTermsAndConditionsBulletItem

data class SettingsTermsAndConditionsViewState(
        val isLoading: Boolean = false,
        val bulletList: List<SettingsTermsAndConditionsBulletItem> = emptyList()
)
