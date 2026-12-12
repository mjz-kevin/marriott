package com.marriott.mrt.v10.core.repositories.dem

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.ifNullOrEmpty
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.dem.DEMRequestHelper
import com.marriott.mrt.v10.core.networking.dem.response.LineUpItems
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.networking.dem.response.isResponseEmpty
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.dem.mapToDEMUXLContent
import com.marriott.mrt.v10.core.util.URLUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DEMContentBuilder @Inject constructor(
        private val demRequestHelper: DEMRequestHelper,
        private val dateResolver: MRTDateResolver
) {
    private val tag: String? by lazy { DEMContentBuilder::class.simpleName }

    suspend fun build(params: List<DEMParameter>): Either<List<DEMModel>, ApiError> =
            withContext(Dispatchers.IO) {
                val responseMapData = demRequestHelper.callTarget(params)
                TLogger.d(tag, "RESPONSE : $responseMapData")
                when (responseMapData) {
                    is Either.Success -> {
                        buildModel(responseMapData.value)
                    }

                    else -> Either.Failure(ApiError("Something went wrong"))
                }
            }

    /**
     * Method converts the response into DEMModel object
     */
    private fun buildModel(
            map: Map<DEMParameter, TargetResponse>
    ): Either<List<DEMModel>, ApiError> {
        val result = mutableListOf<DEMModel>()
        map.forEach { entry ->
            processLineupItems(entry)?.let {
                result.addAll(it)
            }
        }
        return if (result.isNotEmpty()) {
            Either.Success(result)
        } else {
            Either.Failure(ApiError("Something went wrong"))
        }
    }

    private fun processLineupItems(
            entry: Map.Entry<DEMParameter, TargetResponse>
    ): List<DEMModel>? {
        if (entry.value.isResponseEmpty()) {
            return null
        }
        return entry.value.lineUpItems?.map { item ->
                    DEMModel(
                    adobeTargetKey = entry.key.targetName,
                    position = entry.key.position,
                    sourceSystem = item.toSourceSystem(),
                    sourceIdentifier = item.sourceIdentifier.orEmpty(),
                    sourceSubIdentifier = item.sourceSubIdentifier.orEmpty(),
                    sourceParameters = item.sourceParameters.orEmpty(),
                    demContentList = item.toSourceContentList(entry.key.targetName),
                    customizeContentList = item.customizeSourceContent
            )
        }
    }

    /**
     * find source system
     */
    private fun LineUpItems.toSourceSystem() = source.find {
        it == DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_COBRAND ||
                it == DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE ||
                it == DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_COBRAND_DCA
    }

    /**
     * Build source content list
     */
    private fun LineUpItems.toSourceContentList(key: String): MutableList<DEMContent> =
            sourceContent?.map {
                DEMContent(
                        adobeTargetKey = key,
                        imageUrl = it.imageURL.orEmpty(),
                        headLineText = it.headlineText.orEmpty(),
                        bodyText = it.bodyText.orEmpty(),
                        callToActionText = it.callToActionText?.orNull()
                                ?: it.callToActionText2.orEmpty(),
                        callToActionText2 = if (it.callToActionText != null) {
                                it.callToActionText2.orEmpty()
                            } else "",
                        callToActionSwapped = it.callToActionText == null && it.callToActionText2 != null,
                        baseUrl = it.marriottURL.orEmpty(),
                        destinationUrl = it.destinationURL?.orNull()
                                ?: it.destinationURL2.orEmpty(),
                        destinationUrl2 = if (!it.destinationURL.isNullOrBlank()) {
                            it.destinationURL2.orEmpty()
                        } else "",
                        category = it.category.ifNullOrEmpty { it.analyticsCategory.orEmpty() },
                        analyticsName = it.analyticsName.orEmpty(),
                        metaTag = it.metaTags.toString(),
                        brandCode = it.brandCode.orEmpty(),
                        expirationDate = it.offerExpirationDate?.let { offerExpiration ->
                            try {
                                dateResolver.getDateFormatter(
                                        R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP
                                )
                                        .parse(offerExpiration)?.time
                            } catch (e: Exception) {
                                null
                            }

                        },
                        creditAmount = it.creditAmount,
                        termsAndConditionsText = it.termsAndConditionsText.orEmpty(),
                        mathDescriptionText = it.mathDescriptionText.orEmpty(),
                        mathTotalDescriptionText = it.mathTotalDescriptionText.orEmpty(),
                        isPrequalOffer = it.isPrequalOffer == true,
                        layoutHint = it.layoutHint.orEmpty(),
                        offerTag = it.offerTag.orEmpty(),
                        callToActionImageName = it.callToActionImageName.orEmpty(),
                        callToActionImageName2 = it.callToActionImageName2.orEmpty(),
                        imageAltTag = it.imageAltTag.orEmpty(),
                        isLoyaltyOffer = it.isLoyaltyOffer == true,
                        videoUrl = it.videoUrl.orEmpty(),
                        videoId = it.videoId.orEmpty(),
                        shouldAutoplay = it.autoplay == true,
                        isBrowserAuthRequired = URLUtils.isBrowserAuthRequired(
                                it.destinationURL.orEmpty()
                        ),
                        offerIcon = it.offerIcon.orEmpty(),
                        showBadgeIcon = it.showBadgeIcon == true,
                        showOfferTag = it.showOfferTag == true,
                        sectionHeaderText = it.sectionHeaderText.orEmpty(),
                        sectionFooterText = it.sectionFooterText.orEmpty(),
                        bullets = it.bullets.orEmpty(),
                        trackingContentPosition = it.trackingContentPosition,
                        mathType = it.mathType.orEmpty(),
                        balanceDescriptionText = it.balanceDescriptionText.orEmpty(),
                        uxlContent = it.uxlContent.mapToDEMUXLContent(),
                        thirdPartyAds = it.thirdPartyAds.getOrFalse(),
                        bonvoyLogo = it.bonvoyLogo.getOrFalse(),
                        logoUrl = it.logoUrl.orEmpty(),
                        darkLogoUrl = it.darkLogoUrl.orEmpty()
                )
            }?.toMutableList() ?: mutableListOf()
}
