package com.marriott.mrt.v10.core.persistence.models.dem

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDynamicMboxContentV2Query
import com.marriott.mrt.core.extensions.orNull

/**
 * New Content type to be returned by UXL.
 */
data class DEMUXLContent(
        val bullet1: String?,
        val bullet2: String?,
        val bullet3: String?,
        val callToActionText1: String?,
        val callToActionText2: String?,
        val caption: String?,
        val captionUrl: String?,
        val descriptionLong: String?,
        val descriptionMedium: String?,
        val descriptionShort: String?,
        val destinationUrl1: String?,
        val destinationUrl2: String?,
        val eyebrowText: String?,
        val headerLong: String?,
        val headerMedium: String?,
        val headerShort: String?,
        val logoImageUrl: String?,
        val primaryImageUrl: String?,
        val imageAssetId: String?,
        val legalLong: String?,
        val legalShort: String?,
        val localeOfContent: String?,
        val logoAssetId: String?,
        val mathLabel1: String?,
        val mathLabel2: String?,
        val mathLabel3: String?,
        val mathTitle: String?,
        val mathType: String?,
        val mathValue: String?,
        val mboxName: String?,
        val metadata: Map<String, Any?>?,
        val promotionalTag: String?,
        val responseTokens: Map<String, Any?>?
)

/**
 * Transform the mBox response to the DEM UXL Content Data class.
 */
fun AndroidDynamicMboxContentV2Query.Mbox?.mapToDEMUXLContent(): DEMUXLContent? = this?.let {
    DEMUXLContent(
            bullet1 = this.bullet1,
            bullet2 = this.bullet2,
            bullet3 = this.bullet3,
            callToActionText1 = this.callToActionText1,
            callToActionText2 = this.callToActionText2,
            caption = this.caption,
            captionUrl = this.captionUrl,
            descriptionLong = this.descriptionLong,
            descriptionMedium = this.descriptionMedium,
            descriptionShort = this.descriptionShort,
            destinationUrl1 = this.destinationUrl1,
            destinationUrl2 = this.destinationUrl2,
            eyebrowText = this.eyebrowText,
            headerLong = this.headerLong,
            headerMedium = this.headerMedium,
            headerShort = this.headerShort,
            logoImageUrl = this.logo?.dcaDacImage?.imageSrc?.orNull()
                    ?: this.logo?.dcaDacImage?.imageUrls?.classicHorizontal?.orNull(),
            primaryImageUrl = this.image?.dcaDacImage?.imageSrc?.orNull()
                    ?: this.image?.dcaDacImage?.imageUrls?.classicHorizontal?.orNull(),
            imageAssetId = this.imageAssetId,
            legalLong = this.legalLong,
            legalShort = this.legalShort,
            localeOfContent = this.localeOfContent,
            logoAssetId = this.logoAssetId,
            mathLabel1 = this.mathLabel1,
            mathLabel2 = this.mathLabel2,
            mathLabel3 = this.mathLabel3,
            mathTitle = this.mathTitle,
            mathType = this.mathType,
            mathValue = this.mathValue,
            mboxName = this.mboxName,
            metadata = this.metadata as? Map<String, Any?>,
            promotionalTag = this.promotionalTag,
            responseTokens = this.responseTokens as? Map<String, Any?>
    )
}
