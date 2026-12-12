package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isUserLevelDowngraded
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class NightsDetailViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val celebrationRepository: CelebrationRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val nightsDetailAnalytics: NightsDetailAnalytics,
) : MarriottBaseViewModel<NightsDetailState, NightsDetailEvent>(nightsDetailAnalytics) {

    private val rewards = userRepository.rewards.observe(
            cachePolicyNoExpire,
            cachePolicySixHours
    ).filterSuccessfulValues()
    private val configInfo = configRepository.config()
    private var rewardsAccountRequiredLevelRevenue: List<String> = emptyList()
    private var customerRevenueToAmbassador: Int = 0
    private var nightsDetailBearWithUsMessagingFeatureFlag: Boolean = false // Nights Detail Bear With Us Messaging Feature Flag
    private var renewNightsFeatureFlag: Boolean = true
    private var isUnitedSpendTrackerEnabled: Boolean = FeatureFlagEntry.MRT_UNITED_SPEND_TRACKER.defaultValueAsBoolean
    private lateinit var rewardsModel: UserRewardsModel

    init {
        viewModelScope.launch {
            isUnitedSpendTrackerEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_UNITED_SPEND_TRACKER
            )
            renewNightsFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
            )
            nightsDetailBearWithUsMessagingFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.BEAR_WITH_US_MESSAGING
            )
            combine(rewards, configInfo) { userRewardsModel, configModel ->
                Pair(userRewardsModel, configModel)
            }.collect { pair ->
                // Setup-Identify User position
                // display nights to reach string
                rewardsModel = pair.first
                val configModel = pair.second
                rewardsAccountRequiredLevelRevenue = configModel.rewardsAccountRequiredLevelRevenue
                customerRevenueToAmbassador = calculateCustomerRevenueToAmbassador(
                        RewardLevelTypes.getTotalQualifiedSpendAmount(
                                rewardsAccountRequiredLevelRevenue,
                                getRewardsLevel(
                                        rewardsModel.currentLevelType
                                )
                        ),
                        rewardsModel.totalRevenue
                )
                val stretchMessage = NightsDetailStretchMessageUtils.getNightsDetailStretchMessage(
                        nightsToRenewCurrentLevel = rewardsModel.eliteNightsToRenewCurrent,
                        nightsToAchieveNextLevel = rewardsModel.eliteNightsToAchieveNext,
                        currentLevelTypeDescription = rewardsModel.currentLevelTypeDescription,
                        currentLevelCode = rewardsModel.currentLevelType,
                        nextLevelTypeDescription = rewardsModel.nextLevelTypeDescription,
                        customerRevenueToAmbassador = customerRevenueToAmbassador,
                        eliteLifetimeCode = rewardsModel.eliteLifetimeCode,
                        contentResolver = contentResolver
                )

                updateState {
                    copy(
                            nightsDetailPaid = rewardsModel.paidNightsThisYear
                                    .toString(),
                            nightsDetailRedeemed = rewardsModel
                                    .redemptionNightsThisYear.toString(),
                            nightsDetailNightsStayed = (rewardsModel.paidNightsThisYear + rewardsModel.redemptionNightsThisYear).toString(),
                            nightsDetailBonusNights = rewardsModel
                                    .totalNonStayNights
                                    .toString(),
                            nightsDetailPromotional = rewardsModel.promotional
                                    .toString(),
                            nightsDetailRewardsCreditCard = rewardsModel
                                    .creditCardRewards.toString(),
                            nightsDetailRewardsEvents = rewardsModel.rewardsEvents
                                    .toString(),
                            nightsDetailPromotionalDescription = contentResolver.getString(
                                    R.string.NIGHTS_DETAIL_PROMOTIONAL
                            ),
                            nightsDetailRewardsCreditCardDescription = contentResolver.getString(
                                    R.string.NIGHTS_DETAIL_REWARDS_CREDIT_CARD
                            ),
                            nightsDetailRewardsEventsDescription = contentResolver.getString(
                                    R.string.NIGHTS_DETAIL_REWARDS_EVENTS
                            ),
                            nightsDetailTotalNights = rewardsModel
                                    .totalNightsThisYear.toString(),
                            nightsDetailStretchMessage = stretchMessage,
                            displayNightsDetailYear = rewardsModel
                                    .rewardsSummaryYear
                                    .toString(),
                            nightsDetailProgramBenefitMemberLevel = setProgramBenefitMemberLevelText(
                                    rewardsModel
                            ),
                            nightsDetailCongratulationsDescription =
                            setProgramBenefitMemberLevelCongratulationsDescription(rewardsModel),
                            currentLevelType = rewardsModel.currentLevelType,
                            eliteLevelRenewalStatusIcon = NightsDetailStretchMessageUtils.getRenewalStatusIcon(
                                    nightsToRenewCurrentLevel = rewardsModel.eliteNightsToRenewCurrent,
                                    nightsToAchieveNextLevel = rewardsModel.eliteNightsToAchieveNext,
                                    currentLevelTypeDescription = rewardsModel.currentLevelTypeDescription,
                                    nextLevelTypeDescription = rewardsModel.nextLevelTypeDescription,
                                    eliteLifetimeCode = rewardsModel.eliteLifetimeCode,
                                    customerRevenueToAmbassador = customerRevenueToAmbassador,
                                    currentLevelCode = rewardsModel.currentLevelType
                            ),
                            nightsDetailRenewalStatusLabel = NightsDetailStretchMessageUtils.getRenewalStatusLabel(
                                    nightsToRenewCurrentLevel = rewardsModel.eliteNightsToRenewCurrent,
                                    nightsToAchieveNextLevel = rewardsModel.eliteNightsToAchieveNext,
                                    currentLevelTypeDescription = rewardsModel.currentLevelTypeDescription,
                                    nextLevelTypeDescription = rewardsModel.nextLevelTypeDescription,
                                    eliteLifetimeCode = rewardsModel.eliteLifetimeCode,
                                    customerRevenueToAmbassador = customerRevenueToAmbassador,
                                    currentLevelCode = rewardsModel.currentLevelType,
                                    contentResolver = contentResolver
                            ),
                            isDisplayNightsDetailsEliteLevelCongratulations = shouldDisplayEliteLevelCongratulations(
                                    rewardsModel
                            ),
                            isNightsRenewFeatureFlag = renewNightsFeatureFlag,
                            totalQualifiedSpend = getTotalRevenue(rewardsModel.totalRevenue),
                            isNightsDetailBearWithUsMessagingVisible = isNightsDetailBearWithUsMessagingAlert(
                                    configModel.nightDetailsBearWithUsMessagingDate_mm_dd_yyyy
                            ),
                            nightsDetailBearWithUsMessagingTitle = configModel.nightsDetailBearWithUsMessagingTitle,
                            nightsDetailBearWithUsMessagingSubTitle = configModel.nightsDetailBearWithUsMessagingSubTitle,
                            isLoading = false,
                            previousYearsList = List(2) { (Calendar.getInstance().get(Calendar.YEAR) - it).toString() }
                    )
                }
            }
        }
    }

    override fun buildInitialState() = NightsDetailState(
            eliteLevelRenewalStatusIcon = R.drawable.ic_next_level_generic_10, // default renewal status icon
            isTotalQualifiedSpendLabelVisibility = true, // default visibility total qualified spend to true as this needs to be displayed for all elite levels for current year
            isNightsRenewFeatureFlag = renewNightsFeatureFlag,
            totalQualifiedSpend = "0", // default total qualified spend value
            nightsDetailBearWithUsMessagingTitle = "",
            nightsDetailBearWithUsMessagingSubTitle = ""
    )

    /**
     * This function determines the amount required to move to ambassador
     */
    private fun calculateCustomerRevenueToAmbassador(
            platinumMaxRevenue: Int?,
            totalRevenue: Int
    ): Int =
            maxOf(
                    platinumMaxRevenue.getOrDefault(0).minus(totalRevenue),
                    0
            )

    fun onNightsDetailDone() {
        nightsDetailAnalytics.trackDoneButtonClick()
        sendEvent(NightsDetailEvent.NavigateBack)
    }

    /**
     * This function is responsible to send the event to open the Learn More Url
     */
    fun nightsDetailBearWithUsMessagingLearnMore() = viewModelScope.launch {
        val url = configRepository.config().first().getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_NIGHTS_DETAIL_BEAR_WITH_US_MESSAGING_LEARN_MORE_URL,
                contentResolver = contentResolver
        )
        sendEvent(NightsDetailEvent.NightsDetailBearWithUsMessagingLearnMore(url))
    }

    /**
     * This function is responsible to send an event to `LifetimeStatus`
     * screen navigation
     */
    fun navigateToLifetimeStatus() = sendEvent(NightsDetailEvent.NavigateToLifetimeStatus)

    /**
     * This function is responsible to send an event to `AccountActivity`
     * screen navigation
     */
    fun navigateToAccountActivity() = sendEvent(NightsDetailEvent.NavigateToAccountActivity)

    /**
     * This function is responsible to send an event to navigate `Benefits`
     */
    fun navigateToBenefits() {
        sendEvent(
                NightsDetailEvent.NavigateToBenefits(
                        NightsDetailStretchMessageUtils.getBenefitsPageNavigationCode(
                                nightsToRenewCurrentLevel = rewardsModel.eliteNightsToRenewCurrent,
                                nightsToAchieveNextLevel = rewardsModel.eliteNightsToAchieveNext,
                                currentLevelTypeDescription = rewardsModel.currentLevelTypeDescription,
                                nextLevelTypeDescription = rewardsModel.nextLevelTypeDescription,
                                customerRevenueToAmbassador = customerRevenueToAmbassador,
                                currentLevelCode = rewardsModel.currentLevelType,
                                nextLevelTypeCode = rewardsModel.nextLevelTypeCode,
                                eliteLifetimeCode = rewardsModel.eliteLifetimeCode
                        )
                )
        )
    }

    /**
     * This function is responsible to send an event to open the `NightsDetailTooltipFragment`
     */
    fun openNightsDetailNightsBonusTooltip() {
        nightsDetailAnalytics.trackBonusNightsClick()
        sendEvent(
                NightsDetailEvent.OpenNightsDetailTooltip(
                        tooltipHeaderLabelRes = R.string.NIGHTS_DETAIL_BONUS_NIGHTS
                )
        )
    }

    /**
     * This function is responsible to send an event to open the `NightsDetailTooltipFragment`
     */
    fun openNightsDetailNightsStayedTooltip() {
        nightsDetailAnalytics.trackNightsStayedClick()
        sendEvent(
                NightsDetailEvent.OpenNightsDetailTooltip(
                        tooltipHeaderLabelRes = R.string.NIGHTS_DETAIL_NIGHTS_STAYED
                )
        )
    }

    // Event for Missing nights modal
    fun openNightsDetailMissingStayTooltip() {
        sendEvent(
                NightsDetailEvent.OpenMissingStayTooltip(
                        tooltipHeaderLabelRes = R.string.TRIPS_MISSING_A_PAST_STAY
                )
        )
    }

    /**
     * This function is responsible to get the BearWithUsMessagingAlert status
     * @param nightsDetailBearWithUsMessagingDate is the start date
     * @return
     */
    private fun isNightsDetailBearWithUsMessagingAlert(
            nightsDetailBearWithUsMessagingDate: String
    ): Boolean {
        if (nightsDetailBearWithUsMessagingDate.isEmpty()) {
            return false
        }
        return DateUtils.isEqualOrAfterDate(
                DateUtils.getCurrentDate(
                        contentResolver.getString(R.string.MONTH_DATE_YEAR_MM_DD_YYYY)
                ),
                nightsDetailBearWithUsMessagingDate,
                contentResolver.getString(R.string.MONTH_DATE_YEAR_MM_DD_YYYY)
        ) &&
                nightsDetailBearWithUsMessagingFeatureFlag
    }

    /**
     * This function will return the Member Level
     * @param rewards
     * @return CurrentRewardsLevel as string
     */
    private fun getCurrentRewardsLevel(rewards: UserRewardsModel): String =
            if (RewardLevelTypes.isLifetime(rewards.currentLevelType)) {
                RewardLevelTypes.getNameForCurrentRewardsLevel(
                        contentResolver,
                        rewards.currentLevelType
                )
            } else {
                rewards.currentLevelTypeDescription
            }

    /**
     * This function will return the Program Benefit Member Level
     * @param rewards
     * @return ProgramBenefitMemberLevel as string
     */
    private fun setProgramBenefitMemberLevelText(rewards: UserRewardsModel): String {
        val programBenefitMemberLevel = getCurrentRewardsLevel(rewards)
        return String.format(
                contentResolver.getString(
                        R.string.NIGHTS_DETAIL_PROGRAM_BENEFIT_MEMBER_LEVEL,
                        programBenefitMemberLevel
                )
        )
    }

    /**
     * This function will return the Program Benefit Member Level Congratulations Description
     * @param rewards
     * @return ProgramBenefitMemberLevelCongratulationsDescription as string
     */
    private fun setProgramBenefitMemberLevelCongratulationsDescription(
            rewards: UserRewardsModel
    ): String {
        val programBenefitMemberLevel = getCurrentRewardsLevel(rewards)
        return String.format(
                contentResolver.getString(
                        R.string.NIGHTS_DETAIL_CONGRATULATIONS_DESCRIPTION,
                        programBenefitMemberLevel
                )
        )
    }

    /**
     * Check if we need to show Congratulation! for elite level
     * achieved
     * @param userRewardsModel
     * @return shouldDisplayEliteLevelCongratulations as boolean
     */
    private fun shouldDisplayEliteLevelCongratulations(
            userRewardsModel: UserRewardsModel?,
    ): Boolean {
        val storedMemberLevelCode = celebrationRepository.getNightsDetailMemberLevelCode()
        val currentLevel = getRewardsLevel(
                userRewardsModel?.currentLevelType.getOrDefault("")
        )
        val eliteLevelCode =
                if (userRewardsModel?.eliteLifeTimeLevelCode.isNullOrEmpty()) {
                    userRewardsModel?.currentLevelType
                } else {
                    userRewardsModel?.eliteLifeTimeLevelCode
                }
        when {
            storedMemberLevelCode.isNullOrEmpty() -> {
                saveNightsDetailMemberLevelCode(userRewardsModel)
                return false
            }

            storedMemberLevelCode != currentLevel.toString() &&
                    !isUserLevelDowngraded(
                            userRewardsModel?.achieveLevelReasonCode.getOrDefault("")
                    ) &&
                    !RewardLevelTypes.isLifeTimeAchieved(eliteLevelCode.getOrDefault("")) -> {
                saveNightsDetailMemberLevelCode(userRewardsModel)
                return true
            }

            else -> {
                if (storedMemberLevelCode != currentLevel.toString()) {
                    saveNightsDetailMemberLevelCode(userRewardsModel)
                }
                return false
            }
        }
    }

    private fun saveNightsDetailMemberLevelCode(userRewardsModel: UserRewardsModel?) {
        userRewardsModel?.let { rewards ->
            celebrationRepository.saveNightsDetailMemberLevelCode(
                    getRewardsLevel(
                            rewards.currentLevelType.getOrDefault("")
                    ).toString()
            )
        }
    }

    /**
     * Below function is responsible to get the Total Revenue with format
     * @param totalRevenue
     * @return getTotalRevenue
     */
    private fun getTotalRevenue(
            totalRevenue: Int
    ): String {
        return try {
            String.format(
                    "$".plus("%s USD"),
                    NumberFormat.getInstance(Locale.getDefault())
                            .format(totalRevenue),
            )
        } catch (exception: Exception) {
            ""
        }
    }

    /**
     * Function to fetch the Previous Years Nights Details Summery based on selected year
     * @param year
     * @return fetchPreviousYearsNightsDetailsSummaryBasedOnSelectedYear
     */
    fun onYearSelected(year: Int) = viewModelScope.launch {
        updateState {
            copy(isLoading = true)
        }
        val response = userRepository.fetchPreviousYearsNightsDetailsSummary(
                startYear = year,
                endYear = year
        )
        if (response.isSuccess) {
            val previousYearsNightsDetailsData = response.value()
            previousYearsNightsDetailsData?.let {
                updateState {
                    copy(
                            nightsDetailNightsStayed = previousYearsNightsDetailsData.stayNights.toString(),
                            nightsDetailPaid = previousYearsNightsDetailsData.paidNights.toString(),
                            nightsDetailRedeemed = previousYearsNightsDetailsData.redemptionNights.toString(),
                            nightsDetailTotalNights = previousYearsNightsDetailsData.totalNights.toString(),
                            displayNightsDetailYear = if (previousYearsNightsDetailsData.year != 0) previousYearsNightsDetailsData.year.toString() else currentState.selectedYear.toString(),
                            nightsDetailPromotional = previousYearsNightsDetailsData.promotional
                                    .toString(),
                            nightsDetailRewardsCreditCard = previousYearsNightsDetailsData
                                    .creditCardRewards.toString(),
                            nightsDetailRewardsEvents = previousYearsNightsDetailsData.rewardsEvents
                                    .toString(),
                            nightsDetailPromotionalDescription = previousYearsNightsDetailsData.promotionalDescription.ifEmpty {
                                contentResolver.getString(
                                        R.string.NIGHTS_DETAIL_PROMOTIONAL
                                )
                            },
                            nightsDetailRewardsCreditCardDescription = previousYearsNightsDetailsData.creditCardRewardsDescription.ifEmpty {
                                contentResolver.getString(
                                        R.string.NIGHTS_DETAIL_REWARDS_CREDIT_CARD
                                )
                            },
                            nightsDetailRewardsEventsDescription = previousYearsNightsDetailsData.rewardsEventsDescription.ifEmpty {
                                contentResolver.getString(
                                        R.string.NIGHTS_DETAIL_REWARDS_EVENTS
                                )
                            },
                            isTotalQualifiedSpendLabelVisibility = year == Calendar.getInstance().get(Calendar.YEAR),
                            totalQualifiedSpend = getTotalRevenue(
                                    previousYearsNightsDetailsData.totalRevenue
                            ),
                            nightsDetailBonusNights = previousYearsNightsDetailsData
                                    .nonStayNights
                                    .toString(),
                            isLoading = false,
                            selectedYear = year
                    )
                }
            }
        } else {
            sendEvent(
                    NightsDetailEvent.NightsDetailOnFirstFailureEvent(
                            response.getApiError()?.message
                    )
            )
        }
    }
}
