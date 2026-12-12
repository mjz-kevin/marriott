package com.marriott.mrt.v10.core.repositories.chat

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.chat.ChatDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageModel
import com.marriott.mrt.v10.core.persistence.models.chat.MessageStatus
import com.marriott.mrt.v10.core.persistence.models.chat.SenderType
import com.marriott.mrt.v10.core.persistence.models.chat.filterAndAddMessage
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.isChatSupported
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.chat.builders_legacy.LegacyChatBuilder
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isToday
import com.marriott.mrt.v10.core.util.DateUtils.isYesterday
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default policies for [ChatRepository].
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyNoCache

/**
 * This observer should only be used when retrieving a single chat model.
 */
fun MRTModelState<ChatModel>.observeChat(): Flow<LoadingState<ChatModel>> =
        observe(expirePolicy, refreshPolicy)

@Singleton
class ChatRepository @Inject constructor(
        private val authManager: AuthManager,
        private val tripsDao: TripsDao,
        private val tripDetailsDao: TripDetailsDao,
        private val legacyChatBuilder: LegacyChatBuilder,
        private val chatBuilder: ChatBuilder,
        private val sendMessageBuilder: SendMessageBuilder,
        private val chatDao: ChatDao,
        private val mrtDateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val mrtModelStateManager: MRTModelStateManager,
        private val dttTripsRouter: DTTTripsRouter
) {

    //used for DAO Update Synchronization
    private val mutex = Mutex()

    companion object {
        const val CHAT_ONE_HOUR: Long = 60 * 1000 * 60 // 1 hour
        const val CHAT_7_DAYS: Long = CHAT_ONE_HOUR * 24 * 7
    }

    /**
     * Boolean that will be updated as messages become read and unread.
     * We obverse any active chat and as they become updated, we check to see if any of them
     * have a message that is newer than the last time the message was opened.
     */
    fun observeUnreadMessages(): Flow<Boolean> {
        return getAllActiveChat().map {
            //Find any chat conversation where the last read time is before the last message time
            it.firstOrNull { chatItem ->
                chatItem.messages.lastOrNull()?.timeStamp ?: 0 > chatItem.lastReadTime
            } != null
        }
    }

    /**
     * Returns a flow of all the active chats, filtering out chats associated with non-active stays
     * Combines the tripsDao and ChatDao so that we filter out chats that are not active. This returns
     * a Flow of the TripDetails so that we also are only showing trips that are still eligible to chat.
     * Based on Trip Status (Pre-Arrival, in stay, check out) the chat functionality may need to be removed.
     */
    fun getAllActiveChat(): Flow<List<ChatModel>> {
        return tripsDao.getTripsFlow(TripStatus.ACTIVE).combine(
                chatDao.getAllChats()
        ) { trips, chats ->
            //only return chats where the trips dao has the confirmation number as an active stay
            chats.filter { chatItem ->
                //while trips looks non null, it is nullable when the user signs out. Do not remove ?
                trips?.getTripById(chatItem.confirmationNumber) != null
            }
        }.flatMapLatest { chatModels ->
            tripDetailsDao.getTripDetails(
                    authManager.customerIdOrEmpty,
                    chatModels.map { it.confirmationNumber }
            )
                    .map { tripDetailList ->
                        chatModels.filter { chatItem ->
                            tripDetailList.any { tripItem ->
                                chatItem.confirmationNumber == tripItem.confirmationNumber && tripItem.isChatSupported()
                            }
                        }
                    }
        }
    }

    /**
     * Function to take care of setting the last read time for a Specific ChatModel
     */
    suspend fun setLastReadTimeToNow(confirmationNumber: String) =
            synchronizedUpdate(confirmationNumber) {
                copy(lastReadTime = System.currentTimeMillis())
            }

    /**
     * Instantiate a chat. This leverages the ModelState to pull in an existing ChatModel
     * for the provided confirmation number. If one is found, we will start observing it. If not,
     * a new one is created in the builder after a successful init call where a Case ID will be
     * retrieved.
     *
     * The caller should observe ModelState to receive incoming/outgoing message updates.
     */
    fun getChat(confirmationNumber: String): MRTModelState<ChatModel> =
            mrtModelStateManager.mrtModelState(
                    model = { chatDao.getChat(confirmationNumber) },
                    modelBuilder = {
                        dttTripsRouter.routeBuilder(
                                dttCall = {
                                    chatBuilder.buildChat(
                                            trip = getTripsModelFromStorage(confirmationNumber),
                                            confirmationNumber = confirmationNumber,
                                            shouldUpdateLastReadTime = true
                                    ) { it }
                                },
                                bauCall = {
                                    legacyChatBuilder.buildChat(confirmationNumber, true) { it }
                                },
                                confirmationNumber = confirmationNumber
                        )
                    },
                    persist = { chatDao.insert(it) },
                    cacheKey = "ChatModel $confirmationNumber"
            )

    /**
     *  Gets the trips model from local storage based off the confirmation number
     *
     *  @param confirmationNumber: confirmation number on the reservation
     *  @return The Trip associated with the reservation
     */
    private suspend fun getTripsModelFromStorage(confirmationNumber: String) =
            tripsDao.getTrips(TripStatus.ACTIVE)?.getTripById(confirmationNumber)

    /**
     * Receives a new chat message and attempts to send it. This is done using the WorkManager
     * so that its attempt can run while the app is not open without risk of being shut down.
     *
     * The message will be added to the DAO instantly and as the status of the send changes will be
     * updated in the DAO. Callers should be observing the initChat ModelState to ensure they are
     * receiving updates as to when the message is sent or fails to send.
     */
    suspend fun sendChatMessage(
            messageText: String,
            confirmationNumber: String
    ): LoadingState<MessageModel> {
        //load existing chat model for confirmationNumber (cannot and should never be null)
        val startingChatModel = chatDao.getChat(confirmationNumber).firstOrNull()
                ?: return LoadingState.Error()

        //check if this message already exists (could have failed and this is a retry)
        val failedChat = startingChatModel.messages.firstOrNull {
            it.sfMessageId == null &&
                    it.message == messageText
        }

        val messageToSend = if (failedChat != null) {
            failedChat.copy(
                    messageStatus = MessageStatus.PendingSend,
                    timeStamp = System.currentTimeMillis()
            )
        } else {
            MessageModel(
                    messageStatus = MessageStatus.PendingSend,
                    senderType = SenderType.Guest,
                    timeStamp = System.currentTimeMillis(),
                    message = messageText
            )
        }

        synchronizedUpdate(confirmationNumber) {
            //Save the message that is in pending send state.
            copy(
                    lastReadTime = System.currentTimeMillis(),
                    messages = messages.filterAndAddMessage(messageToSend)
            )
        }

        //try to send message
        val messageResult = sendMessageBuilder.sendMessage(messageToSend, startingChatModel.feedId)

        //regardless of the success/failure we will store the message status so that it can be attempted again later
        synchronizedUpdate(confirmationNumber) {
            copy(
                    lastReadTime = System.currentTimeMillis(),
                    messages = messages.filterAndAddMessage(messageResult)
            )
        }

        //Let WM know if the worker was successful or not or if it should be retried (if eligible)
        return if (messageResult.messageStatus == MessageStatus.Sent) {
            LoadingState.Success(messageResult)
        } else {
            LoadingState.Error()
        }
    }

    /**
     * Send a request to receive any new messages for the provided id. New messages that are received
     * will be posted to the ChatModel DAO. Callers should observe the initChat to ensure they are
     * receiving updates.
     */
    suspend fun checkForNewMessages(confirmationNumber: String): LoadingState<ChatModel> {
        //Build out our ChatModel and receive all the latest messages
        val chatDownloadResponse = dttTripsRouter.routeBuilder(
                dttCall = {
                    chatBuilder.buildChat(
                            trip = getTripsModelFromStorage(confirmationNumber),
                            confirmationNumber = confirmationNumber,
                            shouldUpdateLastReadTime = false
                    ) {
                        chatDao.getChat(confirmationNumber).firstOrNull()
                    }
                },
                bauCall = {
                    legacyChatBuilder.buildChat(confirmationNumber) {
                        chatDao.getChat(confirmationNumber).firstOrNull()
                    }
                },
                confirmationNumber = confirmationNumber
        )

        if (chatDownloadResponse is Either.Success) {
            //save our updated chat model
            chatDao.update(chatDownloadResponse.value)
        }
        return chatDownloadResponse.mapToLoadingState()
    }

    /**
     * Utility to return the display time based on the timestamp
     */
    fun getMessageDisplayTime(timeStamp: Long): String? {
        val messageDate = Date().apply { time = timeStamp }

        return when {
            messageDate.isToday() -> {
                //show simple time stamp with today "Today 10:00 AM"
                val dateString = mrtDateResolver.dateToString(
                        messageDate,
                        getTimeByMode(
                                R.string.TIME_HOURS_MINUTES_AND_TIME_MODE,
                                R.string.TIME_24H_FORMAT_HOURS_AND_MINUTES
                        )
                )

                mrtContentResolver.getString(R.string.STAY_TODAY_TITLE, dateString.orEmpty())
            }

            messageDate.isYesterday() -> {
                //show yesterday and time stamp "Yesterday 10:00 AM"
                val dateString = mrtDateResolver.dateToString(
                        messageDate,
                        getTimeByMode(
                                R.string.TIME_HOURS_MINUTES_AND_TIME_MODE,
                                R.string.TIME_24H_FORMAT_HOURS_AND_MINUTES
                        )
                )

                mrtContentResolver.getString(R.string.CHAT_YESTERDAY) + " ${dateString.orEmpty()}"
            }

            System.currentTimeMillis() - messageDate.time < CHAT_7_DAYS -> {
                //show Day and Time Stamp "Monday 10:00 AM"
                mrtDateResolver.dateToString(
                        messageDate,
                        getTimeByMode(
                                R.string.DATE_DAY_WEEK_TIME_HOURS_MINUTES_A,
                                R.string.DATE_DAY_WEEK_TIME_HOURS_MINUTES
                        )
                )
            }

            else -> {
                //show just date and time "10/15/22 10:00 AM"
                mrtDateResolver.dateToString(
                        messageDate,
                        getTimeByMode(
                                R.string.DATE_CAL_TIME_HOURS_MINUTES_A,
                                R.string.DATE_CAL_TIME_HOURS_MINUTES
                        )
                )
            }
        }
    }

    fun getConversationDisplayTime(timeStamp: Long): String? {
        val messageDate = Date().apply { time = timeStamp }

        return when {
            messageDate.isToday() -> {
                //show simple time stamp "10:00 AM"
                mrtDateResolver.dateToString(
                        messageDate,
                        getTimeByMode(
                                R.string.TIME_HOURS_MINUTES_AND_TIME_MODE,
                                R.string.TIME_24H_FORMAT_HOURS_AND_MINUTES
                        )
                )
            }

            messageDate.isYesterday() -> {
                //show "Yesterday"
                mrtContentResolver.getString(R.string.CHAT_YESTERDAY)
            }

            System.currentTimeMillis() - messageDate.time < CHAT_7_DAYS -> {
                //show Day of week "Monday"
                DateUtils.getDayOfWeekText(messageDate)
            }

            else -> {
                //show just date "10/15/22"
                mrtDateResolver.dateToString(
                        messageDate,
                        R.string.MONTH_DATE_YEAR_SHORT
                )
            }
        }
    }

    /**
     * This function returns the @StringRes for 12 or 24 hour modes.
     */
    private fun getTimeByMode(twelveHourString: Int, twentyFourHourString: Int): Int {
        return if (mrtDateResolver.isDeviceSettings24Hours()) {
            twentyFourHourString
        } else {
            twelveHourString
        }
    }

    /**
     * function that we will use whenever we want to update the dao with the latest information (outside of
     * the model state use). This will ensure that if the user happens to be moving faster than
     * our calls or some weird state happens that messages don't get lost or stored in wrong state.
     */
    private suspend fun synchronizedUpdate(
            confirmationNumber: String,
            newChatBuilder: suspend ChatModel.() -> ChatModel?
    ) = mutex.withLock {
        chatDao.getChat(confirmationNumber).firstOrNull()?.let {
            val newModel = newChatBuilder.invoke(it)?.copyModelInfo(it)
            newModel?.run { chatDao.update(newModel) }
        }
    }
}

/**
 * Function that takes a String for the Created TimeStamp from the back end
 * and converts it to a Long value
 */
fun String.getCreatedTimeLong(dateResolver: MRTDateResolver): Long {
    return dateResolver.getDateFormatter(R.string.DATE_TIME_WITH_MILLIS).apply {
        timeZone = com.marriott.mrt.core.util.DeviceUtils.getGMTTimeZone()
    }.parse(this)?.time ?: 0L
}
