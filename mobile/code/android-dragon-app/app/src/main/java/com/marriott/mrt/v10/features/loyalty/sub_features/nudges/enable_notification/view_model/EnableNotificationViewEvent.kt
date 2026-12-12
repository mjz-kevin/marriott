package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model

sealed class EnableNotificationViewEvent {
    data object DismissDialog : EnableNotificationViewEvent()
    data object NavigateCloseEvent : EnableNotificationViewEvent()
    data class RequestNotificationPermission(val isPermissionDeniedPermanently: Boolean) : EnableNotificationViewEvent()
    data class DisplayProgressLoader(val isVisible: Boolean) : EnableNotificationViewEvent()
}
