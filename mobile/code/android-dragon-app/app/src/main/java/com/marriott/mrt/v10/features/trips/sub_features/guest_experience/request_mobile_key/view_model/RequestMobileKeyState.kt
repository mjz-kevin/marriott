package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model

import androidx.annotation.StringRes

data class RequestMobileKeyState(
        @StringRes val message: Int? = null,
        @StringRes val messageTwo: Int? = null,
        val termsAccepted: Boolean = false
)