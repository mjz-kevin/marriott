package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common

import com.marriott.mrt.R
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

/**
 * Utility class for Promotion Feature.
 */
object PromotionUtils {

    private const val PROMOTION_TYPE_BL22: String = "BL22"
    private const val PROMOTION_TYPE_ET23: String = "ET23"
    private const val PROMOTION_TYPE_TR23: String = "TR23"
    private const val PROMOTION_TYPE_Q4_EMIRATES = "EYWR"
    private const val TASTE_OF_GOLD_PROMOTION_TYPE = "SRG"
    private const val PROMOTION_TYPE_SN24 = "SN24"
    private const val PROMOTION_TYPE_CK24 = "CK24"

    val parseDate: (String?, MRTDateResolver) -> Date? = { string, dateResolver ->
        string?.let {
            try {
                dateResolver.genericDateParse(string)
            } catch (e: Exception) {
                TLogger.d("PromotionUtils", e.message)
                null
            }
        }
    }

    /**
     * Returns true if the given promotion ID collects bonus elite night credits.
     *
     * @param id the promotion ID
     * @return true if the promotion ID collects bonus elite night credits
     */
    fun shouldShowBonusEliteNightCredits(id: String): Boolean {
        return id.equals(PROMOTION_TYPE_SN24, ignoreCase = true).not() &&
                id.equals(PROMOTION_TYPE_CK24, ignoreCase = true).not() &&
                id.startsWith(PROMOTION_TYPE_Q4_EMIRATES, ignoreCase = true).not() &&
                (
                        id.equals(PROMOTION_TYPE_BL22, ignoreCase = true) ||
                                id.equals(PROMOTION_TYPE_ET23, ignoreCase = true) ||
                                (
                                        id.startsWith(
                                                TASTE_OF_GOLD_PROMOTION_TYPE, ignoreCase = true
                                        ).not() &&
                                                id.equals(
                                                        PROMOTION_TYPE_TR23, ignoreCase = true
                                                ).not()
                                        )
                        )
    }

    /**
     * Returns true if the given promotion ID does not collect bonus points.
     *
     * @param id the promotion ID
     * @return true if the promotion ID does not collect bonus points
     */
    fun shouldHideBonusPoints(id: String): Boolean {
        return id.startsWith(TASTE_OF_GOLD_PROMOTION_TYPE, ignoreCase = true) ||
                id.startsWith(PROMOTION_TYPE_Q4_EMIRATES, ignoreCase = true)
    }

    /**
     * Returns true if the given promotion should show promotion details body.
     *
     * @param promotion the promotion
     * @return true if the promotion should show promotion details
     */
    fun shouldShowPromotionDetailsDescription(promotion: PromotionsModel): Boolean =
            if (promotion.promotionId.startsWith(PROMOTION_TYPE_Q4_EMIRATES, ignoreCase = true)) {
                false
            } else {
                promotion.description.getOrDefault().isNotBlank()
            }

    /**
     * Returns the base URL based on device locale
     *
     * @return the base URL
     */
    fun getBaseUrlForPromotions(): String {
        return if (LocaleUtils.isChineseLocale()) {
            AppConfig.MARRIOTT_BASE_URL_CN
        } else {
            AppConfig.MARRIOTT_BASE_URL.plus("/")
        }
    }

    /**
     * Checking the hurdle type code whether the promotion is nights or not
     * @param promotionModel
     */
    fun isNightsPromotion(promotionModel: PromotionsModel): Boolean =
            promotionModel.hurdleCode.equals(UserPromotionsModel.HURDLE_TYPE_CODE, true)

    /**
     * Making promotion title text
     * @param promotionModel
     */
    fun getPromotionTitleText(
            promotionModel: PromotionsModel,
            mrtContentResolver: MRTContentResolver
    ): String? {
        return when {
            UserPromotionsModel.ACHIEVED_PROMOTION_CODES.contains(
                    promotionModel.promotionState
            ) -> {
                "${promotionModel.titleText} - ${
                    mrtContentResolver.getString(
                            R.string.PROMOTIONS_TITLE_SUFFIX_ACHIEVED
                    )
                }"
            }

            UserPromotionsModel.PROMOTION_CODES_PAST.contains(promotionModel.promotionState) -> {
                "${promotionModel.titleText} - ${
                    mrtContentResolver.getString(
                            R.string.PROMOTIONS_TITLE_SUFFIX_CLOSED
                    )
                }"
            }

            else -> {
                promotionModel.titleText
            }
        }
    }

    /**
     * Formatting the points as per default locale number format
     * @param pointsEarned
     */
    fun formatPointsEarned(pointsEarned: Int): String = NumberFormat.getInstance(
            Locale.getDefault()
    ).format(pointsEarned)
}
