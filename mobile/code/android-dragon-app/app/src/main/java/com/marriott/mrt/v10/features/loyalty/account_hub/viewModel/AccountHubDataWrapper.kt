package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox

/**
 * A data class to hold results of various data loaded by all the api hits in this screen.
 */
data class AccountHubDataWrapper(
        val name: String? = null,
        val country: String? = null,
        val city: String? = null,
        val level: String? = null,
        val levelCode: String? = null,
        val levelType: String? = null,
        val points: Int = 0,
        val rewardsNumber: String? = null,
        val totalNightsThisYear: Int = 0,
        val daysSinceJoining: Int? = null,
        val promotionId: String? = null,
        val userRewards: UserRewardsModel? = null,
        val userPromotions: UserPromotionsModel? = null
) {
    /**
     * function to get DEM Target Params based on the current data in the DataWrapper for Loyalty Activation MBOX
     */
    fun getLoyaltyActivationDEMTargetNames() =
            listOf(
                    DEMParameter.Builder()
                            .setMbox(TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_ACTIVATION)
                            .addTargetParams(daysSinceJoining, userRewards, promotionId)
                            .addPromotionsParams(userPromotionsModel = userPromotions)
                            .addParams()
                            .build()
            )

    private fun DEMParameter.Builder.addParams(): DEMParameter.Builder = apply {
        addTargetProperty(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_CITY,
                city.orEmpty()
        )
        addTargetProperty(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                country.orEmpty()
        )
    }
}
