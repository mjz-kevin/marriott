package com.marriott.mrt.v10.core.push_notification.push_handling

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.marriott.mrt.R
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_ACTION_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_ALT_CUSTOMER_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_ANALYTICS_ACTION_NAME
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_BODY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_BRAND_CODE
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_BROAD_LOG_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_CAMPAIGN_KEY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_CONFIRMATION_NUMBER
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_CUSTOMER_KEY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_DELIVERY_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_DESTINATION_URL
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_MUTATION_CONTENT
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_PROPERTY_CODE
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_SHARED_TOKEN
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_SOURCE_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_SURVEY_ID
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_TITLE
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_TURL
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_URL
import com.marriott.mrt.v10.core.push_notification.push_handling.workers.ChatWorker
import com.marriott.mrt.v10.core.push_notification.push_handling.workers.CheckInPushWorker
import com.marriott.mrt.v10.core.push_notification.push_handling.workers.DeepLinkPushWorker
import com.marriott.mrt.v10.core.push_notification.push_handling.workers.DefaultPushWorker
import java.time.Duration

/**
 * An extension function to handle the push notifications if the notification is not consumed by the app.
 * Method creates a job based upon the push notification type and executes it with the [CONSTRAINTS].
 * We have following jobs so far :
 * For Chat - [ChatWorker]
 * For Check-in - [CheckInPushWorker]
 * For other notifications - [DefaultPushWorker]
 */

fun WorkManager.handleNotification(pushNotification: PushNotificationModel) {
    // Lets handle Chat push separately. We wish to show the incoming message in the notification
    when (val actionId = pushNotification.actionId?.uppercase()) {
        NotificationTypes.ChatNotification.type -> handleChatPush(pushNotification)
        NotificationTypes.CheckInNotification.type -> handleCheckInPush(pushNotification)
        NotificationTypes.DeeplinkNotification.type -> handleDeepLinkPush(pushNotification)
        else -> handleDefaultPush(actionId, pushNotification)
    }
}

private fun WorkManager.handleDefaultPush(
        actionId: String?,
        pushNotification: PushNotificationModel
) = executeNotificationJob<DefaultPushWorker>(
        input = workDataOf(
                KEY_ACTION_ID to actionId,
                KEY_CONFIRMATION_NUMBER to pushNotification.confirmationNumber,
                KEY_ALT_CUSTOMER_ID to pushNotification.altCustId,
                KEY_TITLE to pushNotification.title,
                KEY_BODY to pushNotification.body,
                KEY_URL to pushNotification.url,
                KEY_DESTINATION_URL to pushNotification.destinationUrl,
                KEY_BRAND_CODE to pushNotification.brandCode,
                KEY_PROPERTY_CODE to pushNotification.propertyCode,
                KEY_SOURCE_ID to pushNotification.sourceId,
                KEY_CUSTOMER_KEY to pushNotification.customerKey,
                KEY_CAMPAIGN_KEY to pushNotification.campaignKey,
                KEY_DELIVERY_ID to pushNotification.deliveryId,
                KEY_BROAD_LOG_ID to pushNotification.logId,
                KEY_SHARED_TOKEN to pushNotification.sharedToken,
                KEY_TURL to pushNotification.tUrl,
                KEY_SURVEY_ID to pushNotification.surveyId,
                KEY_ANALYTICS_ACTION_NAME to pushNotification.analyticsActionName
        ),
        actionId = pushNotification.actionId,
        workerId = pushNotification.confirmationNumber
)

private fun WorkManager.handleDeepLinkPush(
        pushNotification: PushNotificationModel
) = executeNotificationJob<DeepLinkPushWorker>(
        input = workDataOf(
                KEY_TITLE to pushNotification.title,
                KEY_BODY to pushNotification.body,
                KEY_DESTINATION_URL to pushNotification.destinationUrl,
                KEY_SOURCE_ID to pushNotification.sourceId,
                KEY_TURL to pushNotification.tUrl,
                KEY_DELIVERY_ID to pushNotification.deliveryId,
                KEY_BROAD_LOG_ID to pushNotification.logId,
                KEY_ANALYTICS_ACTION_NAME to pushNotification.analyticsActionName
        ),
        actionId = pushNotification.actionId,
        workerId = "${pushNotification.actionId}:${pushNotification.deliveryId}"
)

private fun WorkManager.handleCheckInPush(
        pushNotification: PushNotificationModel
) = executeNotificationJob<CheckInPushWorker>(
        input = workDataOf(
                KEY_CONFIRMATION_NUMBER to pushNotification.confirmationNumber,
                KEY_TITLE to pushNotification.title,
                KEY_BODY to pushNotification.body,
                KEY_DESTINATION_URL to pushNotification.destinationUrl,
                KEY_MUTATION_CONTENT to pushNotification.mutableContent,
                KEY_SOURCE_ID to pushNotification.sourceId,
                KEY_CUSTOMER_KEY to pushNotification.customerKey,
                KEY_CAMPAIGN_KEY to pushNotification.campaignKey,
                KEY_DELIVERY_ID to pushNotification.deliveryId,
                KEY_BROAD_LOG_ID to pushNotification.logId,
                KEY_TURL to pushNotification.tUrl,
                KEY_ANALYTICS_ACTION_NAME to pushNotification.analyticsActionName
        ),
        actionId = pushNotification.actionId,
        workerId = pushNotification.confirmationNumber
)

private fun WorkManager.handleChatPush(
        pushNotification: PushNotificationModel
) = executeNotificationJob<ChatWorker>(
        input = workDataOf(
                KEY_CONFIRMATION_NUMBER to pushNotification.confirmationNumber,
                KEY_TITLE to pushNotification.body,
                KEY_BODY to pushNotification.body,
                KEY_DESTINATION_URL to pushNotification.destinationUrl,
                KEY_TURL to pushNotification.tUrl,
                KEY_ANALYTICS_ACTION_NAME to pushNotification.analyticsActionName
        ),
        actionId = pushNotification.actionId,
        workerId = pushNotification.confirmationNumber
)

/**
 * A generic extension function to [WorkManager] to execute the given job defined by [T]
 */
private inline fun <reified T : CoroutineWorker> WorkManager.executeNotificationJob(
        input: Data,
        actionId: String?,
        workerId: String? = ""
) {
    val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    val requestMessagesRequest = OneTimeWorkRequestBuilder<T>()
            .setInputData(input)
            .setConstraints(constraint)
            .setInitialDelay(Duration.ZERO)
            .addTag(actionId.orEmpty())
            .build()

    workerId?.let {
        beginUniqueWork(
                it, // unique worker for each confirmation
                ExistingWorkPolicy.REPLACE,
                requestMessagesRequest

        ).enqueue()
    }
}

/**
 * An extension function to show push notification in System Notification tray. Notification accepts following
 * parameters:
 * [title] - Title of the notification
 * [body] - the message goes in notification
 * [notificationId] - Optional, if not given , it picks the [System.currentTimeMillis] value
 * [actionId] - The push notification type
 * [pendingIntent] pending Intent to be executed when notification is tapped
 *
 */
@SuppressLint("MissingPermission") //suppressing as it is checking but lint is not seeing the check
fun Context.showNotification(
        title: String?,
        body: String?,
        notificationId: Int? = System.currentTimeMillis().toInt(),
        actionId: String,
        pendingIntent: PendingIntent? = null
) {
    val notificationManager = NotificationManagerCompat.from(this)

    if (!canShowNotifications() || !notificationManager.areNotificationsEnabled()) {
        return//affects Android 13 and above. Only notify if notification permission received.
    }

    val notificationType = NotificationTypes.getNotificationType(actionId)
    val builder = NotificationCompat.Builder(
            this,
            notificationType?.channelId
                    ?: NotificationTypes.CHANNEL_ID_OTHER
    ).apply {
        setContentTitle(title ?: getString(R.string.MARRIOTT_BONVOY))
        setSmallIcon(R.drawable.ic_notification_10)
        setContentText(body)
        setAutoCancel(true)
        setStyle(NotificationCompat.BigTextStyle().bigText(body))
        priority = notificationType?.importance ?: NotificationManager.IMPORTANCE_DEFAULT
        pendingIntent?.let { intent ->
            setContentIntent(intent)
        }
    }
    notificationManager.notify(notificationId ?: body.hashCode(), builder.build())
}

/**
 * Method creates the channels for notification
 */
fun Context.createNotificationChannels() {
    val manager = NotificationManagerCompat.from(this)
    NotificationTypes.getChannelTypes().forEach {
        it.name = getString(
                when (it.id) {
                    NotificationTypes.CHANNEL_ID_STAY -> R.string.NOTIFICATION_CHANNEL_STAY
                    NotificationTypes.CHANNEL_ID_ACCOUNT -> R.string.NOTIFICATION_CHANNEL_ACCOUNT
                    NotificationTypes.CHANNEL_ID_SURVEY -> R.string.NOTIFICATION_CHANNEL_SURVEY
                    else -> R.string.NOTIFICATION_CHANNEL_OTHER
                }
        )
        manager.createNotificationChannel(it)
    }
}

/**
 * Utility to check if notification permission is present.
 */
private fun Context.canShowNotifications(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ActivityCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        //anything below Tiramisu doesn't require permissions, thus true.
        true
    }
}
