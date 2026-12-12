package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.HeaderTile
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.MyAccountMemberRewardsMeterData

data class AccountHubHeaderArcTileItem(
        val memberLevel: String?,
        val memberLevelText: String?,
        val stretchMessage: String? = null,
        @DrawableRes val memberIconBackground: Int,
        val myAccountMemberRewardsMeterData: MyAccountMemberRewardsMeterData,
        val isBasicMember: Boolean,
        val availablePoints: Int = 0,
        val isRevenueCountVisible: Boolean,
        val totalRevenue: Int,
        val displayTotalRevenue: String,
        val memberTierExpirationMessage: String? = null,
        val activeBenefitsCount: Int? = null,
        val headerTiles: List<HeaderTile> = emptyList(),
)  {
    fun nightsDetailsButtonVisible() =
            (hasNightsThisYear() || availablePoints > 0 || !isBasicMember) &&
                    noPointsVisible().not()

    fun noPointsVisible() = isBasicMember && availablePoints == 0 && hasNightsThisYear().not()

    private fun hasNightsThisYear(): Boolean =
            myAccountMemberRewardsMeterData.totalNightsThisYear > 0
}
