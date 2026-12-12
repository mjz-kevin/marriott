package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelTypeImageId
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsTextColor
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view.SuiteNightAwardsFooterItem
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view.SuiteNightAwardsItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class SuiteNightAwardsViewModel @Inject constructor(
        userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        analytics: SuiteNightAwardsAnalytics,
) : MarriottBaseViewModel<SuiteNightAwardsState, SuiteNightAwardsEvents>(analytics) {

    companion object {
        private val TAG = SuiteNightAwardsViewModel::class.simpleName
    }

    private var isNUAFiveDayWindowEnabled: Boolean = FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW.defaultValueAsBoolean

    private val rewardsJob = viewModelScope.async { userRepository.rewards.observeUser().filterSuccessfulValues() }
    var isDarkModeEnabled: Boolean = false

    private val parseDate: (String?) -> Date? = { string ->
        string?.let {
            try {
                dateResolver.genericDateParse(string)
            } catch (e: Exception) {
                TLogger.d(TAG, e.message)
                null
            }
        }
    }

    override fun buildInitialState(): SuiteNightAwardsState {
        return SuiteNightAwardsState()
    }

    init {

        viewModelScope.launch {
            loadFeatureFlags()
            val rewardsInfo = rewardsJob.await().first()

            var snaAwardsThisYear = 0
            val snaList = rewardsInfo.availableSNA?.details
            val snaItemList = mutableListOf<GenericItem>()

            updateState {
                copy(
                        header = contentResolver.getString(R.string.NUA_ABOUT_HEADER)
                )
            }

            snaList?.forEach { snaDetail ->
                val date = parseDate(snaDetail.issueDate)
                if (DateUtils.isCurrentYear(date)) {
                    snaAwardsThisYear += snaDetail.count.getOrDefault(0)
                }

                val issuedDate = date?.let {
                    dateResolver.dateToString(
                            it,
                            R.string.DATE_MONTH_DAY_YEAR_SHORT
                    )
                }

                val expiredDate = parseDate(snaDetail.expirationDate)?.let {
                    dateResolver.dateToString(
                            it,
                            R.string.DATE_MONTH_DAY_YEAR_SHORT
                    )
                }

                val awardsCountRes = R.string.REWARDS_NUA_AWARDS_COUNT

                snaItemList.add(
                        SuiteNightAwardsItem(
                                issueDate = issuedDate.getOrDefault(),
                                expiryDate = String.format(
                                        contentResolver.getString(
                                                R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE
                                        ),
                                        expiredDate
                                ),
                                snaDescription = String.format(
                                        contentResolver.getString(awardsCountRes),
                                        snaDetail.count.getOrDefault(0)
                                )
                        )
                )
            }

            snaItemList.add(buildFooterItem())

            val totalSnaAwards = (rewardsInfo.availableSNA?.count.getOrDefault(0)).toString()
            val snaAwardsForThisYear = snaAwardsThisYear.toString()
            checkForStatusBarColors(rewardsInfo.currentLevelType)
            updateState {
                copy(
                        totalSnaAwards = totalSnaAwards,
                        snaAwardsThisYear = snaAwardsForThisYear,
                        backgroundColor = rewardsInfo.currentLevelType.findRewardLevelTypeImageId(),
                        textColor = rewardsInfo.currentLevelType.getRewardsTextColor(),
                        snaList = snaItemList
                )

            }
        }
    }

    private suspend fun loadFeatureFlags() {
        isNUAFiveDayWindowEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW
        )
    }

    private fun buildFooterItem(): SuiteNightAwardsFooterItem {
        val awardsNoteText = R.string.NUA_ABOUT_FOOTER

        val aboutFooterCaption = R.string.REWARDS_NUA_FOOTER_CAPTION

        val aboutSubTitle = if (isNUAFiveDayWindowEnabled) R.string.REWARDS_NUA_ABOUT_FIVE_DAYS_SUBTITLE else R.string.REWARDS_NUA_ABOUT_SUBTITLE

        return SuiteNightAwardsFooterItem(
                aboutFooterCaption = contentResolver.getString(aboutFooterCaption),
                aboutSubTitle = contentResolver.getString(aboutSubTitle),
                awardsNote = contentResolver.getString(awardsNoteText)
        )
    }

    private fun checkForStatusBarColors(currentLevelType: String) {
        when (currentLevelType) {
            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER,
            RewardLevelTypes.LevelType.BASIC_MGD_MEMBER -> {
                if (isDarkModeEnabled) {
                    sendEvent(SuiteNightAwardsEvents.ChangeStatusBarIconColors(true))
                } else {
                    sendEvent(SuiteNightAwardsEvents.ChangeStatusBarIconColors(false))
                }
            }
        }
    }

    fun navigateBack() {
        sendEvent(SuiteNightAwardsEvents.NavigateBack)
    }
}
