package com.marriott.mrt.v10.core.networking.salesforce.response

import com.google.gson.annotations.SerializedName

data class SalesforceChatMessagesResponse(
        @SerializedName("guestId") val guestId: String? = null,
        @SerializedName("feedId") val feedId: String? = null,
        @SerializedName("comments") val comments: Comments? = null
)

data class Comments(@SerializedName("records") val records: List<ChatRecord>? = emptyList())

data class ChatRecord(
        @SerializedName("text") val text: String? = null,
        @SerializedName("createdDate") val createdDate: String? = null,
        @SerializedName("id") val id: String? = null,
        @SerializedName("user") val user: User? = null,
        @SerializedName("IsRichText") val isRichText: Boolean? = null
)

data class User(
        @SerializedName("displayName") val displayName: String? = null,
        @SerializedName("id") val id: String? = null
)
