package com.marriott.mrt.v10.core.push_notification.push_handling.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.showNotification
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * This worker class handles the pushes if other worker class doesnt handle the push
 */
@HiltWorker
class DefaultPushWorker @AssistedInject constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        inputData.getString(PushConstants.KEY_ACTION_ID)?.let { actionId ->
            val pendingIntent = DeepLinkUtils.buildPendingIntent(
                    applicationContext,
                    getParams(actionId)
            )

            applicationContext.showNotification(
                    title = inputData.getString(PushConstants.KEY_TITLE),
                    body = inputData.getString(PushConstants.KEY_BODY),
                    actionId = actionId,
                    pendingIntent = pendingIntent
            )
        }
    }

    private fun getParams(actionId: String) = mapOf(
            DeepLinkConstants.Param.FUNCTION_ID to actionId,
            DeepLinkConstants.Param.CONFIRMATION_NUMBER to inputData.getString(
                    PushConstants.KEY_CONFIRMATION_NUMBER
            )
                    .orEmpty(),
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
            )
                    .orEmpty(),
            DeepLinkConstants.Param.SHARE_TOKEN to inputData.getString(
                    PushConstants.KEY_SHARED_TOKEN
            )
                    .orEmpty(),
            DeepLinkConstants.Param.IS_FROM_PUSH to true.toString(),
            DeepLinkConstants.Param.SURVEY_ID to inputData.getString(
                    PushConstants.KEY_SURVEY_ID
            )
                    .orEmpty(),
            PushConstants.KEY_DESTINATION_URL to inputData.getString(
                    PushConstants.KEY_DESTINATION_URL
            )
                    .orEmpty(),
            DeepLinkConstants.Param.ANALYTICS_ACTION_NAME to inputData.getString(
                    PushConstants.KEY_ANALYTICS_ACTION_NAME
            ).orEmpty()
    )
}
