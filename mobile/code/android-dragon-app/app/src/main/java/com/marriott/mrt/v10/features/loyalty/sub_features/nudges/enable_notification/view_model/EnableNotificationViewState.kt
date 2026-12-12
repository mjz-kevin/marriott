package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R

data class EnableNotificationViewState(
        @StringRes val buttonTextResId: Int = R.string.ENABLE_NOTIFICATION_ALLOW_BUTTON_TITLE,
        val isOffersSwitchEnabled: Boolean = false,
        val hasTappedRegisterButton: Boolean = false
)
