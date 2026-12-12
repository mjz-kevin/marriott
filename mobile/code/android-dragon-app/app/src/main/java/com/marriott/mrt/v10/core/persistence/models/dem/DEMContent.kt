package com.marriott.mrt.v10.core.persistence.models.dem

import com.marriott.mrt.v10.core.networking.dem.response.BulletItems
import com.marriott.mrt.v10.core.util.DeviceUtils

data class DEMContent(
        val adobeTargetKey: String = "",
        val imageUrl: String = "",
        val headLineText: String = "",
        val bodyText: String = "",
        val callToActionText: String = "",
        val callToActionText2: String = "",
        val callToActionSwapped: Boolean = false,
        val baseUrl: String = "",
        val category: String = "",
        val destinationUrl: String = "",
        val destinationUrl2: String = "",
        val analyticsName: String = "",
        val metaTag: String = "",
        val brandCode: String = "",
        val expirationDate: Long? = null,
        val creditAmount: Int? = null,
        val termsAndConditionsText: String = "",
        val mathDescriptionText: String = "",
        val mathTotalDescriptionText: String = "",
        val isPrequalOffer: Boolean = false,
        val layoutHint: String = "",
        val offerTag: String? = null,
        val callToActionImageName: String = "",
        val callToActionImageName2: String = "",
        val imageAltTag: String = "",
        val isLoyaltyOffer: Boolean = false,
        val videoUrl: String = "",
        val videoId: String = "",
        val shouldAutoplay: Boolean = false,
        /**
         * If [isBrowserAuthRequired] field is set to true, additional APIs need to be invoked
         * to authenticate user before user is directed to a webview
         */
        val isBrowserAuthRequired: Boolean = false,
        val offerIcon: String = "",
        val showBadgeIcon: Boolean = false,
        val showOfferTag: Boolean = false,
        val sectionHeaderText: String = "",
        val sectionFooterText: String = "",
        val bullets: List<BulletItems>? = null,
        val mathType: String = "",
        val balanceDescriptionText: String = "",
        /**
         * For placements that are coming from UXL, this content will be created and should be used by those placements in the UI.
         */
        val trackingContentPosition: String? = null,
        val uxlContent: DEMUXLContent? = null,
        val thirdPartyAds: Boolean = false,
        val bonvoyLogo: Boolean = false,
        val logoUrl: String = "",
        val darkLogoUrl: String = ""
) {
    /**
     * Utility to get the header long and default to headLineText text if not found.
     */
    fun getHeaderLong(): String = uxlContent?.headerLong ?: headLineText

    /**
     * Utility to get the header medium and default to headLineText text if not found.
     */
    fun getHeaderMedium(): String = uxlContent?.headerMedium ?: headLineText

    /**
     * Utility to get the header short and default to headLineText text if not found.
     */
    fun getHeaderShort(): String = uxlContent?.headerShort ?: headLineText

    /**
     * Utility to get the header long and default to body text if not found.
     */
    fun getDescriptionLong(): String = uxlContent?.descriptionLong ?: bodyText

    /**
     * Utility to get the header medium and default to body text if not found.
     */
    fun getDescriptionMedium(): String = uxlContent?.descriptionMedium ?: bodyText

    /**
     * Utility to get the header short and default to body text if not found.
     */
    fun getDescriptionShort(): String = uxlContent?.descriptionShort ?: bodyText

    /**
     * Utility to get the legal long and default to termsAndConditionsText if not found.
     */
    fun getLegalLong(): String = uxlContent?.legalLong ?: termsAndConditionsText

    /**
     * Utility to get the legal short and default to termsAndConditionsText if not found.
     */
    fun getLegalShort(): String = uxlContent?.legalShort ?: termsAndConditionsText

    /**
     * Utility to check if the expiration date is passed
     */
    fun isExpired(): Boolean = expirationDate?.let {
        DeviceUtils.Application.currentSystemTimeInMillis() > it
    } ?: false

    fun isOfferContentValid() = destinationUrl.isNotEmpty() && headLineText.isNotEmpty() && imageUrl.isNotEmpty()

}
