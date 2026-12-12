package com.marriott.mrt.v10.core.persistence.models.chat

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Chat Model used to track chats started by a user for a stay or service request
 */
@Entity
data class ChatModel(
        @PrimaryKey val confirmationNumber: String, //primary key and unique for our chats.
        val caseId: String, //comes back during the init of the chat.
        val feedId: String = TEMP_FEED_ID, //comes back with get of new messages, temp is placeholder and never actually sent to back end
        val lastReadTime: Long = 0L, //last time user has opened this chat on this device
        val messages: List<MessageModel> = emptyList(),
) : BaseModel(currentModelVersion = 1) {
    companion object {
        const val TEMP_FEED_ID = "TEMP_FEED_ID"
    }
}

data class MessageModel(
        val sfMessageId: String? = null, //from salesforce
        val messageStatus: MessageStatus,
        val senderType: SenderType,
        val timeStamp: Long,
        val message: String
)

enum class MessageStatus(status: String) {
    Received("received"),
    Sent("sent"),
    PendingSend("pending_send"),
    ErrorSend("error_send")
}

enum class SenderType(type: String) {
    Guest("guest"),
    Associate("associate"),
    Automated("automated")
}

/**
 * Returns the timestamp of the last successfully sent/received messaged. OL if none.
 */
fun ChatModel.maxCreationTime(): Long {
    return this.messages.lastOrNull {
        it.messageStatus != MessageStatus.PendingSend &&
                it.messageStatus != MessageStatus.ErrorSend
    }?.timeStamp.getOrDefault()
}

/**
 * Utility that ensures that our chats are kept clean of duplicates. This is handy since we have
 * messages being sent that could be in a bunch of various states. To ensure that a message doesn't
 * appear to have been sent twice, we use this to clean up our chat history.
 */
fun List<MessageModel>.filterAndAddMessage(newMessage: MessageModel): MutableList<MessageModel> {
    return mutableListOf<MessageModel>().apply {
        addAll(
                this@filterAndAddMessage.filter { oldMessage ->
                    if (oldMessage.sfMessageId == newMessage.sfMessageId && newMessage.sfMessageId != null) {
                        //ids are the same AND they are both not null, same message don't accept
                        false
                    } else {
                        /*old id is null meaning its not a successful send yet AND the messages are the same.
                        Same message, probably a retry or a race condition from the check for new messages
                        just got successfully sent, don't accept old
                         */
                        !(oldMessage.sfMessageId == null && newMessage.message == oldMessage.message)
                    }
                }
        )
        add(newMessage)
    }
}
