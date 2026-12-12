package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class NeedHelpDialogState(
        val phoneNumber: String = "",
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null,
        @StringRes val resetPasswordHintText: Int? = null
)
