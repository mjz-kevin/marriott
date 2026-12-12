package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class RequestToCancelAndDeleteViewState(
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null,

        )
