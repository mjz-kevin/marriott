package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class GPCPreferencesState(
        val list: List<GPCPreferencesItem> = listOf(),
        val title: String,
        val subTitle: Int
)

data class GPCPreferencesItem(
        @StringRes val labelResId: Int,
        @DrawableRes val imageId: Int? = null,
        val bodyText: String? = null
)