package com.marriott.mrt.v10.core.util

import android.content.res.Resources
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemBasicTileItemData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.QuickWaysToEarnOrRedeemRewardsInReachItemData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.RedeemPointsModel.REDEEM_POINTS_STARBUCKS
import java.text.NumberFormat
import java.util.Locale

/**
 * Enum object class for different Earn and Redeem utility methods
 */
object EarnRedeemUtils {

    private const val EARN_POINTS_BOOK_A_STAY = 10
    private const val EARN_POINTS_PER_DOLLAR_AMOUNT = 1
    private const val EARN_SUB_TEXT = "earn"

    /**
     * Method to get formatted text with JSON key
     * @param contentResolver: MRTContentResolver
     * @param key: String - key value from JSON file
     * @return Nullable String
     */
    fun getLocalizedTextWithJsonKey(contentResolver: MRTContentResolver, key: String) =
        when (val resId = mapJsonStringToResId(key)) {
            R.string.EARN_STAYS_BOOK_A_STAY_SUB_TITLE -> {
                // hard coded for now till we introduce artifactory
                contentResolver.getString(
                        resId,
                        EARN_POINTS_BOOK_A_STAY,
                        EARN_POINTS_PER_DOLLAR_AMOUNT
                )
            }
            else -> {
                if (resId != Resources.ID_NULL) {
                    try {
                        contentResolver.getString(resId)
                    } catch (exception: Resources.NotFoundException) {
                        TLogger.e("EarnRedeemUtils", exception.message)
                        null
                    }
                } else {
                    null
                }
            }
        }

    /**
     * Method to get formatted banner text based on rewards level
     * @param contentResolver: MRTContentResolver
     * @param level: String - User's rewards level
     * @param modelState: EarnRedeemPointsModel.EarnPoints or EarnRedeemPointsModel.RedeemPoints
     * @return String
     */
    fun getBannerText(contentResolver: MRTContentResolver, level: String, modelState: EarnRedeemPointsModel): String {
        var bannerText: String
        if (modelState == EarnPointsModel) {
            bannerText = contentResolver.getString(R.string.EARN_STAYS_HERO_ITEM_BANNER_TEXT_MEMBER)
            val discountPercent =
                    RewardLevelTypes.getEarnStaysHeroItemBannerTextDiscountPercent(level)
            if (discountPercent > 0) {
                val levelName = RewardLevelTypes.getNameForCurrentRewardsLevel(
                        contentResolver,
                        level
                )
                bannerText = contentResolver.getString(
                        R.string.EARN_STAYS_HERO_ITEM_BANNER_TEXT, discountPercent, levelName
                )
            }
        } else {
            bannerText = contentResolver.getString(R.string.REDEEM_STAYS_HERO_ITEM_BANNER_TEXT)
        }
        return bannerText
    }

    /**
     * Method to map JSON key to local resource id
     * @param key: String - key from JSON file
     * @return Nullable Int
     */
    fun mapJsonStringToResId(key: String): Int {
        val resId = when (key) {
            "EARN_STAYS_BOOK_A_STAY_TITLE" -> R.string.EARN_STAYS_BOOK_A_STAY_TITLE
            "EARN_STAYS_BOOK_A_STAY_SUB_TITLE" -> R.string.EARN_STAYS_BOOK_A_STAY_SUB_TITLE
            "EARN_STAYS_PRIVATE_HOME_RENTALS_TITLE" -> R.string.EARN_STAYS_PRIVATE_HOME_RENTALS_TITLE
            "EARN_STAYS_PRIVATE_HOME_RENTALS_SUB_TITLE" -> R.string.EARN_STAYS_PRIVATE_HOME_RENTALS_SUB_TITLE
            "EARN_STAYS_MORE_WAYS_TO_EARN_WITH_ALL_INCLUSIVE_TITLE" -> R.string.EARN_STAYS_MORE_WAYS_TO_EARN_WITH_ALL_INCLUSIVE_TITLE
            "EARN_STAYS_MORE_WAYS_TO_EARN_WITH_ALL_INCLUSIVE_SUB_TITLE" -> R.string.EARN_STAYS_MORE_WAYS_TO_EARN_WITH_ALL_INCLUSIVE_SUB_TITLE
            "EARN_STAYS_HERO_ITEM_BANNER_TEXT" -> R.string.EARN_STAYS_HERO_ITEM_BANNER_TEXT
            "EARN_STAYS_HERO_ITEM_PRIMARY_ACTION" -> R.string.EARN_STAYS_HERO_ITEM_PRIMARY_ACTION
            "EARN_STAYS_HERO_ITEM_SECONDARY_ACTION" -> R.string.EARN_STAYS_HERO_ITEM_SECONDARY_ACTION
            "REDEEM_POINTS_FOR_FREE_NIGHTS_TITLE" -> R.string.REDEEM_POINTS_FOR_FREE_NIGHTS_TITLE
            "REDEEM_POINTS_FOR_FREE_NIGHTS_SUB_TITLE" -> R.string.REDEEM_POINTS_FOR_FREE_NIGHTS_SUB_TITLE
            "REDEEM_STAYS_HERO_ITEM_BANNER_TEXT" -> R.string.REDEEM_STAYS_HERO_ITEM_BANNER_TEXT
            "REDEEM_POINTS_ON_VACATION_RENTALS_TITLE" -> R.string.REDEEM_POINTS_ON_VACATION_RENTALS_TITLE
            "REDEEM_POINTS_ON_VACATION_RENTALS_SUB_TITLE" -> R.string.REDEEM_POINTS_ON_VACATION_RENTALS_SUB_TITLE
            "REDEEM_POINTS_WITH_ALL_INCLUSIVE_TITLE" -> R.string.REDEEM_POINTS_WITH_ALL_INCLUSIVE_TITLE
            "REDEEM_POINTS_WITH_ALL_INCLUSIVE_SUB_TITLE" -> R.string.REDEEM_POINTS_WITH_ALL_INCLUSIVE_SUB_TITLE
            else -> Resources.ID_NULL
        }
        return resId
    }

    /**
     * Function to format sub title with points and usdValue from Earn and Redeem artifactory data.
     * @param contentResolver - MRTContentResolver
     * @param data - Raw QuickWaysToEarnOrRedeemRewardsInReachItemData data that is retrieved from respective models
     * @return - returns list of EarnRedeemPartnerPoints data
     * Item sub title formatting rules based on artifactory
     * 1. If points are < 0 for any specific item, do not present the item to user.
     * 2. If points are = 0 for any item, use the string hard coded with points and dollar value
     * 3. If points are > 0 for Earn item, if isExact value is true and usdValue is > 0,
     * use formatted subtitle similar to "Earn 3 Points / $1 USD"
     * 4. If points are > 0 for Earn item, if isExact value is false and usdValue is > 0,
     * use formatted subtitle similar to "Earn up to 3 Points / $1 USD"
     * 5. If points are > 0 for Earn item, if isExact value is true and usdValue is <= 0,
     * use formatted subtitle similar to "Earn 3 Points"
     * 6. If points are > 0 for Earn item, if isExact value is false and usdValue is <= 0,
     * use formatted subtitle similar to "Earn up to 3 Points"
     * 7. If points are > 0 for Redeem item, if isExact value is true
     * use formatted subtitle similar to "Redeem for 1,000 Points"
     * 8. If points are > 0 for Redeem item, if isExact value is false
     * use formatted subtitle similar to "Starting at 1,000 Points"
     * Note: Some exception (subtitle is slightly different from above logic) to Starbucks item on both Earn and Redeem.
     */
    fun getUpdatedQuickWaysToEarnOrRewardsWithInReachData(
            contentResolver: MRTContentResolver,
            data: List<QuickWaysToEarnOrRedeemRewardsInReachItemData>
    ): List<EarnRedeemBasicTileItemData> {
        val earnRedeemPartnerPointsData = mutableListOf<EarnRedeemBasicTileItemData>()
        var subTitle: String
        data.forEach { item ->
            item.pointsProgramModel?.let { pointsProgram ->
                subTitle = if (pointsProgram.programId.startsWith(EARN_SUB_TEXT)) {
                    getQuickWaysToEarnSubTitle(contentResolver, item)
                } else {
                    getRewardsWithinReachSubTitle(contentResolver, item)
                }
                if (pointsProgram.points >= 0) {
                    val pointsData =
                            EarnRedeemBasicTileItemData(
                            imageUrl = item.imageUrl,
                            title = contentResolver.getString(item.titleResId),
                            subTitle = subTitle,
                            isDividerVisible = item.isDividerVisible
                    )
                    earnRedeemPartnerPointsData.add(pointsData)
                }
            }
        }
        return earnRedeemPartnerPointsData
    }

    private fun getQuickWaysToEarnSubTitle(
        contentResolver: MRTContentResolver,
        item: QuickWaysToEarnOrRedeemRewardsInReachItemData
    ): String {
        if (item.pointsProgramModel?.points == 0) {
            return contentResolver.getString(item.subTitleResId)
        }
        val builder = StringBuilder()
        builder.append(
                contentResolver.getString(R.string.EARN_POINTS_PREFIX)
        )
        if (item.pointsProgramModel?.isExact == true) {
            builder.append(
                    contentResolver.getString(
                            R.string.EARN_POINTS_EXACT,
                            NumberFormat.getInstance(
                                    Locale.getDefault()
                            ).format(item.pointsProgramModel.points)
                    )
            )
        } else {
            builder.append(
                    contentResolver.getString(
                            R.string.EARN_POINTS_UP_TO,
                            NumberFormat.getInstance(
                                    Locale.getDefault()
                            ).format(item.pointsProgramModel?.points)
                    )
            )
        }
        item.pointsProgramModel?.usdValue?.takeIf { it > 0 }?.let { value ->
            builder.append(
                    contentResolver.getString(
                            R.string.EARN_POINTS_PER_DOLLAR_AMOUNT,
                            NumberFormat.getInstance(
                                    Locale.getDefault()
                            ).format(value)
                    )
            )
        }
        return builder.toString()
    }

    private fun getRewardsWithinReachSubTitle(
            contentResolver: MRTContentResolver,
            item: QuickWaysToEarnOrRedeemRewardsInReachItemData
    ): String {
        if (item.pointsProgramModel?.points == 0) {
            return contentResolver.getString(item.subTitleResId)
        }

        val subTitle = if (item.pointsProgramModel?.isExact == true) {
            val subTitleResId = if (item.pointsProgramModel.programId == REDEEM_POINTS_STARBUCKS) {
                R.string.REWARDS_WITHIN_REACH_STARBUCKS_SUB_TITLE_EXACT
            } else {
                R.string.REDEEM_POINTS_EXACT
            }
            contentResolver.getString(
                    subTitleResId,
                    NumberFormat.getInstance(
                            Locale.getDefault()
                    ).format(item.pointsProgramModel.points)
            )
        } else {
            contentResolver.getString(
                    R.string.REDEEM_POINTS_STARTING_AT,
                    NumberFormat.getInstance(
                            Locale.getDefault()
                    ).format(item.pointsProgramModel?.points)
            )
        }
        return subTitle
    }
}
