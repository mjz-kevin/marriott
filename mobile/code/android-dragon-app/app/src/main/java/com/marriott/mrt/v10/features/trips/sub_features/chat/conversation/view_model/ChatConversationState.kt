package com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model

import androidx.annotation.DrawableRes

data class ChatConversationState(
        val conversationItems: List<ChatConversationItem>? = null
)

data class ChatConversationItem(
        val isUnread: Boolean = false,
        val title: String,
        val message: String,
        val contentDescription: String,
        val timeText: String?,
        val brandCode: String,
        @DrawableRes val brandLogo: Int,
        val confirmationNumber: String
)