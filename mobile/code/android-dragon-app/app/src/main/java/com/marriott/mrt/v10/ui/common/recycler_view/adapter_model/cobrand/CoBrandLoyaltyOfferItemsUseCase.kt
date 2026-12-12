package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoBrandLoyaltyOfferItemsUseCase @Inject constructor(
    userRepository: UserRepository,
    private val coBrandRepository: CoBrandRepository,
) {

    private val userRewardsModelFlow = userRepository.rewards.observeUser().filterTerminalValues()

    suspend operator fun invoke(
        analytics: BaseAnalytics?,
        target: Any = TargetMbox.MyAccount.ACCOUNT_HUB_LOYALTY_OFFER,
    ): List<CoBrandLoyaltyOfferItem>? {
        val userRewardsModel = userRewardsModelFlow.first().value()
        val coBrandResponse = coBrandRepository.loadCoBrandContent(target)

        return when {
            coBrandResponse.isSuccess -> {
                coBrandResponse.value()?.let { coBrandModel ->
                    buildDEMItems(
                        model = coBrandModel,
                        userRewardsModel = userRewardsModel,
                        analytics = analytics,
                    )
                }
            }

            else -> null
        }
    }

    private fun buildDEMItems(
        model: DEMModel,
        userRewardsModel: UserRewardsModel?,
        analytics: BaseAnalytics?,
    ) = model.demContentList.map { demContent ->
        demContent.toCoBrandLoyaltyOfferItem(
            formattedUrl = demContent.destinationUrl,
            analytics = analytics,
            ribbonColorResourceId = userRewardsModel?.currentLevelType.getCoBrandLoyaltyOfferColor(),
            memberLevel = userRewardsModel?.currentLevelType,
            event = {},
        )
    }
}
