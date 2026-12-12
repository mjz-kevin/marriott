package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

import androidx.annotation.StringRes

data class RateVerificationState(
    @param:StringRes val title: Int? = null,
    @param:StringRes val message: Int? = null,
    @param:StringRes val subText: Int? = null,
    val showGoToVerifyButton: Boolean = false,
    val isButtonLoading: Boolean = false,
)
