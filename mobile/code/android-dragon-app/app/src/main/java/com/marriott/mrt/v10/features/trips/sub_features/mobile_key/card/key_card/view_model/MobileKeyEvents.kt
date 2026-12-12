package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * To handle the events related to between MobileKeyFragment and MobileKeyViewModel.
 */
sealed class MobileKeyEvents {
    data object NavigateBack : MobileKeyEvents()
    data object NavigateToMobileKeyTutorial : MobileKeyEvents()
    data object NavigateToWhereMobileKeyWorks : MobileKeyEvents()
    data object NavigateToBluetoothSettings : MobileKeyEvents()
    data class DisplayErrorMessage(val error: String) : MobileKeyEvents()
    data class NavigateToRoomDirections(val confirmationNumber: String) : MobileKeyEvents()
    data class NavigateToSharedMobileKeys(val confirmationNumber: String) : MobileKeyEvents()
    data class PermissionError(
            @StringRes val title: Int,
            @StringRes val message: Int,
            @StringRes val positiveText: Int
    ) : MobileKeyEvents()

    data class ShowActionDialog(
            @DrawableRes val icon: Int,
            @StringRes val title: Int,
            @StringRes val subtitle: Int,
            @StringRes val button: Int,
            val brandCode: String
    ) : MobileKeyEvents()

    data class ShowMobileKeyAccessPrompts(
            val brandCode: String? = null,
            val analyticsPageName: String,
    ) : MobileKeyEvents()
    data class NavigateToPhoneCall(val phoneNumber: String) : MobileKeyEvents()
    data object NavigateBackFromUnlockFlow : MobileKeyEvents()
    data object StartUnlockingAnimation : MobileKeyEvents()
    data class StartTryAgainAnimation(val shouldCallFrontDesk: Boolean) : MobileKeyEvents()
    data object RetryUnlockTransition : MobileKeyEvents()
    data class StartSuccessAnimation(val shouldDismissBottomSheet: Boolean) : MobileKeyEvents()
}
