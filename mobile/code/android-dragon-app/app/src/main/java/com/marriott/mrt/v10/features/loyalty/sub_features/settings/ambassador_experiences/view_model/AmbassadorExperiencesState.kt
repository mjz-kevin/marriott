package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridTileItem


data class AmbassadorExperiencesState(
        val isLoading: Boolean = false,
        val categoryList: List<AmbassadorExperiencesCategory> = emptyList(),
        val showExitConfirmationDialog: Boolean = false
)

data class AmbassadorExperiencesCategory(
        @StringRes val titleResourceId: Int,
        val preferencesList: List<GPCPreferencesGridTileItem>?
)
