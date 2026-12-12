package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.permissions

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

sealed class MobileKeyPermissionsEvent {

    data object NavigateToSecuritySettings : MobileKeyPermissionsEvent()

    data object RequestMobileKeyPermissions : MobileKeyPermissionsEvent()

    data class PermissionError(
            @StringRes val title: Int,
            @StringRes val message: Int,
            @StringRes val positiveText: Int
    ) : MobileKeyPermissionsEvent()

    data class ShowActionDialog(
            @DrawableRes val icon: Int,
            @StringRes val title: Int,
            @StringRes val subtitle: Int,
            @StringRes val positiveButton: Int,
            @StringRes val negativeButton: Int? = null,
            val brandCode: String
    ) : MobileKeyPermissionsEvent()

}
