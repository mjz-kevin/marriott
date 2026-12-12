package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus

sealed class MobileKeySharedKeysEvents {
    object OnUpdate : MobileKeySharedKeysEvents()
    object NavigateBack : MobileKeySharedKeysEvents()
    object NavigateUp : MobileKeySharedKeysEvents()
    object NavigateToEducationScreen : MobileKeySharedKeysEvents()
    data class NavigateToShare(val shareKeyContent: String) : MobileKeySharedKeysEvents()
    data class ShowShareYourKey(val tripId: String) : MobileKeySharedKeysEvents()
    data class DisplayToast(val message: String) : MobileKeySharedKeysEvents()
    data class DisplayErrorMessage(val message: String) : MobileKeySharedKeysEvents()
    data class ShowDeleteInvitationConfirmationDialog(val sharedKeyToken: String) : MobileKeySharedKeysEvents()
    data class ShowDenyConfirmationDialog(val sharedKeyToken: String) : MobileKeySharedKeysEvents()
    data class NavigateToSharedMobileKeyMenu(
            val keyStatus: SharedKeyStatus,
            val sharedKeyToken: String
    ) : MobileKeySharedKeysEvents()

    data class DisplayFullScreenProgressLoader(
            val isVisible: Boolean,
            val progressMessage: String? = null
    ) : MobileKeySharedKeysEvents()

    data class ShowActionDialog(
            @DrawableRes val icon: Int,
            @StringRes val title: Int? = null,
            val titleString: String? = null,
            @StyleRes val titleStyle: Int? = null,
            @StringRes val subtitle: Int,
            @StringRes val button: Int,
            @StringRes val negativeButton: Int? = null,
            val dialogId: String,
            val brandCode: String
    ) : MobileKeySharedKeysEvents()
}
