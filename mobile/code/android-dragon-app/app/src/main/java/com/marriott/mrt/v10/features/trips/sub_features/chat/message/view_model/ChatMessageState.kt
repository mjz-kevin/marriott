package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model

data class ChatMessageState(
        val chatSubtitle: String? = null,
        val chatBrandCode: String? = null,
        val brandLogo: Int? = null,
        val chatItems: List<ChatItem>? = null,
        val propertyName: String? = null,
        val message: String = ""
)

sealed class ChatItem {
    data class ChatSentItem(
            val message: String,
            val timeText: String,
            val brandCode: String?,
            val statusMessage: String? = null,
            val isError: Boolean = false,
            val displayTime: Boolean = false
    ) : ChatItem()
    data class ChatReceivedItem(
            val message: String,
            val timeText: String,
            val displayTime: Boolean = false
    ) : ChatItem()
}