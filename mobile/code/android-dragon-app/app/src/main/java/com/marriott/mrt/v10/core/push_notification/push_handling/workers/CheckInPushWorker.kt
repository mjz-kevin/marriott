package com.marriott.mrt.v10.core.push_notification.push_handling.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.KEY_CONFIRMATION_NUMBER
import com.marriott.mrt.v10.core.push_notification.push_handling.showNotification
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * This worker class handle the check-in push notification. Check-in pushes are two types
 *  Rich Push - In this push we wish to show the property image in the notification.
 *  Normal Push - Normal check-in push is like other pushes we just show title and message
 */
@HiltWorker
class CheckInPushWorker @AssistedInject constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        val featureFlagRepository: FeatureFlagRepository,
        val propertyRepository: PropertyRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        inputData.getString(KEY_CONFIRMATION_NUMBER)?.let {
            applicationContext.showNotification(
                    title = inputData.getString(PushConstants.KEY_TITLE),
                    body = inputData.getString(PushConstants.KEY_BODY),
                    actionId = NotificationTypes.CheckInNotification.type,
                    pendingIntent = DeepLinkUtils.buildPendingIntent(
                            applicationContext,
                            mapOf(
                                    DeepLinkConstants.Param.FUNCTION_ID to DeepLinkConstants.Screen.CHECK_IN,
                                    DeepLinkConstants.Param.CONFIRMATION_NUMBER to it,
                                    DeepLinkConstants.Param.SOURCE_ID to inputData.getString(
                                            PushConstants.KEY_SOURCE_ID
                                    )
                                            .orEmpty(),
                                    DeepLinkConstants.Param.CAMPAIGN_KEY to inputData.getString(
                                            PushConstants.KEY_CAMPAIGN_KEY
                                    )
                                            .orEmpty(),
                                    DeepLinkConstants.Param.CUSTOMER_KEY to inputData.getString(
                                            PushConstants.KEY_CUSTOMER_KEY
                                    )
                                            .orEmpty(),
                                    DeepLinkConstants.Param.DELIVERY_ID to inputData.getString(
                                            PushConstants.KEY_DELIVERY_ID
                                    )
                                            .orEmpty(),
                                    DeepLinkConstants.Param.BROAD_LOG_ID to inputData.getString(
                                            PushConstants.KEY_BROAD_LOG_ID
                                    )
                                            .orEmpty(),
                                    DeepLinkConstants.Param.TURL to inputData.getString(
                                            PushConstants.KEY_TURL
                                    ).getOrDefault(""),
                                    DeepLinkConstants.Param.IS_FROM_PUSH to true.toString(),
                                    DeepLinkConstants.Param.ANALYTICS_ACTION_NAME to inputData.getString(
                                            PushConstants.KEY_ANALYTICS_ACTION_NAME
                                    ).orEmpty()
                            )
                    )
            )

        }

        return Result.success()
    }

}
