package com.marriott.mrt.v10.core.repositories.earn_redeem

import androidx.annotation.RawRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.persistence.models.config.EarnRedeemConfigModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemExperiencesDetailsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemStaysHeroItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemStaysResponse
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.QuickWaysToEarnOrRedeemRewardsInReachItemData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * EarnRedeemRepository provides data to Earn and Redeem
 * through EarnPoints or RedeemPoints models.
 *
 * @param demContentRepository
 * @param wishlistRepository
 */
class EarnRedeemRepository @Inject constructor(
        private val demContentRepository: DEMContentRepository,
        private val wishlistRepository: WishlistRepository
) {
    suspend fun getTargetMBoxData(
            model: EarnRedeemPointsModel
    ): Flow<LoadingState<List<DEMModel>>> =
            getDEMContent(model.targetMBoxKeys)

    fun getQuickEarnOrRewardsInReachData(
            model: EarnRedeemPointsModel,
            earnRedeemConfigModel: EarnRedeemConfigModel,
            isUSMember: Boolean
    ): List<QuickWaysToEarnOrRedeemRewardsInReachItemData> {
        val partnerPointsProgramModel = if (model is EarnPointsModel) {
            earnRedeemConfigModel.earnPointsProgramModel
        } else {
            earnRedeemConfigModel.redeemPointsProgramModel
        }
        var data = partnerPointsProgramModel?.let { model.getQuickEarnOrRewardsInReachData(it) }
        if (isUSMember.not()) {
            data = data?.filter { it.forUSMemberOnly.not() }
        }
        return data ?: emptyList()
    }

    fun getStaysHeroItemsData(model: EarnRedeemPointsModel) =
            processStaysJsonFile(model.staysJsonFile)

    fun getStaysExperiencesData(
            model: EarnRedeemPointsModel,
            rewardLevelColorCode: Int
    ): List<EarnRedeemExperiencesDetailsItem> {
        return model.getStaysExperiencesData(rewardLevelColorCode)
    }

    fun getMoreTravelData(model: EarnRedeemPointsModel) =
            model.getMoreTravelData()

    fun getMoreSectionData(model: EarnRedeemPointsModel) =
            model.getMoreSectionData()

    fun getMoreShoppingData(
            model: EarnRedeemPointsModel,
            userRewardsLevelColorCode: Int,
            isUsMember: Boolean
    ) = model.getMoreShoppingData(userRewardsLevelColorCode, isUsMember)

    fun getWishListData() =
            wishlistRepository.userWishlist.observeUserWishlist()

    private suspend fun getDEMContent(
            keys: List<String>
    ): Flow<LoadingState<List<DEMModel>>> {
        val demParams = buildList {
            keys.forEach {
                add(
                        DEMParameter.Builder()
                                .setMbox(it)
                                .build()
                )
            }
        }
        return demContentRepository.fetchDynamicContent(demParams)
    }

    private fun processStaysJsonFile(@RawRes resId: Int): List<EarnRedeemStaysHeroItem>? {
        val staysResponse = ResourceUtils.readJsonResourceFile(
                MainApplication.getInstance(),
                resId,
                EarnRedeemStaysResponse::class.java
        )
        return staysResponse?.lineupItems?.first()?.sourceContent?.map { staysHeroItem ->
            staysHeroItem.copy(imageURL = staysHeroItem.imageURL?.toDefaultBaseUrlIfNeeded())
        }
    }
}
