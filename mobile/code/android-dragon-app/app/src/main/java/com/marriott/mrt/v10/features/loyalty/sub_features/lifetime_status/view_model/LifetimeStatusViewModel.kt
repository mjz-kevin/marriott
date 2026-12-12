package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LifetimeStatusViewModel @Inject constructor(
        userRepository: UserRepository,
        lookupsRepository: LookupsRepository,
        private val lifetimeStatusAnalytics: LifetimeStatusAnalytics,
        private val mrtContentResolver: MRTContentResolver
) : MarriottBaseViewModel<LifetimeStatusViewState, LifetimeStatusEvents>(lifetimeStatusAnalytics) {

    private val rewardsFlow = userRepository.rewards.observeUser().filterTerminalValues()

    private val lookupsFlow = lookupsRepository.rewardLevelTypes.observeLookup().filterTerminalValues()

    init {
        viewModelScope.launch {

            val rewardsModel = rewardsFlow.first().value()
            val lookUpsModel = lookupsFlow.first().value()
            updateState {
                copy(
                        screenTitle = getScreenTitle(rewardsModel),
                        nextTierText = getNextTierText(
                                rewardsModel?.eliteLifetimeCode
                        ),
                        isNextTierTextVisible = isNextTierTextVisible(
                                rewardsModel?.eliteLifetimeCode.getOrDefault()
                        ),
                        yearsProgressText = getYearsProgressText(rewardsModel?.eliteLifetimeCode),
                        eliteLifetimeCode = rewardsModel?.eliteLifetimeCode.getOrDefault(),
                        nightsStayed = rewardsModel?.totalLifeTimeNights.getOrDefault(),
                        totalNights = getRequiredNightsForNextLevel(
                                getNextLifetimeLevel(rewardsModel?.eliteLifetimeCode),
                                rewardsModel?.totalLifeTimeNights.getOrDefault(),
                                lookUpsModel
                        ),
                        currentLifeTimeYears = getCurrentLevelLifetimeYears(rewardsModel),
                        totalYears = getNextLevelTenure(rewardsModel),
                        silverGoldPlatinumYears = getSilverGoldPlatinumYears(
                                rewardsModel,
                                RewardLevelTypes.ELITE_SILVER_TENURE
                        ).toString(),
                        goldPlatinumYears = getSilverGoldPlatinumYears(
                                rewardsModel,
                                RewardLevelTypes.ELITE_GOLD_TENURE
                        ).toString(),
                        platinumYears = getSilverGoldPlatinumYears(
                                rewardsModel,
                                RewardLevelTypes.ELITE_PLATINUM_TENURE
                        ).toString(),
                        isNightsLimitTextViewVisible = rewardsModel?.totalLifeTimeNights.getOrDefault() != getRequiredNightsForNextLevel(
                                getNextLifetimeLevel(rewardsModel?.eliteLifetimeCode), rewardsModel?.totalLifeTimeNights.getOrDefault(), lookUpsModel
                        ),
                        isYearsLimitTextViewVisible = getCurrentLevelLifetimeYears(rewardsModel) != getNextLevelTenure(rewardsModel),
                )
            }
        }

    }

    override fun buildInitialState(): LifetimeStatusViewState {
        return LifetimeStatusViewState()
    }

    fun onShareClicked() = sendEvent(LifetimeStatusEvents.NavigateShareFragment)

    private fun getScreenTitle(userRewardsModel: UserRewardsModel?): String {
        return if (hasAchievedLifeTimeLevel(userRewardsModel?.eliteLifetimeCode.getOrDefault())) {
            userRewardsModel?.eliteLifeTimeLevel.getOrDefault()
        } else {
            mrtContentResolver.getString(
                    R.string.NIGHTS_DETAIL_LIFETIME_STATUS
            )
        }
    }

    private fun isNextTierTextVisible(code: String): Boolean {
        return when (code) {
            LevelType.PLATINUM_LIFETIME_MEMBER, LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> false
            else -> true
        }
    }

    private fun getNextLifetimeLevel(currentLifetimeLevel: String?): String {
        return when (currentLifetimeLevel) {
            LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER -> LevelType.SILVER_LIFETIME_MEMBER
            LevelType.SILVER_LIFETIME_MEMBER -> LevelType.GOLD_LIFETIME_MEMBER
            LevelType.GOLD_LIFETIME_MEMBER -> LevelType.PLATINUM_LIFETIME_MEMBER
            LevelType.PLATINUM_LIFETIME_MEMBER -> LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
            else -> LevelType.SILVER_LIFETIME_MEMBER
        }
    }

    private fun getNextTierText(currentLifetimeLevel: String?): String {
        val nextLevel = getNextLifetimeLevel(currentLifetimeLevel)
        val lifeTimeLevelValue = getLifeTimeLevelFromCode(nextLevel)
        return if (lifeTimeLevelValue != 0) {
            String.format(
                    mrtContentResolver.getString(R.string.YOURE_ON_YOUR_WAY_TO_NEXT_LEVEL_REWARDS_FORMAT),
                    mrtContentResolver.getString(
                            lifeTimeLevelValue
                    )
            )
        } else {
            return "0"
        }

    }

    private fun getYearsProgressText(currentLifetimeLevelCode: String?): Int {
        return when (currentLifetimeLevelCode) {
            LevelType.SILVER_LIFETIME_MEMBER -> R.string.YEARS_AS_GOLD_ELITE_TITLE
            LevelType.GOLD_LIFETIME_MEMBER -> R.string.YEARS_AS_PLATINUM_ELITE_TITLE
            LevelType.PLATINUM_LIFETIME_MEMBER -> R.string.YEARS_AS_PLATINUM_ELITE_TITLE
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.string.YEARS_AS_TITANIUM_ELITE_TITLE
            else -> R.string.YEARS_AS_SILVER_ELITE_TITLE
        }
    }

    private fun getLifeTimeLevelFromCode(code: String): Int {
        return when (code) {
            LevelType.SILVER_LIFETIME_MEMBER -> R.string.LIFETIME_SILVER_ELITE
            LevelType.GOLD_LIFETIME_MEMBER -> R.string.LIFETIME_GOLD_ELITE
            LevelType.PLATINUM_LIFETIME_MEMBER -> R.string.LIFETIME_PLATINUM_ELITE
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.string.LIFETIME_PLATINUM_ELITE
            else -> R.string.NIGHTS_DETAIL_LIFETIME_STATUS
        }
    }

    private fun getRequiredNightsForNextLevel(
            nextLifetimeLevel: String,
            nightsStayed: Int,
            lookUpsResponseModel: LookupModel?
    ): Int {
        lookUpsResponseModel?.dataItemList?.forEach { dataItem ->
            if (nextLifetimeLevel.equals(dataItem.code, true)) {
                if (dataItem.nightsRequired?.toInt() == 0) {
                    return nightsStayed
                }
                return (dataItem.nightsRequired ?: "0").toInt()
            }
        }

        return 0
    }

    private fun getCurrentLevelLifetimeYears(userRewardsModel: UserRewardsModel?): Int {
        var currentLevelLifetimeYears = IntegerConstants.INDEX_ZERO
        if (userRewardsModel?.eliteTenure?.tenureDetailsList?.isNotEmpty() == true) {
            val eliteTenure: String =
                    getNextEliteTenureCodeFromCurrentLifeTimeCode(userRewardsModel.eliteLifetimeCode)
            for (detail in userRewardsModel.eliteTenure.tenureDetailsList) {
                if (eliteTenure.equals(detail?.code, true)) {
                    currentLevelLifetimeYears = detail?.years ?: 0
                    break
                }
            }
        }
        return currentLevelLifetimeYears
    }

    /**
     * This function provides the tenure for next elite member level
     * taking in currentLifeTimeLevel
     *
     * @param currentLifeTimeCode - CurrentLifetimeLevel passed in as a
     *     parameter to check nextLifeTimeLevel
     * @return elite tenure in String for nextLifeTimeLevel
     */
    private fun getNextEliteTenureCodeFromCurrentLifeTimeCode(currentLifeTimeCode: String): String {
        return when (currentLifeTimeCode) {
            LevelType.SILVER_LIFETIME_MEMBER -> RewardLevelTypes.ELITE_GOLD_TENURE
            LevelType.GOLD_LIFETIME_MEMBER -> RewardLevelTypes.ELITE_PLATINUM_TENURE
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER, LevelType.PLATINUM_LIFETIME_MEMBER -> RewardLevelTypes.ELITE_PLATINUM_TENURE
            else -> RewardLevelTypes.ELITE_SILVER_TENURE
        }
    }

    private fun getNextLevelTenure(userRewardsModel: UserRewardsModel?): Int {
        return when (userRewardsModel?.eliteLifetimeCode) {
            LevelType.SILVER_LIFETIME_MEMBER -> IntegerConstants.INDEX_SEVEN
            LevelType.GOLD_LIFETIME_MEMBER -> IntegerConstants.INDEX_TEN
            LevelType.PLATINUM_LIFETIME_MEMBER, LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> getCurrentLevelLifetimeYears(
                    userRewardsModel
            )

            else -> IntegerConstants.INDEX_FIVE
        }
    }

    private fun getSilverGoldPlatinumYears(
            rewardsModel: UserRewardsModel?,
            rewardType: String
    ): Int {
        rewardsModel?.eliteTenure?.tenureDetailsList?.forEach { details ->
            if (details?.years != null && details.code.equals(rewardType, true)) {
                return details.years
            }
        }

        return 0
    }

    private fun hasAchievedLifeTimeLevel(currentLifeTimeLevel: String): Boolean {
        return when (currentLifeTimeLevel) {
            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> true

            else -> false
        }
    }

    fun onBackClicked() = sendEvent(LifetimeStatusEvents.NavigateBackEvent)

    fun onGotItThanksClicked() {
        lifetimeStatusAnalytics.trackDoneButtonClick()
        sendEvent(LifetimeStatusEvents.NavigateBackEvent)
    }
}
