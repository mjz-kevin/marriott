package com.marriott.mrt.v10.core.networking.salesforce

import com.google.gson.annotations.SerializedName

/**
 * Salesforce Request Classes
 */

internal data class SalesforceRequestBodyParams(@SerializedName("body") private val segment: SFMessageSegment)

internal data class SFMessageSegment(@SerializedName("messageSegments") val segmentList: List<ChatMessage>)

internal data class ChatMessage(@SerializedName("type") val type: String?, @SerializedName("text") val text: String?)
