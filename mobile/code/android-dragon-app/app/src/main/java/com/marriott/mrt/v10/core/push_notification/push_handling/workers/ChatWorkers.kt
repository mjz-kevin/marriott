package com.marriott.mrt.v10.core.push_notification.push_handling.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.showNotification
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

object ChatArgs {
    const val CHAT_CONFIRMATION_CODE = "CHAT_CONFIRMATION_CODE"
}

/**
 * Worker Class to be used to retrieve new messages. This is called by the ChatRepository
 * which can initiate the work either from the push notification, chat conversation page, or chat page.
 *
 * This worker expects to receive one argument, CHAT_CONFIRMATION_CODE which will be used to build/retrieve
 * appropriate chat model
 *
 */
@HiltWorker
class ChatWorker @AssistedInject constructor(
        @Assisted val context: Context,
        @Assisted val params: WorkerParameters,
        val chatRepository: ChatRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        //grab confirmation code.
        val confirmationCode = inputData.getString(PushConstants.KEY_CONFIRMATION_NUMBER)
        val pushTitle = inputData.getString(PushConstants.KEY_TITLE)
        //we can't do anything if the confirmation code isn't there. Shouldn't happen.
        if (confirmationCode.isNullOrEmpty()) {
            return Result.failure()
        }

        val chatDownloadResponse = chatRepository.checkForNewMessages(confirmationCode)

        return if (chatDownloadResponse is LoadingState.Success) {
            pushTitle?.let {
                context.showNotification(
                        pushTitle,
                        chatDownloadResponse.value()?.messages?.last()?.message.orEmpty(),
                        chatDownloadResponse.value()?.messages?.last()?.sfMessageId?.hashCode(),
                        NotificationTypes.ChatNotification.type,
                        DeepLinkUtils.buildPendingIntent(
                                context,
                                mapOf(
                                        DeepLinkConstants.Param.FUNCTION_ID to NotificationTypes.ChatNotification.type,
                                        DeepLinkConstants.Param.CONFIRMATION_NUMBER to confirmationCode,
                                        DeepLinkConstants.Param.TURL to inputData.getString(
                                                PushConstants.KEY_TURL
                                        ).orEmpty(),
                                        DeepLinkConstants.Param.ANALYTICS_ACTION_NAME to inputData.getString(
                                                PushConstants.KEY_ANALYTICS_ACTION_NAME
                                        ).orEmpty()
                                )
                        )
                )
            }
            Result.success()
        } else {
            Result.failure()
        }
    }
}
