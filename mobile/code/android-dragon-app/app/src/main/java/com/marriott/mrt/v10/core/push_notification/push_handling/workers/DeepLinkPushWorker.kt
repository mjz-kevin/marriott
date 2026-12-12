package com.marriott.mrt.v10.core.push_notification.push_handling.workers

import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.showNotification
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * This worker class handles the DL action type. It reads the deeplink URL from "destinationUrl" field in the push payload
 * We are expecting here to receive only application's deep link URL
 */
@HiltWorker
class DeepLinkPushWorker @AssistedInject constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val tag: String? by lazy {
        DeepLinkPushWorker::class.java.simpleName
    }

    override suspend fun doWork(): Result {
        val destinationUrl = inputData.getString(PushConstants.KEY_DESTINATION_URL)
        if (!destinationUrl.isNullOrEmpty()) {
            try {
                // Check if the Deeplink is a In-app deeplink(marriott://mobile)
                val uri = if (DeepLinkUtils.isDeepLink(destinationUrl)) {
                    createUriForAppDeepLinks(destinationUrl)
                } else {
                    createUriLinkForHttpDeepLinks(destinationUrl)
                }

                applicationContext.showNotification(
                        title = inputData.getString(PushConstants.KEY_TITLE),
                        body = inputData.getString(PushConstants.KEY_BODY),
                        actionId = NotificationTypes.CheckInNotification.type,
                        pendingIntent = DeepLinkUtils.buildPendingIntent(
                                applicationContext,
                                uri

                        )
                )
            } catch (exception: Exception) {
                TLogger.e(tag, exception.message, exception)
            }
        }
        return Result.success()
    }

    private fun createUriLinkForHttpDeepLinks(destinationUrl: String): Uri {
        val map = mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to NotificationTypes.DeeplinkNotification.type,
                DeepLinkConstants.Param.URL to DeepLinkUtils.encodeUrl(destinationUrl),
                DeepLinkConstants.Param.TITLE to inputData.getString(PushConstants.KEY_TITLE)
                        .getOrDefault(),
                DeepLinkConstants.Param.TURL to inputData.getString(
                        PushConstants.KEY_TURL
                ).orEmpty(),
                DeepLinkConstants.Param.SOURCE_ID to inputData.getString(
                        PushConstants.KEY_SOURCE_ID
                ).orEmpty(),
                DeepLinkConstants.Param.BROAD_LOG_ID to inputData.getString(
                        PushConstants.KEY_BROAD_LOG_ID
                ).orEmpty(),
                DeepLinkConstants.Param.DELIVERY_ID to inputData.getString(
                        PushConstants.KEY_DELIVERY_ID
                ).orEmpty(),
                DeepLinkConstants.Param.IS_FROM_PUSH to true.toString(),
                DeepLinkConstants.Param.ANALYTICS_ACTION_NAME to inputData.getString(
                        PushConstants.KEY_ANALYTICS_ACTION_NAME
                ).orEmpty()
        )
        return DeepLinkUtils.createDeepLinkUri(DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL, map)
    }

    private fun createUriForAppDeepLinks(destinationUrl: String) = DeepLinkUtils.createDeepLinkUri(
            destinationUrl,
            mapOf(
                    DeepLinkConstants.Param.TURL to inputData.getString(
                            PushConstants.KEY_TURL
                    ).orEmpty(),
                    DeepLinkConstants.Param.SOURCE_ID to inputData.getString(
                            PushConstants.KEY_SOURCE_ID
                    ).orEmpty(),
                    DeepLinkConstants.Param.BROAD_LOG_ID to inputData.getString(
                            PushConstants.KEY_BROAD_LOG_ID
                    ).orEmpty(),
                    DeepLinkConstants.Param.DELIVERY_ID to inputData.getString(
                            PushConstants.KEY_DELIVERY_ID
                    ).orEmpty(),
                    DeepLinkConstants.Param.IS_FROM_PUSH to true.toString(),
                    DeepLinkConstants.Param.ANALYTICS_ACTION_NAME to inputData.getString(
                            PushConstants.KEY_ANALYTICS_ACTION_NAME
                    ).orEmpty()
            )
    )
}
