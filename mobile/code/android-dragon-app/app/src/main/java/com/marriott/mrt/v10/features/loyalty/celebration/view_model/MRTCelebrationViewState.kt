package com.marriott.mrt.v10.features.loyalty.celebration.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.annotation.StringRes

data class MRTCelebrationViewState(
        val memberName: String = "",
        @DrawableRes val celebrationImage: Int? = null,
        val celebrationTitle: String = "",
        val celebrationDescription: String = "",
        @StringRes val buttonText: Int? = null,
        @RawRes val animationRes: Int? = null
)
