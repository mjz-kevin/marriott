package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model

import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ChatScreen.PROPERTY_TIMER_CHAT_CREATE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ChatScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.push_notification.push_handling.handleNotification
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository.Companion.CHAT_ONE_HOUR
import com.marriott.mrt.v10.core.repositories.chat.observeChat
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatMessageViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val mrtDateResolver: MRTDateResolver,
        private val chatRepository: ChatRepository,
        private val contentResolver: MRTContentResolver,
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val workManager: WorkManager,
        private val chatAnalytics: ChatAnalytics,
        private val brandInfo: BrandInfo,
        pushNotificationRepository: PushNotificationRepository
) : MarriottBaseViewModel<ChatMessageState, ChatMessageEvent>(chatAnalytics) {

    companion object {
        const val CHAT_COLLECTION_REPEAT: Long = 30 * 1000 //30 seconds
    }

    private var confirmationCode: String? = null
    private var chatCollectionJob: Job? = null
    private var isChatLoadedFirstTime: Boolean = true

    val chatNotifications =
            pushNotificationRepository.onPushNotificationEvent(NotificationTypes.ChatNotification)

    override fun buildInitialState() = ChatMessageState()

    /**
     * Called by UI when messaged failed and user tapped to retry
     */
    fun onRetryTapped(message: String) {
        viewModelScope.launch {
            chatRepository.sendChatMessage(message, confirmationCode!!)
        }
    }

    /**
     * Fire Back Pressed Event
     */
    fun onBackClicked() {
        sendEvent(ChatMessageEvent.BackPressed)
    }

    /**
     * Called by the fragment when it receives notification of a new Push for Chat
     */
    fun chatPushReceived(push: PushNotificationModel) {
        //if push is for this message, use it. Otherwise, start ChatWorker where a push would be shown.
        push.confirmationNumber?.let {
            if (it == confirmationCode) {
                viewModelScope.launch { chatRepository.checkForNewMessages(it) }
            } else {
                workManager.handleNotification(push)
            }
        }
    }

    fun onMessageClicked(item: ChatItem) {
        when (item) {
            is ChatItem.ChatReceivedItem -> updateState {
                copy(
                        chatItems = currentState.chatItems?.replace(
                                item, item.copy(displayTime = !item.displayTime)
                        )
                )
            }

            is ChatItem.ChatSentItem -> if (item.isError) {
                onRetryTapped(item.message)
            } else {
                updateState {
                    copy(
                            chatItems = currentState.chatItems?.replace(
                                    item, item.copy(displayTime = !item.displayTime)
                            )
                    )
                }
            }
        }
    }

    fun updateMessage(message: String) {
        updateState { copy(message = message) }
    }

    /**
     * function to be used by IME Listener or Button. Will attempt to send a message if the message
     * is not null or empty
     *
     * Boolean indicates whether the message was attempted. True is so, false otherwise.
     */
    fun sendMessage() {
        val trimmedMessage = currentState.message.trim()
        if (trimmedMessage.isNotEmpty() && confirmationCode != null) {
            //if first message sent, record event.
            if (currentState.chatItems.isNullOrEmpty()) {
                chatAnalytics.trackChatStarted()
            }

            viewModelScope.launch {
                chatRepository.sendChatMessage(trimmedMessage, confirmationCode!!)
            }
            updateState { currentState.copy(message = "") }
        }
    }

    /**
     * function called by Chat Fragment to start the chat.
     * If this function has already been called for this confirmation code
     * it is ignored.
     */
    fun startChatSessionForTrip(confirmationCode: String) {
        if (this.confirmationCode != null) {
            return
        }
        this.confirmationCode = confirmationCode
        viewModelScope.launch {
            CrashReporter.startTransaction(
                    tag = TRANSACTION,
                    shouldRestart = false
            )
            CrashReporter.startTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_CHAT_CREATE)
            loadHotelName(confirmationCode)
            startObservingChatMessages(confirmationCode)
        }
    }

    private suspend fun startObservingChatMessages(confirmationCode: String) {
        chatRepository.getChat(confirmationCode)
                .observeChat()
                .filterTerminalValues()
                .distinctUntilChanged { old, new ->
                    //only listen to first success and any new messages coming in
                    old.isSuccess == new.isSuccess &&
                            old.value()?.messages?.lastOrNull() == new.value()?.messages?.lastOrNull()
                }
                .collect {
                    when (it) {
                        is LoadingState.Error -> it.getApiError()?.message?.let {
                            if (isChatLoadedFirstTime) { //This condition is executed only one time when user lands on screen
                                CrashReporter.logFailureBreadCrumb(
                                        currentClass = ChatMessageViewModel::class.java,
                                        methodName = "startObservingChatMessages",
                                        errorMessage = "ConfirmationNumber: $confirmationCode API Error: $it"
                                )
                                CrashReporter.failTransaction(
                                        TRANSACTION,
                                        it,
                                        mapOf(
                                                "propertyName" to currentState.propertyName.orEmpty()
                                        )
                                )
                                // TODO: we should not send Transaction's for every incoming/outgoing messages.
                                isChatLoadedFirstTime = false
                            }
                            sendEvent(
                                    ChatMessageEvent.DisplayErrorMessage(
                                            contentResolver.getString(
                                                    R.string.OOPS_SOMETHING_WENT_WRONG
                                            )
                                    )
                            )
                        }

                        else -> it.value()?.let { chatModel ->
                            //success
                            displayChatMessages(chatModel.messages)
                            chatRepository.setLastReadTimeToNow(confirmationCode)
                            startAsyncChatCollection(confirmationCode)
                            if (isChatLoadedFirstTime) { //This condition is executed only one time when user lands on screen
                                CrashReporter.endTransactionTimerProperty(
                                        TRANSACTION, PROPERTY_TIMER_CHAT_CREATE
                                )
                                CrashReporter.endTransaction(tag = TRANSACTION)
                                // TODO: we should not send Transaction's for every incoming/outgoing messages.
                                isChatLoadedFirstTime = false
                            }
                        }
                    }

                }
    }

    private fun startAsyncChatCollection(confirmationCode: String) {
        if (chatCollectionJob == null) {
            chatCollectionJob = viewModelScope.launch {
                while (this.isActive) {
                    delay(CHAT_COLLECTION_REPEAT)
                    confirmationCode.let { chatRepository.checkForNewMessages(it) }
                }
            }
        }
    }

    /**
     * Function to load the hotel information as a suspend - needed for all chat UI
     */
    private suspend fun loadHotelName(confirmationCode: String) {
        val trips = tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                .filterTerminalValues().first()
        val trip = trips.value()?.getTripById(confirmationCode)
        trip?.propertyCode?.let { propertyCode ->
            val propertyInfo = propertyRepository.getPropertyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
            val propertyName = propertyInfo.value()?.propertyName
            val brandCode = propertyInfo.value()?.brandCode

            val stayDates = mrtDateResolver.stayDateFormatter(
                    trip.startDate,
                    trip.endDate
            )

            updateState {
                copy(
                        propertyName = propertyName,
                        chatSubtitle = stayDates,
                        chatBrandCode = brandCode,
                        brandLogo = brandInfo.getBrandLogo(
                                brandCode,
                                propertyCode,
                                propertyInfo.value()?.hasUniqueLogo.getOrFalse()
                        )
                )
            }
        }
    }

    private fun displayChatMessages(messages: List<MessageModel>) {
        val newList = messages.asReversed().toChatItems()
        val currentChatList = currentState.chatItems//.filterIsInstance(ChatBaseItem::class.java)
        var messageToAnnounce: String? = null
        if (!currentChatList.isNullOrEmpty() && newList.size > currentChatList.size) {
            //new message. Lets check if its from associate or not.
            (newList.first() as? ChatItem.ChatReceivedItem)?.let {
                //newest item is from associate, announce.
                messageToAnnounce = it.message
            }

        }
        //set the new list to the UI
        updateState {
            copy(chatItems = newList)
        }

        //if we have a message to announce, be sure to read it out to the user.
        messageToAnnounce?.let {
            sendEvent(ChatMessageEvent.AnnounceNewMessage(it))
        }
    }

    /**
     * This logic is what takes care of updating the status that is displayed as well as whether
     * we would like the time of the message to be displayed or not. These items are intentionally
     * kept out of the constructor as to ensure that our RecyclerView doesn't draw new UI for them.
     */
    private fun List<MessageModel>.toChatItems(): List<ChatItem> {
        var lastTimeShown = -1
        val lastSentIndex = this.indexOfFirst { it.messageStatus == MessageStatus.Sent }
        return this.mapIndexed { index, messageModel ->

            val currentTime = System.currentTimeMillis()
            //Update the Status Messages that we are displaying to the user
            var statusMessage: String? = null
            var isError = false
            if (lastSentIndex == index) {
                //set status to success
                statusMessage = mrtContentResolver.getString(R.string.CHAT_DELIVERED_TEXT)
                isError = false
            }

            if (messageModel.messageStatus == MessageStatus.ErrorSend) {
                //set status and boolean to error
                statusMessage = mrtContentResolver.getString(R.string.CHAT_ERROR_TEXT)
                isError = true
            }

            /*
            Update whether we want to request the time to be shown by default.
            Rules are a bit difficult:
            1. First message sent/received, always show time.
            2. Starting from newest message, check to see if its been more than 1 hour.
            If so, request the time to be shown. Keep checking messages until we find one where
            at least one hour has passed. Once we find it, that message is our new starting point
            and the next time we request the time to be shown it has to be 1 hour from that time.
             */
            val showTime = if (index == 0) {
                //the last message sent/received
                currentTime - messageModel.timeStamp > CHAT_ONE_HOUR
            } else if (index == this.size - 1) {
                //first message sent/received, always show time
                true
            } else {
                //there has been at least 1 hour between this message and the previous message we are requesting to show time
                if (lastTimeShown == -1) {
                    currentTime - messageModel.timeStamp > CHAT_ONE_HOUR
                } else {
                    val previousMessage = this[lastTimeShown]
                    previousMessage.timeStamp - messageModel.timeStamp > CHAT_ONE_HOUR
                }
            }

            if (showTime) {
                lastTimeShown = index
            }

            if (messageModel.messageStatus == MessageStatus.Received) {
                ChatItem.ChatReceivedItem(
                        message = messageModel.message,
                        timeText = chatRepository.getMessageDisplayTime(messageModel.timeStamp)
                                .orEmpty(),
                        displayTime = showTime
                )
            } else {
                ChatItem.ChatSentItem(
                        message = messageModel.message,
                        timeText = chatRepository.getMessageDisplayTime(messageModel.timeStamp)
                                .orEmpty(),
                        brandCode = currentState.chatBrandCode,
                        statusMessage = statusMessage,
                        isError = isError,
                        displayTime = showTime
                )
            }
        }
    }
}

inline fun ChatMessageViewModel.observeChatPushes(
        scope: LifecycleCoroutineScope,
        crossinline chatPushReceived: (push: PushNotificationModel) -> Unit
) {
    scope.launchWhenResumed {
        chatNotifications.collect {
            chatPushReceived(it)
        }
    }
}
