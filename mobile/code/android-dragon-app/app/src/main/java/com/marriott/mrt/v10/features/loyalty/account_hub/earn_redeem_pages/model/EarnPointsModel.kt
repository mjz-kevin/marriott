package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model

import com.marriott.mrt.R
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.persistence.models.config.PartnerPointsProgramModel

/**
 * The EarnPointsModel is the specific implementation for Earn Points page
 */
data object EarnPointsModel : EarnRedeemPointsModel {

    private const val EARN_POINTS_UBER = "earnUber"
    private const val EARN_POINTS_UBER_EATS = "earnUberEats"
    private const val EARN_POINTS_EAT_AROUND_TOWN = "earnEatAroundTown"
    private const val EARN_POINTS_BOOK_EXPERIENCES = "earnBookExperiences"
    private const val EARN_POINTS_STARBUCKS = "earnStarbucks"

    // Supported DME lane MBox target keys for Earn Page
    @Deprecated("All EarnPoints mbox are removed for CNAPP")
    override val targetMBoxKeys = emptyList<String>()

    override val staysJsonFile = R.raw.earn_hotel_stays

    override fun getQuickEarnOrRewardsInReachData(pointsProgramModel: List<PartnerPointsProgramModel>) = getQuickWaysToEarnData(
            pointsProgramModel
    )

    override fun getMoreTravelData() = moreTravelCarouselData()

    override fun getMoreSectionData() = earnSectionDataTileItemData()

    override fun getMoreShoppingData(
            userRewardsLevelColorCode: Int,
            isUSMember: Boolean
    ): List<RedeemMoreShoppingItemData> = listOf()

    override fun getStaysExperiencesData(
            userRewardsLevelColorCode: Int
    ) = staysExperiencesDetailsTileItemData(userRewardsLevelColorCode)

    private fun getQuickWaysToEarnData(pointsProgramModel: List<PartnerPointsProgramModel>): List<QuickWaysToEarnOrRedeemRewardsInReachItemData> {
                return listOf(
                        QuickWaysToEarnOrRedeemRewardsInReachItemData(
                                imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/logo/assets/pdt-Uber-500x500-810022625376755.jpg",
                                titleResId = R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE,
                                subTitleResId = R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_SUB_TITLE,
                                isDividerVisible = false,
                                pointsProgramModel = pointsProgramModel.find { it.programId == EARN_POINTS_UBER }
                        ),
                        QuickWaysToEarnOrRedeemRewardsInReachItemData(
                                imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                                titleResId = R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE,
                                subTitleResId = R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_SUBTITLE,
                                isDividerVisible = false,
                                pointsProgramModel = pointsProgramModel.find { it.programId == EARN_POINTS_BOOK_EXPERIENCES }
                        ),
                        QuickWaysToEarnOrRedeemRewardsInReachItemData(
                                imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/logo/assets/pdt-Starbucks-500X500-916034584182729.jpg",
                                titleResId = R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE,
                                subTitleResId = R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_SUBTITLE,
                                isDividerVisible = false,
                                pointsProgramModel = pointsProgramModel.find { it.programId == EARN_POINTS_STARBUCKS }
                        ),
                        QuickWaysToEarnOrRedeemRewardsInReachItemData(
                                imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                                titleResId = R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE,
                                subTitleResId = R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_SUBTITLE,
                                isDividerVisible = false,
                                pointsProgramModel = pointsProgramModel.find { it.programId == EARN_POINTS_UBER_EATS }
                        ),
                        QuickWaysToEarnOrRedeemRewardsInReachItemData(
                                imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
                                titleResId = R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE,
                                subTitleResId = R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_SUBTITLE,
                                isDividerVisible = false,
                                pointsProgramModel = pointsProgramModel.find { it.programId == EARN_POINTS_EAT_AROUND_TOWN }
                        )
                ).map { item ->
                    item.copy(imageUrl = item.imageUrl.toDefaultBaseUrlIfNeeded())
                }
            }

    private fun staysExperiencesDetailsTileItemData(
            userRewardsLevelColorCode: Int
    ) = listOf(
            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.icon_dining_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/en-us/dining.mi",
                    titleResId = R.string.EARN_STAYS_EXPERIENCES_DINING,
                    subTitleResId = R.string.EARN_STAYS_EXPERIENCES_POINTS,
                    earningPoints = 5,
                    requiredSpendAmount = 1
            ),

            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.icon_spa_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/en-us/resorts/spa-resorts",
                    titleResId = R.string.EARN_STAYS_EXPERIENCES_SPA,
                    subTitleResId = R.string.EARN_STAYS_EXPERIENCES_POINTS,
                    earningPoints = 10,
                    requiredSpendAmount = 1
            ),

            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.icon_golf_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/en-us/golf.mi",
                    titleResId = R.string.EARN_STAYS_EXPERIENCES_GOLF_COURSES,
                    subTitleResId = R.string.EARN_STAYS_EXPERIENCES_POINTS,
                    earningPoints = 10,
                    requiredSpendAmount = 1
            ),

            EarnRedeemExperiencesDetailsItem(
                    iconResId = R.drawable.icon_meeting_space_10,
                    iconTint = userRewardsLevelColorCode,
                    destinationUrl = "https://www.marriott.com/loyalty/earn/rewarding-events.mi",
                    titleResId = R.string.EARN_STAYS_EXPERIENCES_HOST_MEETING,
                    subTitleResId = R.string.EARN_STAYS_EXPERIENCES_POINTS,
                    earningPoints = 2,
                    requiredSpendAmount = 1
            )
    )

    private fun moreTravelCarouselData() = listOf(
            EarnRedeemMoreTravelItemData(
                    imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/unlimited/assets/bonvoy-gettyimages-1321504180-14801.jpg",
                    title = R.string.EARN_MILES_TO_POINTS_TITLE,
                    subtitle = R.string.EARN_MILES_TO_POINTS_SUBTITLE
            ),
            EarnRedeemMoreTravelItemData(
                    imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/artwork/unlimited/assets/bonvoy-cruise-w-points--19330-70000.png",
                    title = R.string.EARN_CRUISE_WITH_POINTS_TITLE,
                    subtitle = R.string.EARN_CRUISE_WITH_POINTS_SUBTITLE
            ),
            EarnRedeemMoreTravelItemData(
                    imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/wi/us-canada/hws/b/bobwi/en_us/photo/unlimited/assets/wi-bobwi-aerial-view-of-the-resort-32624.jpg",
                    title = R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE,
                    subtitle = R.string.EARN_VACATIONS_BY_MARRIOTT_SUBTITLE
            )
    ).map { item ->
        item.copy(imageUrl = item.imageUrl.toDefaultBaseUrlIfNeeded())
    }

    private fun earnSectionDataTileItemData() = listOf(
            EarnRedeemBasicTileItemData(
                    iconResId = R.drawable.ic_earn_redeem_buy_points_10,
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
}
