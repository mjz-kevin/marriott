package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.MyAccountAmbassadorSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.common.QrvUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubHeaderArcTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWalletItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWishlist
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view.WelcomeToTheProgramTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem

data class AccountHubState(
    val memberLevel: String? = null,
    val headerArcTile: AccountHubHeaderArcTileItem? = null,
    val ambassadorSupportInfo: AmbassadorSupportInfo? = null,
    val benefitsInfo: BenefitsInfo? = null,
    val promotionInfo: PromotionInfo? = null,
    val welcomeItems: List<WelcomeToTheProgramTileItem>? = null,
    val showWelcomeItemsLast: Boolean = false,
    val memberName: String = "",
    val designations: List<DesignationData> = emptyList(),
    val enrollmentDateText: String? = null,
    val isRefreshing: Boolean = false,
    val isDarkModeEnabled: Boolean = false,
    val showMemberTierExpirationMessage: Boolean = true,
    val accountHubWalletItem: AccountHubWalletItem = AccountHubWalletItem(),
    val userRewards: UserRewardsModel? = null,
    val customerSupportPhoneNo: String? = null,
    val accountHubWishlist: AccountHubWishlist? = null
)

data class MyAccountMemberRewardsMeterData(
        val totalNightsThisYear: Int,
        val nightsMeterMaxValue: Int,
        val currentLevelType: String,
        var hasAnimated: Boolean,
        val isNoPointsMember: Boolean,
        val memberTierMessage: String? = null
)

interface HeaderTile

data class RewardsInfo(
        val onboardingMessages: List<RewardsOnboardingMessage>? = null,
        val awardItems: List<AccountHubAwardsItem>? = null,
        val expiringRewardsCount: Int = 0
)

data class RewardsOnboardingMessage(
        @DrawableRes val icon: Int,
        @StringRes val title: Int,
        @StringRes val subtitle: Int
)

data class BenefitsInfo(
        val title: String,
        val accountHubBenefitsTiles: List<AccountHubBenefitsTileItem> = emptyList(),
)

data class QuickAccessItem(
        val type: Type,
        @DrawableRes val iconRes: Int,
        val title: String,
        val badge: String? = null
) {
    enum class Type {
        ACCOUNT_ACTIVITY,
        MY_REWARDS,
        MY_TRIPS,
        WISHLIST,
        CUSTOMER_SUPPORT
    }
}

data class AmbassadorSupportInfo(
        val anytimeSupportItem: AmbassadorConciergeAgentSupportHubItem?,
        val personalSupportItem: AmbassadorConciergeAgentSupportHubItem?,
        val legacySupportItems: List<MyAccountAmbassadorSupportHubItem>? = null,
        val title: String? = null
)

data class PromotionInfo(
        val newPromotions: List<PromotionTileItem>?,
        val registeredInProgressPromotions: List<RegisteredPromotionInProgressItem>?,
        val registeredNotInProgressPromotions: List<RegisteredPromotionNotInProgressItem>?,
        val activationMboxes: List<GenericItem>?
)

data class DesignationData(
        @DrawableRes val designationIcon: Int = Resources.ID_NULL,
        val designationTitle: String? = null,
        val designationPriority: QrvUtils.DesignationPriority = QrvUtils.DesignationPriority.NONE
)
