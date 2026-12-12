package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.annotation.StringRes

sealed class SharedMobileKeysMenuEvents {
    data class NavigateBack(@StringRes val selectedTitleRes: Int) : SharedMobileKeysMenuEvents()
}
