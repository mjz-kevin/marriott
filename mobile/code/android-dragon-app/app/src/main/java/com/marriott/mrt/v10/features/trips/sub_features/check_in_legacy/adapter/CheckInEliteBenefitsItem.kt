package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.setDrawableBackground
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.databinding.NomadItemCheckInEliteBenefitsOld10Binding
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelTypeImageId
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel

/**
 * This class displays the User's elite benefits on CheckIn Page
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInEliteBenefitsItem(
        tripDetailsModel: TripDetailsModel,
        userRewardsModel: UserRewardsModel,
        propertyInfoModel: PropertyInfoModel,
        configModel: ConfigModel,
        contentResolver: MRTContentResolver,
        tripsContentProvider: TripsContentProvider,
        isWelcomeGiftMessageV2Enabled: Boolean
) : GenericItem() {

    private val rewardsLevel =
            RewardLevelTypes.getRewardsLevel(userRewardsModel.currentLevelType)

    /**
     * Identifies the background based on member Rewards level
     */
    private val benefitColor = userRewardsModel.currentLevelType.findRewardLevelTypeImageId()

    val welcomeGiftMessage: String? = tripsContentProvider.getWelcomeGiftMessage(
            tripDetails = tripDetailsModel,
            userRewards = userRewardsModel,
            propertyInfo = propertyInfoModel,
            configModel = configModel,
            isWelcomeGiftMessageV2Enabled = isWelcomeGiftMessageV2Enabled
    )

    val showLateCheckOut: Boolean = TripUtils.isLateCheckoutEligible(
            userRewards = userRewardsModel,
            propertyInfo = propertyInfoModel,
            config = configModel,
            tripDetails = tripDetailsModel
    )

    val showArrivalGift: Boolean = !welcomeGiftMessage.isNullOrEmpty()

    val showComplimentaryUpgrade: Boolean =
            TripUtils.isComplimentaryUpgradeEligible(
                    tripDetails = tripDetailsModel,
                    userRewards = userRewardsModel,
                    propertyInfo = propertyInfoModel,
                    configModel = configModel
            )

    val eliteBenefitsTitle = when (RewardLevelTypes.RewardsLevels.valueOf(rewardsLevel.toString())) {
        RewardLevelTypes.RewardsLevels.GOLD -> R.string.STAY_CHECK_IN_ELITE_GOLD_BENEFITS_TITLE
        RewardLevelTypes.RewardsLevels.PLATINUM -> R.string.STAY_CHECK_IN_ELITE_PLATINUM_BENEFITS_TITLE
        RewardLevelTypes.RewardsLevels.TITANIUM -> R.string.STAY_CHECK_IN_ELITE_TITANIUM_BENEFITS_TITLE
        RewardLevelTypes.RewardsLevels.AMBASSADOR -> R.string.STAY_CHECK_IN_ELITE_AMBASSADOR_BENEFITS_TITLE
        else -> R.string.text_empty_string
    }

    val lateCheckoutMessage: String =
            when (RewardLevelTypes.RewardsLevels.valueOf(rewardsLevel.toString())) {
                RewardLevelTypes.RewardsLevels.GOLD -> contentResolver.getString(
                        R.string.STAY_CHECK_IN_BENEFITS_GOLD_LCO_MESSAGE
                )

                RewardLevelTypes.RewardsLevels.PLATINUM -> contentResolver.getString(
                        R.string.STAY_CHECK_IN_BENEFITS_PLAT_LCO_MESSAGE
                )

                RewardLevelTypes.RewardsLevels.TITANIUM -> contentResolver.getString(
                        R.string.STAY_CHECK_IN_BENEFITS_PLAT_PREMIER_LCO_MESSAGE
                )

                RewardLevelTypes.RewardsLevels.AMBASSADOR -> contentResolver.getString(
                        R.string.STAY_CHECK_IN_BENEFITS_PLAT_PREMIER_AMB_LCO_MESSAGE
                )

                else -> contentResolver.getString(R.string.text_empty_string)
            }

    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_elite_benefits_old_10

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? NomadItemCheckInEliteBenefitsOld10Binding).let {
            // The color must be set here within bindVariables
            // or it will not display correctly
            it?.checkInEliteBackground?.setDrawableBackground(benefitColor)
        }
    }

    /**
     * Validates if the user has any benefits. The user can have a qualifying
     * member level and still not have any benefits
     */
    fun hasNoEliteBenefits() = welcomeGiftMessage.isNullOrEmpty() &&
            !showLateCheckOut &&
            !showComplimentaryUpgrade
}
