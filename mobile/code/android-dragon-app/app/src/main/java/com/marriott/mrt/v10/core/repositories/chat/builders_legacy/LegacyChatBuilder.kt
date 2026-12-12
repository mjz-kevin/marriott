package com.marriott.mrt.v10.core.repositories.chat.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.consumers.request.ConsumersTokenRequest
import com.marriott.mrt.core.network.services.consumers.response.ConsumersTokenResponse
import com.marriott.mrt.core.network.services.salesforce.request.TripsChatServiceRequest
import com.marriott.mrt.core.network.services.salesforce.response.TripsChatServiceRequestResponse
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.features.in_stay.in_stay.InStayUtils
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.salesforce.SalesforceChatApisService
import com.marriott.mrt.v10.core.networking.salesforce.response.SalesforceChatMessagesResponse
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.persistence.models.chat.SenderType
import com.marriott.mrt.v10.core.persistence.models.chat.filterAndAddMessage
import com.marriott.mrt.v10.core.persistence.models.chat.maxCreationTime
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.repositories.chat.getCreatedTimeLong
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder for Chat API calls.
 *
 * Builder is used either by the repository in the getChat modelState or by the Chat Workers.
 */
@Deprecated("Use ChatBuilder outside of the builders_legacy package")
class LegacyChatBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val mrtDateResolver: MRTDateResolver,
        private val salesforceChatApisService: SalesforceChatApisService,
) {

    companion object {
        const val DEFAULT_GUEST_SERVICE_ID = "1.AES" // from what I see, everything uses default.
    }

    /**
     * Creates an SF Token to be used for authentication for chat. This token is stored on
     * device and lives for a specified duration. It can expire and there is an interceptor that
     * also takes care of retrying to load the SFToken retrieval for chat calls.
     *
     * See: SalesforceRetryTokenAuthenticator
     */
    private suspend fun createSFToken(): Either<String, ApiError> = withContext(Dispatchers.IO) {
        val tokenRequest = ConsumersTokenRequest.Builder(null)
                .setConsumerId(authManager.customerId)
                .setFlush(false)//false here. On interceptor, this is conditional
                .setTypes(ConsumersTokenRequest.TYPE_CHAT_SALESFORCE)
                .build()

        return@withContext fetchRequest<ConsumersTokenResponse>(
                tokenRequest
        ).mapToEither("failed to retrieve new token") {
            it.tokenInfoList?.get(0)?.let { tokenInfo ->
                authManager.setSalesforceToken(tokenInfo.accessToken)
                authManager.setSalesforceTokenExpiry(tokenInfo.expiresIn)

                tokenInfo.accessToken.orEmpty()
            }.orEmpty()
        }
    }

    /**
     * Initiates a new chat and returns a caseId to be used for chats with this confirmation number
     *
     * This function kicks off up to three different API calls, and at minimum 2.
     *
     * The first call is to create a new chat on the MPG backend that sets up a CaseId.
     * The second call is to create a Salesforce token so that we are authorized to send messages.
     * The token call is optional as we may already have one that is valid (they live for up to 12 hours).
     * Finally the last call is to check for messages from salesforce. This is required now because we MUST get a
     * feedID to be able to send messages and it is only returned on the retrieve messages call
     *
     * Note that we use a previousChatModelProvider function here to take care of loading the latest
     * value from our Dao so that we are not losing critical data from synchronous updates.
     */
    suspend fun buildChat(
            confirmationNumber: String,
            updateLastReadTime: Boolean = false,
            previousChatModelProvider: suspend () -> ChatModel?
    ): Either<ChatModel, ApiError> = withContext(Dispatchers.IO) {
        val chatModel = previousChatModelProvider()
        val newChatModelProvider: (suspend () -> ChatModel?)? =
                if (chatModel == null) {
                    //No previous chat on device, so we need to get the case id from backend
                    val chatInitRequest = TripsChatServiceRequest.Builder(null)
                            .setConfirmationNo(confirmationNumber)
                            .setItemId(InStayUtils.encodeServiceId(confirmationNumber))
                            .setGuestServiceId(DEFAULT_GUEST_SERVICE_ID)
                            .build()

                    //First make call to create new case.
                    val chatInitResponse =
                            fetchRequest<TripsChatServiceRequestResponse>(chatInitRequest)

                    if (chatInitResponse.isHttpStatusCodeSuccess) {
                        //received case id, create new model locally for use.
                        {
                            ChatModel(
                                    confirmationNumber = confirmationNumber,
                                    caseId = chatInitResponse.caseId
                            )
                        }
                    } else {
                        //if we couldn't get a case id, this will result in a failure
                        null
                    }

                } else {
                    //previous chat existed, lets use it.
                    previousChatModelProvider
                }

        //only proceed if we have a chat model (meaning we have a case id)
        return@withContext if (newChatModelProvider != null) {
            //double check that we have a good SF token
            if (authManager.isSalesforceTokenExpired) {
                createSFToken()
            }

            //Instantly check for new messages. This is what will ensure we have a proper feedId
            checkForNewMessages(newChatModelProvider, updateLastReadTime)
        } else {
            Either.Failure(ApiError("Failed to begin a new chat"))
        }
    }

    /**
     * Check for new messages based on the provided ChatModel. This also takes care of
     * reconciling chat history on the device and from SF.
     *
     * This should be called from the Worker when we know what the CaseId/Confirmation Number is.
     */
    private suspend fun checkForNewMessages(
            previousChatModelProvider: suspend () -> ChatModel?,
            updateLastReadTime: Boolean = false
    ): Either<ChatModel, ApiError> = withContext(Dispatchers.IO) {
        val latestChatModel = previousChatModelProvider()
        val response = salesforceChatApisService.checkNewMessages(
                latestChatModel?.caseId.orEmpty(),
                latestChatModel?.maxCreationTime().getOrDefault().toString()
        )
        when (response) {
            is Either.Success -> {
                processChatResponse(latestChatModel, response, updateLastReadTime)
            }

            is Either.Failure -> {
                Either.Failure(ApiError("Failed to retrieve new messages"))
            }
        }
    }

    private fun processChatResponse(
            existingChatModel: ChatModel?,
            response: Either.Success<SalesforceChatMessagesResponse>,
            updateLastReadTime: Boolean
    ): Either<ChatModel, ApiError> {
        return if (existingChatModel != null) {
            var editedChats = mutableListOf<MessageModel>().apply {
                addAll(existingChatModel.messages)
            }
            response.value.comments?.records?.forEach { chatItem ->
                var senderType = SenderType.Associate
                var messageState = MessageStatus.Received
                if (chatItem.user?.id.equals(response.value.guestId, true)) {
                    senderType = SenderType.Guest
                    messageState = MessageStatus.Sent
                }

                val newMessage = MessageModel(
                        sfMessageId = chatItem.id,
                        senderType = senderType,
                        messageStatus = messageState,
                        timeStamp = chatItem.createdDate?.getCreatedTimeLong(
                                dateResolver = mrtDateResolver
                        ).getOrDefault(),
                        message = chatItem.text.orEmpty()
                )

                editedChats = editedChats.filterAndAddMessage(newMessage)

            }

            Either.Success(
                    existingChatModel.copy(
                            lastReadTime = if (updateLastReadTime) {
                                DeviceUtils.Application.currentSystemTimeInMillis()
                            } else {
                                existingChatModel.lastReadTime
                            },
                            feedId = response.value.feedId.orEmpty(), //remove tempFeedId and use the actual one
                            messages = editedChats.sortedWith(
                                    //sort like this because auto responses use same time stamp as first message and it will cause out of order chat.
                                    compareBy<MessageModel> {
                                        it.timeStamp
                                    }.thenBy {
                                        it.senderType
                                    }
                            )
                    ).copyModelInfo(existingChatModel)
            )
        } else {
            Either.Failure(ApiError("Failed to retrieve new messages"))
        }
    }

}
