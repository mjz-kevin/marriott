package com.marriott.mrt.v10.features.common.debug.sub_features.push_notification

/**
 * UI state for the debug Push notification console.
 *
 * @param appUuid the Adobe Campaign mobile app UUID (APP_UUID) for the current build
 * @param pushServiceToken the TPNS registration token, or null if not yet registered
 * @param customerId the current customer id, or empty if signed out
 * @param systemPushEnabled whether system-level notifications are enabled for the app
 * @param miPushAppId Xiaomi (MiPush) app id from the build config
 * @param miPushAppKey Xiaomi (MiPush) app key from the build config
 * @param oppoPushAppId OPPO push app id from the build config
 * @param oppoPushAppKey OPPO push app key from the build config
 * @param payloads the most recent raw push payloads received this process, newest first
 */
data class PushNotificationConsoleState(
    val appUuid: String = "",
    val pushServiceToken: String? = null,
    val customerId: String = "",
    val systemPushEnabled: Boolean = false,
    val miPushAppId: String = "",
    val miPushAppKey: String = "",
    val oppoPushAppId: String = "",
    val oppoPushAppKey: String = "",
    val payloads: List<PushPayloadEntry> = emptyList()
)
