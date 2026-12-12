package com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class MyAccountAmbassadorSupportHubItem(
        @StringRes val titleResourceId: Int,
        val emailOrNumber: String? = null,
        @DrawableRes val endIcon: Int,
        val tollFreeMsg: String? = null
)
