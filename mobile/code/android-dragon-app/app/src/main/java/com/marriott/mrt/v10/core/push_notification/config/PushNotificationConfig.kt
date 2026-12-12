package com.marriott.mrt.v10.core.push_notification.config

import com.tencent.android.tpush.XGPushConfig
import com.tencent.android.tpush.XGPushManager

object PushNotificationConfig {

    /**
     * Method is used to set the push's provider init automatically or not.
     * If the value of the auto is true, then the provider will initiate automatically when the [XGPushManager.registerPush] method is called.
     * If the value of auto is false, then the SDK will initiate as default.
     */
    fun setAutoInit(auto: Boolean) {
        XGPushConfig.setAutoInit(auto)
    }
}
