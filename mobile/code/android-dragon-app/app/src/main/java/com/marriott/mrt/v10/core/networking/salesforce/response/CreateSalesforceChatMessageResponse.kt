package com.marriott.mrt.v10.core.networking.salesforce.response

import com.google.gson.annotations.SerializedName

data class CreateSalesforceChatMessageResponse(
        @SerializedName("body") val chatBody: ChatBody? = null,
        @SerializedName("capabilities") val capabilities: Capabilities? = null,
        @SerializedName("clientInfo") val clientInfo: ClientInfo? = null,
        @SerializedName("createdDate") val createdDate: String? = null,
        @SerializedName("feedElement") val feedElement: FeedElement? = null,
        @SerializedName("id") val id: String? = null,
        @SerializedName("isDeleteRestricted") val deleteRestricted: Boolean? = null,
        @SerializedName("likes") val likes: Likes? = null,
        @SerializedName("parent") val parent: ChatParent? = null,
        @SerializedName("relativeCreatedDate") val relativeCreatedDate: String? = null,
        @SerializedName("type") val type: String? = null,
        @SerializedName("user") val user: ChatUser? = null
)

data class ChatBody(
        @SerializedName("isRichText") val richText: Boolean? = null,
        @SerializedName("messageSegments") val messageSegments: List<ChatMessageSegment>? = null,
        @SerializedName("text") val text: String? = null
)

data class ChatMessageSegment(
        @SerializedName("type") val type: String? = null,
        @SerializedName("text") val text: String? = null
)

data class Capabilities(@SerializedName("edit") val edit: CapabilityEdit? = null)

data class CapabilityEdit(
        @SerializedName("isEditableByMeUrl") val isEditableByMeUrl: String? = null,
        @SerializedName("isEditRestricted") val editRestricted: Boolean? = null,
        @SerializedName("latestRevision") val latestRevision: Int? = null
)

data class ClientInfo(
        @SerializedName("applicationName") val applicationName: String? = null,
        @SerializedName("applicationUrl") val applicationUrl: String? = null
)

data class FeedElement(
        @SerializedName("id") val id: String? = null,
        @SerializedName("url") val url: String? = null
)

data class Likes(
        @SerializedName("currentPageUrl") val currentPageUrl: String? = null,
        @SerializedName("total") val total: Int? = null
)

data class ChatParent(
        @SerializedName("id") val id: String? = null,
        @SerializedName("url") val url: String? = null
)

data class ChatUser(
        @SerializedName("additionalLabel") val additionalLabel: String? = null,
        @SerializedName("communityNickname") val communityNickname: String? = null,
        @SerializedName("displayName") val displayName: String? = null,
        @SerializedName("firstName") val firstName: String? = null,
        @SerializedName("id") val id: String? = null,
        @SerializedName("isActive") val active: Boolean? = null,
        @SerializedName("isInThisCommunity") val inThisCommunity: Boolean? = null,
        @SerializedName("lastName") val lastName: String? = null,
        @SerializedName("motif") val motif: Motif? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("photo") val photo: Photo? = null,
        @SerializedName("type") val type: String? = null,
        @SerializedName("url") val url: String? = null,
        @SerializedName("userType") val userType: String? = null
)

data class Motif(
        @SerializedName("color") val color: String? = null,
        @SerializedName("largeIconUrl") val largeIconUrl: String? = null,
        @SerializedName("mediumIconUrl") val mediumIconUrl: String? = null,
        @SerializedName("smallIconUrl") val smallIconUrl: String? = null,
        @SerializedName("svgIconUrl") val svgIconUrl: String? = null
)

data class Photo(
        @SerializedName("fullEmailPhotoUrl") val fullEmailPhotoUrl: String? = null,
        @SerializedName("largePhotoUrl") val largePhotoUrl: String? = null,
        @SerializedName("smallPhotoUrl") val smallPhotoUrl: String? = null,
        @SerializedName("standardEmailPhotoUrl") val standardEmailPhotoUrl: String? = null,
        @SerializedName("url") val url: String? = null
)
