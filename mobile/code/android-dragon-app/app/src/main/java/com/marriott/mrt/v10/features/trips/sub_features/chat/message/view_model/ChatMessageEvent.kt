package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model

sealed class ChatMessageEvent {
    data object BackPressed : ChatMessageEvent()
    data class DisplayErrorMessage(val errorMessage: String) : ChatMessageEvent()
    data class AnnounceNewMessage(val message: String) : ChatMessageEvent()
}
