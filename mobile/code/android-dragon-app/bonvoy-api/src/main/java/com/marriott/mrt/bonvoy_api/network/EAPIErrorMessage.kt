package com.marriott.mrt.bonvoy_api.network

import com.google.gson.annotations.SerializedName

/**
 * Holds an error coming from a network API, such as the EAPIs.
 */

data class EAPIErrorMessage(@SerializedName("messages") val messages: List<MessageType>)

data class MessageType(
        @SerializedName("type") val type: String,
        @SerializedName("code") val code: String,
        @SerializedName("field") val field: String,
        @SerializedName("message") val message: String
)
