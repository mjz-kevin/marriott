package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model

import com.marriott.mrt.R
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.PartnerPointsProgramModel

/**
 * The RedeemPointsModel is the specific implementation for Redeem Points page
 */
data object RedeemPointsModel : EarnRedeemPointsModel {
    const val REDEEM_POINTS_STARBUCKS = "redeemStarbucks"
    private const val REDEEM_POINTS_MARRIOTT_PILLOW = "redeemMarriottPillow"
    private const val REDEEM_POINTS_CULINARY_EXPERIENCE = "redeemCulinaryExperience"
    private const val REDEEM_POINTS_WATER_EXPERIENCE = "redeemWaterExperience"
    private const val REDEEM_POINTS_WHITE_TEA_BODY_LOTION = "redeemWhiteTeaBodyLotion"

    // Supported DME lane MBox target keys for Redeem Page
    @Deprecated("All RedeemPoints mbox are removed for CNAPP")
    override val targetMBoxKeys = emptyList<String>()

    override val staysJsonFile = R.raw.redeem_points_stays

    override fun getQuickEarnOrRewardsInReachData(pointsProgramModel: List<PartnerPointsProgramModel>) = getRewardsWithinReachData(
            pointsProgramModel
    )

    override fun getMoreTravelData() =
        listOf(
                EarnRedeemMoreTravelItemData(
                        title = R.string.EARN_CRUISE_WITH_POINTS_TITLE,
                        subtitle = R.string.REDEEM_TRAVEL_MORE_CRUISE_SUBTITLE,
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/artwork/unlimited/assets/bonvoy-cruise-w-points--19330-70000.png"
                ),
                EarnRedeemMoreTravelItemData(
                        title = R.string.REDEEM_TRAVEL_MORE_TSA_TITLE,
                        subtitle = R.string.REDEEM_TRAVEL_MORE_TSA_SUBTITLE,
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/cala/en_us/photo/unlimited/assets/bonvoy-mujer-sombrero-aeropuerto-22966.jpg"
                )
        ).map { item ->
            item.copy(imageUrl = item.imageUrl.toDefaultBaseUrlIfNeeded())
        }

    override fun getMoreSectionData() = redeemMoreSectionItemData()

    override fun getMoreShoppingData(
            userRewardsLevelColorCode: Int,
            isUSMember: Boolean
    ) = RedeemMoreShoppingItemData(userRewardsLevelColorCode, isUSMember)

    override fun getStaysExperiencesData(userRewardsLevelColorCode: Int) =
            staysExperiencesDetailsTileItemData(userRewardsLevelColorCode)

    private fun staysExperiencesDetailsTileItemData(
            userRewardsLevelColorCode: Int
    ) = listOf(
            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.ic_cash_and_points_small_10,
                    iconTint = userRewardsLevelColorCode,
                    titleResId = R.string.EARN_STAY_CASH_POINTS_TITLE,
                    subTitleResId = R.string.REDEEM_STAYS_CASH_POINTS_SUB_TITLE
            ),

            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.ic_point_savers_small_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/en-us/resorts/spa-resorts",
                    titleResId = R.string.EARN_STAY_POINT_SAVERS_TITLE,
                    subTitleResId = R.string.REDEEM_STAYS_POINT_SAVERS_SUB_TITLE
            ),

            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.ic_extra_free_nights_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/en-us/golf.mi",
                    titleResId = R.string.EARN_STAY_STAY_MORE_PAY_LESS_TITLE,
                    subTitleResId = R.string.REDEEM_STAYS_STAY_MORE_PAY_LESS_SUB_TITLE
            )
    )

    private fun getRewardsWithinReachData(pointsProgramModel: List<PartnerPointsProgramModel>): List<QuickWaysToEarnOrRedeemRewardsInReachItemData> {
        return listOf(
                QuickWaysToEarnOrRedeemRewardsInReachItemData(
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/logo/assets/pdt-Starbucks-500X500-916034584182729.jpg",
                        titleResId = R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE,
                        subTitleResId = R.string.REWARDS_WITHIN_REACH_STARBUCKS_SUB_TITLE,
                        pointsProgramModel = pointsProgramModel.find { it.programId == REDEEM_POINTS_STARBUCKS }

                ),
                QuickWaysToEarnOrRedeemRewardsInReachItemData(
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                        titleResId = R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE,
                        subTitleResId = R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_SUB_TITLE,
                        forUSMemberOnly = false,
                        pointsProgramModel = pointsProgramModel.find { it.programId == REDEEM_POINTS_MARRIOTT_PILLOW }

                ),
                QuickWaysToEarnOrRedeemRewardsInReachItemData(
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                        titleResId = R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE,
                        subTitleResId = R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_SUB_TITLE,
                        forUSMemberOnly = false,
                        pointsProgramModel = pointsProgramModel.find { it.programId == REDEEM_POINTS_CULINARY_EXPERIENCE }

                ),
                QuickWaysToEarnOrRedeemRewardsInReachItemData(
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                        titleResId = R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE,
                        subTitleResId = R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_SUB_TITLE,
                        forUSMemberOnly = false,
                        pointsProgramModel = pointsProgramModel.find { it.programId == REDEEM_POINTS_WATER_EXPERIENCE }

                ),
                QuickWaysToEarnOrRedeemRewardsInReachItemData(
                        imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                        titleResId = R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE,
                        subTitleResId = R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_SUB_TITLE,
                        forUSMemberOnly = false,
                        pointsProgramModel = pointsProgramModel.find { it.programId == REDEEM_POINTS_WHITE_TEA_BODY_LOTION }

                )
        ).map { item ->
            item.copy(imageUrl = item.imageUrl.toDefaultBaseUrlIfNeeded())
        }
    }

    private fun redeemMoreSectionItemData() = listOf(
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_buy_points_10,
                    titleResId = R.string.MENU_OPTION_MORE,
                    subTitleResId = R.string.EARN_REDEEM_BUY_POINTS_TITLE,
                    isHeaderDividerVisible = true
            ),
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_gift_points_10,
                    subTitleResId = R.string.EARN_REDEEM_GIFT_POINTS_TITLE
            ),
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_share_points_10,
                    subTitleResId = R.string.EARN_REDEEM_SHARE_POINTS_TITLE
            ),
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_multiply_points_10,
                    subTitleResId = R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE
            ),
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_donate_points_10,
                    subTitleResId = R.string.EARN_REDEEM_DONATE_POINTS_TITLE,
                    isDividerVisible = false
            )
    )

    private fun RedeemMoreShoppingItemData(
            userRewardsLevelColorCode: Int,
            isUSMember: Boolean
    ) = buildList {
        add(
                RedeemMoreShoppingItemData(
                        iconResId = R.drawable.ic_gift_shop_discount_10,
                        iconTint = userRewardsLevelColorCode,
                        titleResId = R.string.REDEEM_SHOPPING_SHOP_WITH_POINTS_TITLE,
                        subTitleResId = R.string.REDEEM_SHOPPING_SHOP_WITH_POINTS_SUBTITLE,
                        destinationUrl = if (isUSMember) {
                            ConfigModelKeys.KEY_REDEEM_SHOP_WITH_POINTS_FOR_US_URL
                        } else {
                            ConfigModelKeys.KEY_REDEEM_SHOP_WITH_POINTS_URL
                        },
                        isDividerVisible = false
                )
        )
        if (isUSMember) {
            add(
                    RedeemMoreShoppingItemData(
                            iconResId = R.drawable.ic_key_station_10,
                            iconTint = userRewardsLevelColorCode,
                            titleResId = R.string.REDEEM_SHOPPING_GIFT_CARDS_TITLE,
                            subTitleResId = R.string.REDEEM_SHOPPING_GIFT_CARDS_SUBTITLE,
                            destinationUrl = ConfigModelKeys.KEY_REDEEM_SHOP_FOR_GIFT_CARD_URL,
                            isDividerVisible = false
                    )
            )
        }

    }
}
