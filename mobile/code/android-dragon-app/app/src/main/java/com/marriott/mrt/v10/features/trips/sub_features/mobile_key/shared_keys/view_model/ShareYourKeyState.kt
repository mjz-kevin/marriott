package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.annotation.StringRes

data class ShareYourKeyState(
        val guestName: String? = null,
        @StringRes val errorMessage: Int? = null,
        val inProgress: Boolean = false
)
