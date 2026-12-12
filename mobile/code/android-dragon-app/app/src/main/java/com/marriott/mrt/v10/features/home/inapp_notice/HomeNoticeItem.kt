package com.marriott.mrt.v10.features.home.inapp_notice

import com.google.gson.annotations.SerializedName

/**
 * Refer to jira ticket: CNAPP-3042
 */
data class HomeNoticeItem(
    @SerializedName("title") val title: String?,
    @SerializedName("emergencyLevel") val emergencyLevel: String?,
    @SerializedName("content") val content: String?,
    @SerializedName("ctaCopy") val ctaCopy: String?,
    @SerializedName("ctaDestination") val ctaDestination: String?,
)

enum class HomeNoticeEmergencyLevel(val level: String) {
    URGENT("Urgent"),
    NORMAL("Normal")
}
