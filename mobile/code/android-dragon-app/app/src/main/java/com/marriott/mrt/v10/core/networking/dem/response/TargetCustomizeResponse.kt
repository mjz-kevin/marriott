package com.marriott.mrt.v10.core.networking.dem.response

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * This class is the representation of the Target Customize source content response
 */
data class TargetCustomizeResponse(
        @SerializedName("lineupItems") val lineUpItems: List<LineUpItems>? = null,
        @SerializedName("analyticsCategory") val analyticsCategory: String? = null
) {
    /**
     * Used to hold the target response lineup items
     * @param layoutHint Contains the identifier for a content lane. Used to determine the order of each lane.
     * @param laneTitle Contains the lane text title used in flexible lineups
     */
    data class LineUpItems(
            @SerializedName("source") val source: List<String>,
            @SerializedName("sourceIdentifier") val sourceIdentifier: String?,
            // sourceSubIdentifier contains the cobrand mbox identifier for looking up the right cobrand content
            @SerializedName("sourceSubIdentifier") val sourceSubIdentifier: String?,
            @SerializedName("sourceParameters") val sourceParameters: Map<String?, Any?>?,
            @SerializedName("sourceContent") val sourceContent: JsonElement?,
            @SerializedName("layoutHint") val layoutHint: String?,
            @SerializedName("title") val laneTitle: String?,
    )
}

data class TermsAndConditions(
        @SerializedName("headline") val headline: String?,
        @SerializedName("destination") val destination: String?
)

data class CallToAction(
        @SerializedName("copy") val copy: String?,
        @SerializedName("destination") val destination: String?,
        @SerializedName("tracking") val tracking: TargetTracking
)

data class TargetTracking(
        @SerializedName("analyticsName") val analyticsName: String?,
        @SerializedName("analyticsCategory") val analyticsCategory: String?,
        @SerializedName("metaTags") val metaTags: String?
)
