package com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model

sealed class ChatConversationEvent {
    object BackPressed : ChatConversationEvent()
    data class NavigateToChat(val confirmationNumber: String) : ChatConversationEvent()
}
