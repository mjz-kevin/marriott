package com.marriott.mrt.v10.features.common.debug.sub_features.push_notification

sealed class PushNotificationConsoleEvents {
    data object NavigateBack : PushNotificationConsoleEvents()
    data class ShowShareMenu(val text: String) : PushNotificationConsoleEvents()
}
