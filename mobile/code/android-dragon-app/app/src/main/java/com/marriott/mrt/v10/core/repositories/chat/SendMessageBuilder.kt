package com.marriott.mrt.v10.core.repositories.chat

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.salesforce.SalesforceChatApisService
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for sending messages within Salesforce
 */
class SendMessageBuilder @Inject constructor(
        val dateResolver: MRTDateResolver,
        private val salesforceChatApisService: SalesforceChatApisService
) {

    /**
     * Send the provided Message Model to the associated Chat. This will output the same MessageModel
     * back, but the status will be updated to either a success/failure.
     */
    suspend fun sendMessage(messageModel: MessageModel, feedId: String): MessageModel = withContext(
            Dispatchers.IO
    ) {
        when (
            val chatMessageResponse =
                    salesforceChatApisService.sendMessage(
                            feedId = feedId,
                            message = listOf(messageModel.message)
                    )
        ) {
            is Either.Success -> {
                messageModel.copy(
                        sfMessageId = chatMessageResponse.value.id, //important so we can later reconcile with chat history
                        messageStatus = MessageStatus.Sent,
                        timeStamp = chatMessageResponse.value.createdDate?.getCreatedTimeLong(
                                dateResolver = dateResolver
                        ).getOrDefault() //update timestamp as the official send time
                )
            }

            is Either.Failure -> {
                messageModel.copy(messageStatus = MessageStatus.ErrorSend)
            }
        }
    }
}
