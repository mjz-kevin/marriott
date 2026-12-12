package com.marriott.mrt.v10.features.loyalty.celebration.adapter_model

import androidx.annotation.DrawableRes

class WelcomeCelebrationEliteLevelItem(
        @DrawableRes val benefitIconResourceId1: Int,
        val benefitText1: String?,
        @DrawableRes val benefitIconResourceId2: Int,
        val benefitText2: String?,
        @DrawableRes val benefitIconResourceId3: Int,
        val benefitText3: String?
): WelcomeCelebrationItem