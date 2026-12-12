package com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model

import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatMessageViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatConversationViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val chatRepository: ChatRepository,
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val brandInfo: BrandInfo,
        pushNotificationRepository: PushNotificationRepository
) : MarriottBaseViewModel<ChatConversationState, ChatConversationEvent>() {

    private var chatCollectionJob: Job? = null
    private var fragmentResumed: Boolean = true //to be used by the looping message checks

    val chatNotifications = pushNotificationRepository.onPushNotificationEvent(NotificationTypes.ChatNotification)

    override fun buildInitialState() = ChatConversationState()

    init {
        viewModelScope.launch {
            chatRepository.getAllActiveChat().collect {
                startChatCollections()
                //build UI
                val items = it.sortedByDescending { chatModel ->
                    chatModel.messages.lastOrNull()?.timeStamp ?: 0L
                }.mapNotNull { chatModel ->
                    chatModel.toConversationItem()
                }

                updateState {
                    copy(
                            conversationItems = items
                    )
                }
            }
        }
    }

    fun onConversationClicked(confirmationNumber: String) {
        sendEvent(ChatConversationEvent.NavigateToChat(confirmationNumber))
    }

    /**
     * Called by the fragment when it receives notification of a new Push for Chat
     */
    fun chatPushReceived(push: PushNotificationModel) {
        push.confirmationNumber?.let {
            viewModelScope.launch { chatRepository.checkForNewMessages(it) }
        }
    }

    /**
     * Fire Back Pressed Event
     */
    fun onBackClicked() {
        sendEvent(ChatConversationEvent.BackPressed)
    }

    /**
     * called by lifecycle changes from the fragment. If resumed, thne our looping
     * message checks can continue. This helps ensure multiple checks arent firing when the
     * user navigates forward to the Messages Screen.
     */
    fun fragmentIsResumed(isResumed: Boolean) {
        this.fragmentResumed = isResumed
    }

    private suspend fun ChatModel.toConversationItem(): ChatConversationItem? {
        val propInfo = loadHotelInfo(confirmationNumber) ?: return null

        val brandLogo = brandInfo.getBrandLogo(
                propInfo.brandCode,
                propInfo.propertyCode,
                propInfo.hasUniqueLogo
        )
                .getOrDefault()

        val isUnread = messages.lastOrNull()?.timeStamp ?: 0 > lastReadTime

        val previewMessage = messages.lastOrNull()?.message
                ?: mrtContentResolver.getString(R.string.CHAT_CONVERSATION_EMPTY_TEXT)

        val timeText = messages.lastOrNull()?.timeStamp?.let { chatRepository.getConversationDisplayTime(it) }

        val unReadText = if (isUnread) {
            mrtContentResolver.getString(R.string.CHAT_ADA_NEW_MESSAGE) + ", "
        } else {
            ""
        }

        return ChatConversationItem(
                isUnread = isUnread,
                title = propInfo.propertyName,
                message = previewMessage,
                contentDescription = unReadText + "${propInfo.propertyName}, $previewMessage, $timeText",
                timeText = timeText,
                brandCode = propInfo.brandCode.orEmpty(),
                brandLogo = brandLogo,
                confirmationNumber = confirmationNumber
        )
    }

    /**
     * Every 30 Seconds, request that we update all chats on screen
     */
    private fun startChatCollections() {
        if (chatCollectionJob == null) {
            chatCollectionJob = viewModelScope.launch {
                while (this.isActive) {
                    if (fragmentResumed) {
                        chatRepository.getAllActiveChat().firstOrNull()?.let { activeChats ->
                            val chatJobs = mutableListOf<Deferred<*>>()
                            activeChats.forEach {
                                chatJobs.add(
                                        async {
                                            chatRepository.checkForNewMessages(it.confirmationNumber)
                                        }
                                )
                            }
                            chatJobs.awaitAll()
                        }
                    }
                    delay(ChatMessageViewModel.CHAT_COLLECTION_REPEAT)
                }
            }
        }
    }

    /**
     * Return Hotel Info needed to show each row item.
     *
     * If any value is null, don't show row. This should never happen.
     */
    private suspend fun loadHotelInfo(confirmationCode: String): PropertyInfoModel? {
        val trips = tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips().filterTerminalValues().first()
        val trip = trips.value()?.getTripById(confirmationCode)
        return trip?.propertyCode?.let { propertyCode ->
            propertyRepository.getPropertyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first().value()
        }
    }
}

inline fun ChatConversationViewModel.observeChatPushes(
        scope: LifecycleCoroutineScope,
        crossinline chatPushReceived: (push: PushNotificationModel) -> Unit
) {
    scope.launchWhenResumed {
        chatNotifications.collect {
            chatPushReceived(it)
        }
    }
}
