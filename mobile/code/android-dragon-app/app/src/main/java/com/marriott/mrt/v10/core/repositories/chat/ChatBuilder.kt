package com.marriott.mrt.v10.core.repositories.chat

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCrmTokenQuery.OnHotelOpsCrmToken
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateServiceRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateStayServiceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateStayServiceRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCrmType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.networking.salesforce.SalesforceChatApisService
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.persistence.models.chat.SenderType
import com.marriott.mrt.v10.core.persistence.models.chat.filterAndAddMessage
import com.marriott.mrt.v10.core.persistence.models.chat.maxCreationTime
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for building the latest [ChatModel]
 */
class ChatBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val mrtDateResolver: MRTDateResolver,
        private val tripsService: TripsService,
        private val salesforceChatApisService: SalesforceChatApisService
) {
    companion object {
        const val CHAT_SERVICE_CODE = "1.AES"
    }

    /**
     * Builds/Refreshes the latest chat for the given confirmation number
     *
     * The first call is to create a new chat on the MPG backend that sets up a CaseId.
     * The second call is to create a Salesforce token so that we are authorized to send messages.
     * The token call is optional as we may already have one that is valid (they live for up to 12 hours).
     * Finally the last call is to check for messages from salesforce. This is required now because we MUST get a
     * feedID to be able to send messages and it is only returned on the retrieve messages call
     *
     * Note that we use a previousChatModelProvider function here to take care of loading the latest
     * value from our Dao so that we are not losing critical data from synchronous updates.
     *
     * @param trip: contains necessary trip details
     * @param confirmationNumber: confirmation number on the reservation
     * @param shouldUpdateLastReadTime: true if we should update the last time user has opened a chat on this device
     * @param previousChatModelProvider: higher-order function that gives us the latest chatModel for this reservation
     */
    suspend fun buildChat(
            trip: Trip?,
            confirmationNumber: String,
            shouldUpdateLastReadTime: Boolean = false,
            previousChatModelProvider: suspend () -> ChatModel?
    ): Either<ChatModel, ApiError> = withContext(Dispatchers.IO) {
        if (trip == null) {
            return@withContext Either.Failure(ApiError("Failed to retrieve new messages"))
        }

        val finalChatModelProvider: (suspend () -> ChatModel?)? =
                if (previousChatModelProvider() == null) {
                    // No previous chat on device, so we need to get the case id from backend
                    createNewChatModel(confirmationNumber = confirmationNumber, trip = trip)
                } else {
                    previousChatModelProvider
                }

        return@withContext if (finalChatModelProvider != null) {
            if (authManager.isSalesforceTokenExpired) {
                updateSalesforceToken(
                        customerId = authManager.customerIdOrEmpty,
                        trip = trip
                )
            }
            // Instantly check for new messages. This is what will ensure we have a proper feedId
            checkForNewMessages(
                    chatModelProvider = finalChatModelProvider,
                    updateLastReadTime = shouldUpdateLastReadTime
            )
        } else {
            Either.Failure(ApiError("Failed to retrieve new messages"))
        }
    }

    /**
     * Creates a new chat model with the correct case id
     *
     * @param confirmationNumber: confirmation number on the reservation
     * @param trip: trip data required for the service
     * @return ChatModel with the case id tied to the reservation or null if failed
     */
    private suspend fun createNewChatModel(
            confirmationNumber: String,
            trip: Trip
    ): (suspend () -> ChatModel?)? {
        val reservationInfo = HotelOpsActiveStayReservationInput(
                arrivalDate = trip.startDate,
                confirmationNumber = confirmationNumber,
                departureDate = trip.endDate.toOptional(),
                propertyCode = trip.propertyCode
        )

        // Create a stay service request with only one request: CHAT_WITH_US
        val tripsStayServicesResponse = tripsService.createServiceRequests(
                HotelOpsCreateStayServiceRequestInput(
                        reservation = reservationInfo,
                        serviceRequests = listOf(
                                HotelOpsCreateServiceRequestInput(
                                        service = HotelOpsCreateStayServiceInput(
                                                serviceCode = HotelOpsStayServiceCategoryType.CHAT_WITH_US.toOptional(),
                                        ).toOptional()
                                )
                        ),
                        source = HotelOpsSourceChannel.MOBILE
                )
        )

        return when (tripsStayServicesResponse) {
            is Either.Success -> {
                val stayServiceRequests = tripsStayServicesResponse.value.response
                        ?.hotelOperations?.guestServices?.createStayServiceRequest?.onHotelOpsCreateStayServiceRequest

                // Grab the first service request in the list as there should only be one in the response
                val serviceRequest = stayServiceRequests?.items?.firstOrNull()

                // Map the service request id (caseId) to a lambda that creates a ChatModel or if its null pass the null on
                serviceRequest?.id?.let { caseId ->
                    {
                        ChatModel(
                                confirmationNumber = confirmationNumber,
                                caseId = caseId
                        )
                    }
                }
            }

            is Either.Failure -> null
        }
    }

    /**
     * Gets a token from Salesforce to allow a guest to initiate a chat and saves it in [AuthManager]
     *
     * @param customerId: the guest's customer id
     * @param trip: trip containing required propertyCode
     */
    private suspend fun updateSalesforceToken(
            customerId: String,
            trip: Trip
    ): Either<OnHotelOpsCrmToken?, ApiError> {
        return tripsService.fetchCRMToken(
                customerId = customerId,
                type = HotelOpsCrmType.SALESFORCE,
                propertyCode = trip.propertyCode
        ).mapToEither("Failed to retrieve new token") {
            // Unwrap the query result
            val crmTokenResult = it?.hotelOperations?.guestServices?.crmToken
            crmTokenResult?.onHotelOpsCrmToken?.also { tokenData ->
                // Update auth manager with token and token expiry period
                authManager.setSalesforceToken(tokenData.token.orEmpty())
                authManager.setSalesforceTokenExpiry(tokenData.expiresIn?.toLong() ?: 0)
            }
        }
    }

    /**
     * Check for new messages based on the provided ChatModel. This also takes care of
     * reconciling chat history on the device and from Salesforce
     */
    private suspend fun checkForNewMessages(
            chatModelProvider: suspend () -> ChatModel?,
            updateLastReadTime: Boolean = false
    ): Either<ChatModel, ApiError> = withContext(Dispatchers.IO) {
        val latestChatModel = chatModelProvider()
        val response = salesforceChatApisService.checkNewMessages(
                latestChatModel?.caseId.orEmpty(),
                timeStamp = latestChatModel?.maxCreationTime().getOrDefault().toString()
        )
        when (response) {
            is Either.Success -> {
                val finalChatModelToUpdate = chatModelProvider()
                if (finalChatModelToUpdate != null) {
                    var combinedChats = mutableListOf<MessageModel>().apply {
                        // Adding old chat messages
                        addAll(finalChatModelToUpdate.messages)
                    }

                    response.value.comments?.records?.forEach { chatItem ->
                        // Creating new chat messages to combine with old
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

                        combinedChats = combinedChats.filterAndAddMessage(newMessage)
                    }

                    Either.Success(
                            finalChatModelToUpdate.copy(
                                    lastReadTime = if (updateLastReadTime) {
                                        DeviceUtils.Application.currentSystemTimeInMillis()
                                    } else {
                                        finalChatModelToUpdate.lastReadTime
                                    },
                                    feedId = response.value.feedId.orEmpty(), //remove tempFeedId and use the actual one
                                    messages = combinedChats.sortedWith(
                                            //sort like this because auto responses use same time stamp as first message and it will cause out of order chat.
                                            compareBy<MessageModel> {
                                                it.timeStamp
                                            }.thenBy {
                                                it.senderType
                                            }
                                    )
                            ).copyModelInfo(finalChatModelToUpdate)
                    )
                } else {
                    Either.Failure(ApiError("Failed to retrieve new messages"))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError("Failed to retrieve new messages"))
            }
        }
    }
}
