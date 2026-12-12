package com.marriott.mrt.v10.features.loyalty.celebration.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getBirthdayDrawable
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.common.main.MainViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MRTCelebrationViewModel @Inject constructor(
        userRepository: UserRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val celebrationRepository: CelebrationRepository,
        private val mrtCelebrationAnalytics: MRTCelebrationAnalytics
) : MarriottBaseViewModel<MRTCelebrationViewState, MRTCelebrationEvents>(mrtCelebrationAnalytics) {

    private val userInfoFlow = userRepository.userInfo.observeUser().filterSuccessfulValues()
    private val userRewardsFlow = userRepository.rewards.observeUser().filterSuccessfulValues()
    private var currentEliteLifeTimeLevel: String? = ""
    private var celebrationTypeValue: String = ""
    private var userRewardsModel: UserRewardsModel? = null

    override fun buildInitialState(): MRTCelebrationViewState {
        return MRTCelebrationViewState()
    }

    /**
     * Function to update UI Not done in init because UI changes based
     * on type of celebration
     */
    fun setCelebrationType(celebrationType: String) {
        celebrationTypeValue = celebrationType
        viewModelScope.launch {
            val userInfoModel = userInfoFlow.first()
            userRewardsModel = userRewardsFlow.first()
            mrtCelebrationAnalytics.trackState(celebrationTypeValue)
            when (celebrationTypeValue) {
                MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> displayBirthdayCelebration(
                        userInfoModel,
                        userRewardsModel
                )

                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name -> displayLifetimeAchievementCelebration(
                        userInfoModel,
                        userRewardsModel
                )
            }
        }
    }

    /**
     * Based on LifeTime Elite Level (i.e. based on either eliteLifeTimeLevelCode
     * or eliteLifeTimeLevelDescription)  returning necessary animation json file
     *
     * @return -> Animation json file stored in Raw folder
     */
    fun getRawAnimationFileBasedOnEliteLevel() =
            when (currentEliteLifeTimeLevel) {
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                mrtContentResolver.getString(
                        R.string.LIFETIME_SILVER_ELITE
                ) -> R.raw.silver_member_celebration_confetti_10

                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                mrtContentResolver.getString(
                        R.string.LIFETIME_GOLD_ELITE
                ) -> R.raw.gold_member_celebration_confetti_10

                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                mrtContentResolver.getString(
                        R.string.LIFETIME_PLATINUM_ELITE
                ) -> R.raw.platinum_member_celebration_confetti_10

                else -> R.raw.titanium_member_celebration_confetti_10
            }

    /** Set the birthday shown flag to true */
    fun setIsBirthdayCelebrationShown() {
        celebrationRepository.saveBirthdayCelebrationShownYear(
                Calendar.getInstance().get(Calendar.YEAR)
        )
    }

    /** Navigate back to previous screen */
    fun onClickClose() {
        sendEvent(MRTCelebrationEvents.NavigateBack)
    }

    // Navigate to Actionable share Screen
    fun onClickShare() {
        sendEvent(MRTCelebrationEvents.NavigateToShare(celebrationTypeValue))
    }

    /**
     * Click action for the button at the bottom of the screen Based on
     * Celebration type navigating to respective screen
     */
    fun onClickButton() {
        when (celebrationTypeValue) {
            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> {
                mrtCelebrationAnalytics.trackExploreHotelsClick()
                sendEvent(MRTCelebrationEvents.NavigateToExploreHotels)
            }

            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name -> {
                viewModelScope.launch {
                    val levelCode = userRewardsFlow.first().currentLevelType
                    mrtCelebrationAnalytics.trackAccountDetailsNavigation()
                    sendEvent(MRTCelebrationEvents.NavigateToBenefitsFragment(levelCode))
                }
            }
        }
    }

    private fun displayBirthdayCelebration(
            userInfoModel: UserInfoModel,
            userRewardsModel: UserRewardsModel?
    ) {
        updateState {
            copy(
                    memberName = userInfoModel.givenName.plus(","),
                    celebrationImage = getBirthdayDrawable(
                            userRewardsModel?.currentLevelType.toString()
                    ),
                    celebrationTitle = mrtContentResolver.getString(
                            R.string.CELEBRATORY_MOMENT_BIRTHDAY_SUBHEADER
                    ),
                    celebrationDescription = mrtContentResolver.getString(R.string.CELEBRATORY_MOMENT_BIRTHDAY_PART_ONE_BODY),
                    buttonText = R.string.CELEBRATORY_MOMENT_BIRTHDAY_BUTTON_TITLE,
                    animationRes = R.raw.birthday_celebration_confetti_animation_10
            )
        }
    }

    private fun displayLifetimeAchievementCelebration(
            userInfoModel: UserInfoModel,
            userRewardsModel: UserRewardsModel?
    ) {
        mrtCelebrationAnalytics.trackUpdatedLevel()
        currentEliteLifeTimeLevel =
                if (userRewardsModel?.eliteLifeTimeLevelCode.isNullOrEmpty()) userRewardsModel?.currentLevelTypeDescription else userRewardsModel?.eliteLifeTimeLevelDescription
        val descriptionText = String.format(
                mrtContentResolver.getString(R.string.CELEBRATORY_MOMENT_LIFETIME_BODY),
                getEliteDescriptionText(userRewardsModel?.currentLevelType.toString())
        )
        updateState {
            copy(
                    memberName = userInfoModel.givenName,
                    celebrationImage = getLifetimeLevelDrawableImage(
                            userRewardsModel?.eliteLifetimeCode
                    ),
                    celebrationTitle = String.format(
                            mrtContentResolver.getString(
                                    R.string.CELEBRATORY_MOMENT_LIFETIME_SUBHEADER
                            ),
                            currentEliteLifeTimeLevel
                    ),
                    celebrationDescription = descriptionText,
                    buttonText = R.string.EXPLORE_YOUR_BENEFITS,
                    animationRes = getRawAnimationFileBasedOnEliteLevel()
            )
        }
    }

    private fun getEliteDescriptionText(levelType: String) =
            when (levelType) {
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER -> mrtContentResolver.getString(
                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
                )

                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER -> mrtContentResolver.getString(
                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
                )

                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER -> mrtContentResolver.getString(
                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
                )

                else -> mrtContentResolver.getString(
                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
                )
            }

    private fun getLifetimeLevelDrawableImage(eliteLifetimeLevelCode: String?) =
            when (eliteLifetimeLevelCode) {
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER -> R.drawable.ic_lifetime_gold_elite_celebration_10
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER -> R.drawable.ic_lifetime_platinum_elite_celebration_10
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.ic_lifetime_titanium_elite_celebration_10
                else -> R.drawable.ic_lifetime_silver_elite_celebration_10
            }
}
