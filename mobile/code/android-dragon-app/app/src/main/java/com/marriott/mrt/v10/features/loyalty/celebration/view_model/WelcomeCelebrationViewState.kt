package com.marriott.mrt.v10.features.loyalty.celebration.view_model

import androidx.annotation.RawRes
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationItem


data class WelcomeCelebrationViewState(
        val buttonText: String? = null,
        val celebrationList: List<WelcomeCelebrationItem> = listOf(),
        @RawRes val animationRes: Int? = null
)
