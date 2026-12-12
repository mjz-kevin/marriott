package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model

import com.marriott.mrt.v10.core.persistence.models.config.PartnerPointsProgramModel

/**
 * The EarnRedeemPointsModel will serve as the contract for the earn and redeem page
 */
@Deprecated(
        "As Earn and Redeem points are Global app feature, not applicable for China APP, " +
                "so all earn/redeem points relevant mbox are removed in CN adobe workspace. " +
                "seems all classes under earn_redeem_pages could be deleted , mark as Deprecated firstly"
)
sealed interface EarnRedeemPointsModel {
    val targetMBoxKeys: List<String>
    val staysJsonFile: Int
    fun getQuickEarnOrRewardsInReachData(
        pointsProgramModel: List<PartnerPointsProgramModel>
    ): List<QuickWaysToEarnOrRedeemRewardsInReachItemData>
    fun getMoreTravelData(): List<EarnRedeemMoreTravelItemData>
    fun getMoreSectionData(): List<EarnRedeemBasicTileItemData>
    fun getMoreShoppingData(
            userRewardsLevelColorCode: Int,
            isUSMember: Boolean
    ): List<RedeemMoreShoppingItemData>
    fun getStaysExperiencesData(
            userRewardsLevelColorCode: Int
    ): List<EarnRedeemExperiencesDetailsItem>
}

/**
 * The EarnRedeemType defines Earn and Redeem page types
 */
enum class EarnRedeemType {
    EARN_POINTS,
    REDEEM_POINTS,
    NONE
}
