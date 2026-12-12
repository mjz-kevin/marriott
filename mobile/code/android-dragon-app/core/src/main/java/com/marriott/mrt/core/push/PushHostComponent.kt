package com.marriott.mrt.core.push

/**
 * An interface to obtain dependencies from parent module to Push Notification module
 */
interface PushHostComponent {
    /**
     * Provides the dependency of [PushNotificationProvider] into Push module
     */
    fun providePushNotificationProvider(): PushNotificationProvider
}
