package com.marriott.mrt.v10.core.networking.dem.response

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDynamicMboxContentV2Query

/**
 * This class is the Kotlin representation of the Target response
 */
data class TargetResponse(
        @SerializedName("lineupItems") val lineUpItems: List<LineUpItems>? = null,
        @SerializedName("analyticsCategory") val analyticsCategory: String? = null
)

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
        @SerializedName("sourceContent") val sourceContent: List<SourceContent>? = listOf(),
        @SerializedName("layoutHint") val layoutHint: String?,
        @SerializedName("title") val laneTitle: String?,
        val customizeSourceContent: JsonElement? = null
)

/**
 * Used to hold the bullet items for the benefits spotlight
 */
data class BulletItems(
        @SerializedName("index") val index: String? = null,
        @SerializedName("iconname") val iconName: String? = null,
        @SerializedName("description") val description: String? = null
)

/**
 * @param metaTags is sometimes a String and other times, an Array
 * @param layoutHint is used to determine which home look layout to load, can be a single item or a
 * comma separated list (in which case the first known hint is used)
 */
data class SourceContent(
        @SerializedName("imageURL") val imageURL: String? = null,
        @SerializedName("headlineText") val headlineText: String? = null,
        @SerializedName("marriottURL") val marriottURL: String? = null,
        @SerializedName("destinationURL") val destinationURL: String? = null,
        @SerializedName("brandCode") val brandCode: String? = null,
        @SerializedName("bodyText") val bodyText: String? = null,
        @SerializedName("analyticsName") val analyticsName: String? = null,
        @SerializedName("metaTags") val metaTags: Any? = null,
        @SerializedName("headlineTextKey") val headlineTextKey: String? = null,
        @SerializedName("offerExpirationDate") val offerExpirationDate: String? = null,
        @SerializedName("callToActionText") val callToActionText: String? = null,
        @SerializedName("category") val category: String? = "",
        @SerializedName("creditAmount") val creditAmount: Int? = null,
        @SerializedName("termsAndConditionsText") val termsAndConditionsText: String? = null,
        @SerializedName("mathDescriptionText") val mathDescriptionText: String? = null,
        @SerializedName("mathTotalDescriptionText") val mathTotalDescriptionText: String? = null,
        /**
         * DCA supports multi-type Math Ads and nonDCA content needs to support this as well.
         * mathType field is used in DCA and it identifies the type of Math Ad.
         * balanceDescriptionText is equivalent to DCA mathLabel1 and is the string label
         * for the current balance in the Math Ad.
         */
        @SerializedName("mathType") val mathType: String? = null,
        @SerializedName("balanceDescriptionText") val balanceDescriptionText: String? = null,
        @SerializedName("isPrequalOffer") val isPrequalOffer: Boolean? = null,
        @SerializedName("layoutHint") val layoutHint: String? = null,
        @SerializedName("callToActionText2") val callToActionText2: String? = null,
        @SerializedName("destinationURL2") val destinationURL2: String? = null,
        @SerializedName("analyticsCategory") val analyticsCategory: String? = null,
        @SerializedName("offerTag") val offerTag: String? = null,
        @SerializedName("callToActionImageName") val callToActionImageName: String? = null,
        @SerializedName("callToActionImageName2") val callToActionImageName2: String? = null,
        @SerializedName("imageAltTag") val imageAltTag: String? = null,
        @SerializedName("isLoyaltyOffer") val isLoyaltyOffer: Boolean? = null,
        @SerializedName("videoURL") val videoUrl: String? = null,
        @SerializedName("videoID") val videoId: String? = null,
        @SerializedName("autoplay") val autoplay: Boolean? = null,
        @SerializedName("offerIcon") val offerIcon: String? = null,
        @SerializedName("showBadgeIcon") val showBadgeIcon: Boolean? = null,
        @SerializedName("showOfferTag") val showOfferTag: Boolean? = null,
        @SerializedName("sectionHeaderText") val sectionHeaderText: String? = null,
        @SerializedName("sectionFooterText") val sectionFooterText: String? = null,
        @SerializedName("bullets") val bullets: List<BulletItems>? = null,
        @SerializedName("trackingContentPosition") val trackingContentPosition: String? = null,
        @SerializedName("thirdPartyAds") val thirdPartyAds: Boolean? = null,
        @SerializedName("bonvoyLogo") val bonvoyLogo: Boolean = false,
        @SerializedName("logoURL") val logoUrl: String? = null,
        @SerializedName("darkModeLogo") val darkLogoUrl: String? = null,
        val uxlContent: AndroidDynamicMboxContentV2Query.Mbox? = null,
)

fun TargetResponse.isResponseEmpty() = lineUpItems.isLineUpItemsEmpty()

private fun List<LineUpItems>?.isLineUpItemsEmpty() = if (isNullOrEmpty()) {
    true
} else {
    none {
        it.sourceContent.isSourceContentEmpty()
    }
}

private fun List<SourceContent>?.isSourceContentEmpty() = when {
    isNullOrEmpty() -> {
        true
    }

    else -> {
        none {
            it.isEmpty()
        }
    }
}

fun SourceContent.isEmpty() = imageURL.isNullOrEmpty() && destinationURL.isNullOrEmpty()
