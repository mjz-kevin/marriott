package com.marriott.mrt.v10.features.loyalty.celebration.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.main.MainViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationEliteLevelItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationHeaderItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationMarriottBonvoyItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeCelebrationViewModel @Inject constructor(
        userRepository: UserRepository,
        celebrationRepository: CelebrationRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val mrtCelebrationAnalytics: MRTCelebrationAnalytics,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<WelcomeCelebrationViewState, WelcomeCelebrationEvents>(
        mrtCelebrationAnalytics
) {

    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()
    private val rewards = userRepository.rewards.observeUser().filterTerminalValues()
    private val isJoiningFromTrips: Boolean = celebrationRepository.getIsNewJoinerFromTrips()
    private var celebrationType: String = ""
    private var rewardsLevel: RewardLevelTypes.RewardsLevels = RewardLevelTypes.RewardsLevels.BASIC
    private var isMGPLocationSearchRedesignEnabled: Boolean = false

    override fun buildInitialState(): WelcomeCelebrationViewState = WelcomeCelebrationViewState()

    fun setCelebrationTypeAndUpdateUI(type: String) {
        celebrationType = type
        mrtCelebrationAnalytics.trackState(celebrationType)
        viewModelScope.launch {
            val userInfoModel = userInfo.first()
            val rewardsModel = rewards.first()
            val levelTypeCode = rewardsModel.value()?.currentLevelType
            val levelTypeDescription = rewardsModel.value()?.currentLevelTypeDescription
            val nextTypeLevelDescription = rewardsModel.value()?.nextLevelTypeDescription

            isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )

            val buttonText =
                    when (celebrationType) {
                        MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> {
                            if (isJoiningFromTrips) {
                                mrtContentResolver.getString(
                                        R.string.BOOK_A_TRIP_BUTTON_TITLE
                                )
                            } else {
                                mrtContentResolver.getString(R.string.EXPLORE_HOTELS)
                            }
                        }

                        MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name,
                        MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> mrtContentResolver.getString(
                                R.string.EXPLORE_YOUR_BENEFITS
                        )

                        else -> null
                    }

            val rewardsNumberAda = listOf(
                    mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER),
                    rewardsModel.value()?.rewardsNumber
            ).joinToString()

            if (levelTypeCode != null) {
                rewardsLevel = RewardLevelTypes.getRewardsLevel(levelTypeCode)
            }

            val animationResource = when (celebrationType) {
                MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> R.raw.basic_member_celebration_confetti_10
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name,
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> getRawAnimationFileBasedOnEliteLevel()
                else -> null
            }

            updateState {
                copy(
                        buttonText = buttonText,
                        celebrationList = getCelebrationList(
                                userInfoModel.value()?.getUserFirstName(),
                                rewardsModel.value()?.rewardsNumber,
                                rewardsNumberAda,
                                levelTypeCode,
                                levelTypeDescription,
                                nextTypeLevelDescription
                        ),
                        animationRes = animationResource
                )
            }
        }
    }

    // Navigate back to previous screen
    fun onClickClose() {
        sendEvent(WelcomeCelebrationEvents.NavigateBack)
    }

    // Navigate to Actionable share Screen
    fun onClickShare() {
        sendEvent(WelcomeCelebrationEvents.NavigateToShare(celebrationType))
    }

    // Navigate to Booking, Search Location or My Account screen based on the celebrationType
    fun onClickExploreHotels() {
        if (celebrationType == MainViewModel.CelebrationTypes.WELCOME_JOIN.name) {
            mrtCelebrationAnalytics.trackExploreHotelsClick()
            if (isJoiningFromTrips) {
                sendEvent(
                        WelcomeCelebrationEvents.NavigateToBookATrip(
                                isMGPLocationSearchRedesignEnabled
                        )
                )
            } else {
                sendEvent(WelcomeCelebrationEvents.NavigateToExploreHotels)
            }
        } else {
            viewModelScope.launch {
                val levelCode =
                        rewards.first().value()?.currentLevelType ?: LevelType.BASIC_MRD_MEMBER
                mrtCelebrationAnalytics.trackAccountDetailsNavigation()
                sendEvent(WelcomeCelebrationEvents.NavigateToBenefits(levelCode))
            }
        }
    }

    private fun getCelebrationList(
            givenName: String?,
            rewardsNumber: String?,
            rewardsNumberAda: String,
            levelTypeCode: String?,
            levelTypeDescription: String?,
            nextTypeLevelDescription: String?
    ): List<WelcomeCelebrationItem> {
        val celebrationList: MutableList<WelcomeCelebrationItem> = ArrayList()
        celebrationList.add(
                WelcomeCelebrationHeaderItem(
                        rewardsNumber,
                        rewardsNumberAda,
                        givenName,
                        givenName.plus(","),
                        getHeaderText(levelTypeDescription),
                        getLevelDescription(levelTypeDescription),
                        getBackgroundDrawable(levelTypeCode)
                )
        )
        val benefitsIconsList = levelTypeCode?.let { getBenefitsIcons(it) }
        val benefitsMessages = levelTypeCode?.let { getBenefits(it) }

        when (celebrationType) {
            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name -> {
                if (!benefitsIconsList.isNullOrEmpty() && !benefitsMessages.isNullOrEmpty()) {
                    celebrationList.add(
                            WelcomeCelebrationEliteLevelItem(
                                    benefitsIconsList[0],
                                    benefitsMessages[0],
                                    benefitsIconsList[1],
                                    benefitsMessages[1],
                                    benefitsIconsList[2],
                                    benefitsMessages[2]
                            )
                    )
                }
                mrtCelebrationAnalytics.trackUpdatedLevel()
            }

            MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> {
                mrtCelebrationAnalytics.trackState(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
                celebrationList.add(
                        WelcomeCelebrationMarriottBonvoyItem(
                                mrtContentResolver.getString(
                                        R.string.CELEBRATORY_MOMENT_WELCOME_PART_ONE_BODY
                                ),
                                mrtContentResolver.getString(
                                        R.string.CELEBRATORY_MOMENT_WELCOME_PART_TWO_BODY
                                )
                        )
                )
            }

            else -> {
                levelTypeCode?.let {
                    celebrationList.add(
                            WelcomeCelebrationMarriottBonvoyItem(
                                    if (RewardLevelTypes.getRewardsLevel(
                                                it
                                        ) == RewardLevelTypes.RewardsLevels.AMBASSADOR
                                    ) {
                                        mrtContentResolver.getString(
                                                R.string.CELEBRATORY_MOMENT_RENEWING_TOP_LEVEL_BODY,
                                                levelTypeDescription.getOrDefault()
                                        )
                                    } else {
                                        mrtContentResolver.getString(
                                                R.string.CELEBRATORY_MOMENT_RENEWING_BODY,
                                                levelTypeDescription.getOrDefault(),
                                                nextTypeLevelDescription.getOrDefault()
                                        )
                                    },
                                    null
                            )
                    )
                    if (!benefitsIconsList.isNullOrEmpty() && !benefitsMessages.isNullOrEmpty()) {
                        celebrationList.add(
                                WelcomeCelebrationEliteLevelItem(
                                        benefitsIconsList[0],
                                        benefitsMessages[0],
                                        benefitsIconsList[1],
                                        benefitsMessages[1],
                                        benefitsIconsList[2],
                                        benefitsMessages[2]
                                )
                        )
                    }
                }
            }
        }
        return celebrationList
    }

    private fun getHeaderText(levelTypeDescription: String?) =
            if (celebrationType == MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name) {
                String.format(
                        mrtContentResolver.getString(
                                R.string.CELEBRATORY_MOMENT_RENEWING_SUBHEADER
                        ),
                        levelTypeDescription
                )
            } else {
                String.format(
                        mrtContentResolver.getString(
                                R.string.CELEBRATORY_MOMENT_WELCOME_PART_ONE_SUBHEADER
                        ),
                        levelTypeDescription
                )
            }

    private fun getLevelDescription(levelTypeDescription: String?) =
            if (celebrationType == MainViewModel.CelebrationTypes.WELCOME_JOIN.name) {
                mrtContentResolver.getString(
                        R.string.MARRIOTT_PREFERRED_PROGRAM_TITLE
                )
            } else {
                levelTypeDescription.getOrDefault()
            }

    private fun getBackgroundDrawable(levelTypeCode: String?) =
            if (celebrationType == MainViewModel.CelebrationTypes.WELCOME_JOIN.name) {
                R.drawable.ic_member_card_basic_10
            } else {
                getCardBackground(RewardLevelTypes.getRewardsLevel(levelTypeCode.getOrDefault()))
            }

    private fun getCardBackground(rewardsLevel: RewardLevelTypes.RewardsLevels) =
            when (rewardsLevel) {
                RewardLevelTypes.RewardsLevels.SILVER -> {
                    R.drawable.ic_member_card_silver_10
                }

                RewardLevelTypes.RewardsLevels.GOLD -> {
                    R.drawable.ic_member_card_gold_10
                }

                RewardLevelTypes.RewardsLevels.PLATINUM -> {
                    R.drawable.ic_member_card_platinum_10
                }

                RewardLevelTypes.RewardsLevels.TITANIUM -> {
                    R.drawable.ic_member_card_titanium_10
                }

                RewardLevelTypes.RewardsLevels.AMBASSADOR -> {
                    R.drawable.ic_member_card_ambassador_10
                }

                else -> R.drawable.ic_member_card_basic_10
            }

    private fun getBenefits(levelTypeCode: String): List<String> =
            when (RewardLevelTypes.getRewardsLevel(levelTypeCode)) {
                RewardLevelTypes.RewardsLevels.SILVER -> {
                    listOf(
                            mrtContentResolver.getString(R.string.ENJOY_PRIORITY_LATE_CHECKOUT),
                            mrtContentResolver.getString(R.string.EARN_10_MORE_POINTS_ON_STAY),
                            mrtContentResolver.getString(R.string.ENJOY_FREE_WIFI_MEMBER_RATES)
                    )
                }

                RewardLevelTypes.RewardsLevels.GOLD -> {
                    listOf(
                            mrtContentResolver.getString(
                                    R.string.YOU_ARE_ELIGIBLE_ENHANCE_ROOM_UPGRADE
                            ),
                            mrtContentResolver.getString(R.string.EARN_25PC_MORE_POINTS_ON_STAY),
                            mrtContentResolver.getString(
                                    R.string.YOU_GET_2PM_LATE_CHECKOUT_IF_AVAILABLE
                            )
                    )
                }

                RewardLevelTypes.RewardsLevels.PLATINUM -> {
                    listOf(
                            mrtContentResolver.getString(
                                    R.string.YOU_ARE_ELIGIBLE_FOR_ENHANCED_ROOM_UPGRADE_INC_SUITES
                            ),
                            mrtContentResolver.getString(R.string.EARN_50PC_MORE_POINTS_ON_STAY),
                            mrtContentResolver.getString(
                                    R.string.CHOOSE_YOUR_WELCOME_GIFT_AT_CHECKIN
                            )
                    )
                }

                RewardLevelTypes.RewardsLevels.TITANIUM -> {
                    listOf(
                            mrtContentResolver.getString(
                                    R.string.YOU_ARE_ELIGIBLE_FOR_ENHANCED_ROOM_UPGRADE_INC_SUITES
                            ),
                            mrtContentResolver.getString(R.string.EARN_75PC_MORE_POINTS_ON_STAY),
                            mrtContentResolver.getString(
                                    R.string.CHOOSE_YOUR_WELCOME_GIFT_AT_CHECKIN
                            )
                    )
                }

                RewardLevelTypes.RewardsLevels.AMBASSADOR -> {
                    listOf(
                            mrtContentResolver.getString(R.string.EARN_75PC_MORE_POINTS_ON_STAY),
                            mrtContentResolver.getString(
                                    R.string.AMBASSADOR_SERVICE_WITH_PERSONAL_AMBASSADOR
                            ),
                            mrtContentResolver.getString(
                                    R.string.AMBASSADOR_SERVICES_FLEXIBLE_CHECK_IN_CHECK_OUT
                            ),

                            )
                }

                else -> emptyList()
            }

    private fun getBenefitsIcons(levelTypeCode: String): List<Int> =
            when (RewardLevelTypes.getRewardsLevel(levelTypeCode)) {
                RewardLevelTypes.RewardsLevels.SILVER -> {
                    listOf(
                            R.drawable.ic_confetti_silver_clock_10,
                            R.drawable.ic_confetti_silver_points_10,
                            R.drawable.ic_confetti_silver_wifi_10
                    )
                }

                RewardLevelTypes.RewardsLevels.GOLD -> {
                    listOf(
                            R.drawable.ic_confetti_gold_room_upgrade_10,
                            R.drawable.ic_confetti_gold_points_10,
                            R.drawable.ic_confetti_check_out_10
                    )
                }

                RewardLevelTypes.RewardsLevels.PLATINUM -> {
                    listOf(
                            R.drawable.ic_confetti_platinum_room_upgrade_10,
                            R.drawable.ic_confetti_platinum_points_10,
                            R.drawable.ic_confetti_platinum_gift_10
                    )
                }

                RewardLevelTypes.RewardsLevels.TITANIUM -> {
                    listOf(
                            R.drawable.ic_confetti_titanium_room_upgrades_10,
                            R.drawable.ic_confetti_titanium_points_10,
                            R.drawable.ic_confetti_titanium_gift_10
                    )
                }

                RewardLevelTypes.RewardsLevels.AMBASSADOR -> {
                    listOf(
                            R.drawable.ic_confetti_ambassador_cash_point_10,
                            R.drawable.ic_confetti_ambassador_person_10,
                            R.drawable.ic_confetti_ambassador_flexi_check_out_10
                    )
                }

                else -> emptyList()
            }

    fun getRawAnimationFileBasedOnEliteLevel() = when (rewardsLevel) {
        RewardLevelTypes.RewardsLevels.SILVER -> R.raw.silver_member_celebration_confetti_10
        RewardLevelTypes.RewardsLevels.GOLD -> R.raw.gold_member_celebration_confetti_10
        RewardLevelTypes.RewardsLevels.PLATINUM -> R.raw.platinum_member_celebration_confetti_10
        RewardLevelTypes.RewardsLevels.TITANIUM -> R.raw.titanium_member_celebration_confetti_10
        RewardLevelTypes.RewardsLevels.AMBASSADOR -> R.raw.ambassador_member_celebration_confetti_10
        else -> R.raw.basic_member_celebration_confetti_10
    }
}
