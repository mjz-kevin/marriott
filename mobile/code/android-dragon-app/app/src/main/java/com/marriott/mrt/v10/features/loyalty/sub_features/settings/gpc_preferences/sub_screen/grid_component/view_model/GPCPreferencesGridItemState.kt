package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R

data class GPCPreferencesGridItemState(
        @StringRes val titleResId: Int = R.string.text_empty_string,
        @StringRes val subTitleResId: Int? = null,
        val isGPC8FeatureEnabled: Boolean = false,
        val list: List<GPCPreferencesGridTileItem> = emptyList(),
        val isSaveButtonLoading: Boolean = false
)

data class GPCPreferencesGridTileItem(
        val labelTile: String,
        val isOptIn: Boolean = false,
        val code: String? = null,
)