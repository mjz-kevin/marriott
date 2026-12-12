package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model

sealed class MarketingPushNotificationNudgeEvents {

    object ClosePromotionNudgeDialog : MarketingPushNotificationNudgeEvents()
    object RequestNotificationPermission : MarketingPushNotificationNudgeEvents()
    object DisplayNavigateToAppSettings : MarketingPushNotificationNudgeEvents()

}
