package com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

class AccountHubSupportTileItem(
        val tileType: AccountHubSupportTileItemTypes,
        @StringRes val tileText: Int,
        val bodyPhoneNumber: String = "",
        @DrawableRes val endIcon: Int = R.drawable.ic_arrow_right_10
)

enum class AccountHubSupportTileItemTypes {
    VISIT_HELP_CENTER,
    FEEDBACK,
    TITANIUM_SUPPORT
}
