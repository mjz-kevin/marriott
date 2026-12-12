package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R

data class GPCPreferencesRadioItemState(
        @StringRes val titleResId: Int = R.string.text_empty_string,
        @StringRes val subTitleResId: Int? = null,
        val list: List<GPCPreferencesRadioItem> = emptyList(),
        val isSaveButtonLoading: Boolean = false
)

data class GPCPreferencesRadioItem(
        val labelTile: String,
        val buttonSelected: Boolean = false
)