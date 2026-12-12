package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInConfirmationEliteBenefitsItem(
        tripDetailsModel: TripDetailsModel,
        userRewardsModel: UserRewardsModel,
        propertyInfoModel: PropertyInfoModel,
        configModel: ConfigModel,
        tripsContentProvider: TripsContentProvider,
        isWelcomeGiftMessageV2Enabled: Boolean
) : GenericItem() {

    private val rewardsLevel = RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType)

    val rewardsLevelColor = userRewardsModel.currentLevelType.findRewardLevelColorByCode()
    val checkInConfirmationBenefitsLevel = userRewardsModel.currentLevelTypeDescription

    val bonusPointsMessage = when (rewardsLevel) {
        RewardLevelTypes.RewardsLevels.SILVER -> R.string.SILVER_MEMBER_LINE_TEXT_1
        RewardLevelTypes.RewardsLevels.GOLD -> R.string.GOLD_MEMBER_LINE_TEXT_1
        RewardLevelTypes.RewardsLevels.PLATINUM -> R.string.PLATINUM_MEMBER_LINE_TEXT_1
        RewardLevelTypes.RewardsLevels.TITANIUM,
        RewardLevelTypes.RewardsLevels.AMBASSADOR -> R.string.AMBASSADOR_MEMBER_LINE_TEXT_3

        else -> R.string.text_empty_string
    }

    val wifiBenefitsMessage = when (rewardsLevel) {
        RewardLevelTypes.RewardsLevels.BASIC,
        RewardLevelTypes.RewardsLevels.SILVER -> R.string.STAY_CHECK_IN_CONFIRMATION_ELITE_BENEFITS_HIGH_SPEED_WIFI_TEXT

        else -> R.string.STAY_CHECK_IN_CONFIRMATION_ELITE_BENEFITS_WIFI_TEXT
    }

    val welcomeGiftMessage: String? = tripsContentProvider.getWelcomeGiftMessage(
            tripDetails = tripDetailsModel,
            userRewards = userRewardsModel,
            propertyInfo = propertyInfoModel,
            configModel = configModel,
            isWelcomeGiftMessageV2Enabled = isWelcomeGiftMessageV2Enabled
    )

    val showWelcomeGiftIcon = !welcomeGiftMessage.isNullOrEmpty()

    val showBonusPoints = rewardsLevel != RewardLevelTypes.RewardsLevels.BASIC

    val showPriorityLateCheckout = TripUtils.isPriorityLateCheckoutEligible(
            userRewards = userRewardsModel,
            propertyInfo = propertyInfoModel,
            config = configModel,
            tripDetails = tripDetailsModel
    )

    val showComplimentaryUpgrade = TripUtils.isComplimentaryUpgradeEligible(
            tripDetails = tripDetailsModel,
            userRewards = userRewardsModel,
            propertyInfo = propertyInfoModel,
            configModel = configModel
    )

    override fun getLayoutId(): Int =
            R.layout.nomad_item_check_in_confirmation_elite_benefits_item_old_10
}
