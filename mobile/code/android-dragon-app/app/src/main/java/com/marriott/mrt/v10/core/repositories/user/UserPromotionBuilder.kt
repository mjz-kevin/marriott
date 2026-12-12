package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.common.models.KeyValue
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.Earning
import com.marriott.mrt.core.network.services.consumers.request.RewardsPromotionsRequest
import com.marriott.mrt.core.network.services.consumers.response.RewardsPromotionsResponse
import com.marriott.mrt.core.network.services.properties.media.response.Image
import com.marriott.mrt.core.util.DeviceUtils
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.isNewPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isPastPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredPromotionAchieved
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * This Builder fetches the User's Promotions from Marriott EAPIs..
 * We should use this builder if we need to use Marriott EAPIs as our backend
 */
class UserPromotionBuilder @Inject constructor(
        private val mrtDateResolver: MRTDateResolver
) {
    companion object {
        private val TAG = UserPromotionBuilder::class.java.simpleName
        private const val PROMOTION_DESCRIPTION_TYPE_DETAILS = "details"
        private const val PROMOTION_IMAGE_TYPE_HERO = "promotion-hero-image"
        private const val PROMOTION_DESCRIPTION_TYPE_TERMS_AND_CONDITIONS = "tc"
        private const val PROMOTION_DESCRIPTION_TYPE_MAX = "max"
        private const val PROMOTION_DESCRIPTION_TYPE_SHORT = "short"
        private const val PROMOTION_BONUS_ELITE_NIGHTS_EARNED_TYPE_CODE = "NT"
    }

    suspend fun build(
            existingModel: UserPromotionsModel?,
            customerId: String,
    ): Either<UserPromotionsModel, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            val includes = mutableListOf<String>().apply {
                add(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_DESCRIPTION)
                add(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_MEDIA)
                add(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_OFFERS_DESCRIPTION)
            }
            return@withContext fetchRequest<RewardsPromotionsResponse>(
                    RewardsPromotionsRequest.Builder()
                            .setConsumerId(customerId)
                            .setIncludeParams(
                                    IncludeParam.Builder()
                                            .setIncludeParamList(includes)
                                            .build()
                            )
                            .build()
            ).mapToEither(fallback = "Error while fetching promotions") {
                mapResponseToUserPromotionsModel(
                        customerId,
                        it
                )
            }
        }
    }

    private fun mapResponseToUserPromotionsModel(
            customerId: String,
            promotionsResponse: RewardsPromotionsResponse,
    ): UserPromotionsModel {
        val promotionModelList = mutableListOf<PromotionsModel>()
        promotionsResponse.promotionsList?.mapIndexedNotNull { index, promotion ->
            if (isPromotionValid(promotionsResponse, index)) {
                val descriptionsList = promotionsResponse.promotionsOffersDescriptionsList
                        ?.getOrNull(index)?.descriptions
                val startDate = promotion.offers?.firstOrNull()?.startDate
                val endDate = promotion.offers?.firstOrNull()?.endDate
                val promotionMediaList = promotionsResponse.promotionsMediaList
                        .getOrNull(index)?.images
                val promotionsModel =
                        PromotionsModel(
                                customerId = customerId,
                                promotionId = promotion.id,
                                promotionName = promotion.name,
                                promotionState = promotion.state.code.orEmpty(),
                                hurdleBalance = promotion.hurdleBalance,
                                hurdleAchieved = promotion.hurdleAchieved,
                                isProgressTracked = promotion.progressTracked,
                                isAutoRegistered = promotion.autoRegistered,
                                isEarningLimited = promotion.earningLimited,
                                titleText = promotionsResponse.promotionsDescriptionsList
                                        .getOrNull(index)?.name,
                                pointsEarnedDescription = promotion.earnings?.firstOrNull()?.description,
                                pointsEarnedType = promotion.earnings?.firstOrNull()?.type?.code,
                                pointsEarned = promotion.earnings?.firstOrNull()?.quantity ?: 0,
                                goalText = getPromotionMaxDescription(
                                        descriptionsList
                                ).htmlDatePlaceHolder(startDate, endDate, mrtDateResolver),
                                hurdleCode = promotion.offers?.firstOrNull()?.hurdleType?.code,
                                termsAndConditions = getPromotionTermsAndCondition(
                                        descriptionsList
                                ).htmlDatePlaceHolder(startDate, endDate, mrtDateResolver),
                                imageUrl = getPromotionHeroImage(promotionMediaList),
                                imageAlternateText = getPromotionHeroImageADA(promotionMediaList),
                                maxHurdle = promotion.offers?.firstOrNull()?.maximumHurdle?.toShort()
                                        ?: 0,
                                endDate = endDate,
                                promotionType = getPromotionType(promotion.state.code.orEmpty()),
                                offerHurdleTypeDescription = promotionsResponse.promotionsList
                                        ?.getOrNull(
                                                index
                                        )?.offers?.firstOrNull()?.hurdleType?.description,
                                shortDescription = getPromotionShortDescription(
                                        descriptionsList
                                ).htmlDatePlaceHolder(startDate, endDate, mrtDateResolver),
                                maxDescription = getPromotionMaxDescription(
                                        descriptionsList
                                ).htmlDatePlaceHolder(startDate, endDate, mrtDateResolver),
                                description = getPromotionDetailDescription(
                                        descriptionsList
                                ).htmlDatePlaceHolder(startDate, endDate, mrtDateResolver),
                                bonusEliteNightsEarned = getPromotionBonusEliteNightsEarned(
                                        promotion.earnings
                                )
                        )
                promotionModelList.add(promotionsModel)
            }
        }
        return UserPromotionsModel(customerId, promotionModelList)
    }

    /**
     * Get the promotion type based on the promotion state
     * @param state
     * @return promotion type
     */
    private fun getPromotionType(state: String): String =
            when {
                state.isNewPromotion() -> {
                    UserPromotionsModel.NEW_PROMOTION
                }

                state.isRegisteredPromotion() -> {
                    if (state.isRegisteredPromotionAchieved()) {
                        UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS
                    } else {
                        UserPromotionsModel.REGISTERED_PROMOTIONS
                    }
                }

                state.isPastPromotion() -> {
                    UserPromotionsModel.PAST_PROMOTION
                }

                else -> {
                    StringConstants.EMPTY_STRING
                }
            }

    /**
     * Checks if the promotion has all the necessary fields
     * @param response RewardsPromotionsResponse
     * @return boolean
     */
    private fun isPromotionValid(response: RewardsPromotionsResponse, index: Int): Boolean {
        return if (response.promotionsList.size > index &&
            (
                    getPromotionHeroImage(
                            response.promotionsMediaList.getOrNull(index)?.images
                    ).isNullOrEmpty() ||
                            response.promotionsDescriptionsList.getOrNull(
                                    index
                            )?.name.isNullOrEmpty()
                    )
        ) {
            TLogger.w(TAG, "Promotion with  has missing fields")
            false
        } else {
            true
        }
    }

    /**
     * Get the hero image for the promotion String or null if it can't be obtained.
     *
     * @return The hero image for the promotion String or null if it can't be obtained.
     */
    private fun getPromotionHeroImage(imageList: List<Image>?): String? =
            imageList?.find { image ->
                image.type?.code.equals(PROMOTION_IMAGE_TYPE_HERO, true)
            }?.altImageUrl ?: imageList?.find { image ->
                image.type?.code.equals(PROMOTION_IMAGE_TYPE_HERO, true)
            }?.url

    /**
     * Get the hero image ADA description for the promotion String or null if it can't be obtained.
     *
     * @return Promotion Image Alternate Text as String or null if it can't be obtained.
     */
    private fun getPromotionHeroImageADA(imageList: List<Image>?): String? =
            imageList?.find { image ->
                image.type?.code.equals(PROMOTION_IMAGE_TYPE_HERO, true)
            }?.alternateText ?: imageList?.find { image ->
                image.type?.code.equals(PROMOTION_IMAGE_TYPE_HERO, true)
            }?.alternateText

    /**
     * Get the terms and condition for the promotion String or null if it can't be obtained.
     *
     * @return The terms and condition for the promotion String or null if it can't be obtained.
     */
    private fun getPromotionTermsAndCondition(descriptions: List<KeyValue>?): String? =
            descriptions?.find { keyValue ->
                keyValue.key.equals(PROMOTION_DESCRIPTION_TYPE_TERMS_AND_CONDITIONS, true)
            }?.value

    /**
     * Get the terms and condition for the promotion String or null if it can't be obtained.
     *
     * @return The terms and condition for the promotion String or null if it can't be obtained.
     */
    private fun getPromotionDetailDescription(descriptions: List<KeyValue>?): String? =
            descriptions?.find { keyValue ->
                keyValue.key.equals(PROMOTION_DESCRIPTION_TYPE_DETAILS, true)
            }?.value

    /**
     * Get the max description for the promotion String or null if it can't be obtained.
     *
     * @return The max description for the promotion String or null if it can't be obtained.
     */
    private fun getPromotionMaxDescription(descriptions: List<KeyValue>?): String? =
            descriptions?.find {
                it.key.equals(PROMOTION_DESCRIPTION_TYPE_MAX, true)
            }?.value?.let {
                DeviceUtils.fromHtml(it).toString()
            }

    /**
     * Get the short description for the promotion String or null if it can't be obtained.
     *
     * @return The short description for the promotion String or null if it can't be obtained.
     */
    private fun getPromotionShortDescription(descriptions: List<KeyValue>?): String? =
            descriptions?.find {
                it.key.equals(PROMOTION_DESCRIPTION_TYPE_SHORT, true)
            }?.value?.let {
                DeviceUtils.fromHtml(it).toString()
            }

    /**
     * Retrieves the Bonus Elite Nights Earning quantity with a type code of "NT" from the promotion's earning list
     * If no such earnings are found, return 0.
     *
     * @return The quantity of Bonus Elite Nights Earning with a type code of "NT", or 0 if none are found
     */
    private fun getPromotionBonusEliteNightsEarned(earnings: MutableList<Earning>): Int {
        return earnings.firstOrNull {
            it.type.code == PROMOTION_BONUS_ELITE_NIGHTS_EARNED_TYPE_CODE
        }?.quantity ?: 0
    }

    /**
     * Replace the start and end date placeholders in the raw data with the actual dates from the offer
     * Start Date Placeholder = "{0}"
     * End Date Placeholder = "{1}"
     *
     * @param startDate the start date
     * @param endDate the end date
     * @param mrtDateResolver the resolver for copy
     *
     * @return the string with dates replaced
     */
    private fun String?.htmlDatePlaceHolder(
            startDate: String?,
            endDate: String?,
            mrtDateResolver: MRTDateResolver
    ) = this?.let {
        when {
            contains("{1}") -> {
                val date = parseDate(endDate, mrtDateResolver)?.let { parsedDate ->
                    mrtDateResolver.dateToString(parsedDate, R.string.MONTH_DATE_YEAR)
                }.orEmpty()
                replace("{1}", date)
            }

            contains("{0}") -> {
                val date = parseDate(startDate, mrtDateResolver)?.let { parsedDate ->
                    mrtDateResolver.dateToString(parsedDate, R.string.MONTH_DATE_YEAR)
                }.orEmpty()
                replace("{0}", date)
            }

            else -> it
        }
    }
}
