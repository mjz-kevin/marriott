package com.marriott.mrt.v10.features.ncp

import android.content.SharedPreferences
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.NativeCampaignScreen
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class NativeCampaignService @Inject constructor(
        private val campaignRepository: NativeCampaignRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,
) {
    private val userInfoObserve by lazy {
        userRepository.userInfo.observeUser()
                .addTransactionTimerProperty(NativeCampaignScreen.TRANSACTION, PROPERTY_TIMER_USER_INFO)
                .filterTerminalValues()
    }

    private val rewardInfoObserve by lazy {
        userRepository.rewards.observeUser()
                .addTransactionTimerProperty(NativeCampaignScreen.TRANSACTION, PROPERTY_TIMER_USER_REWARDS)
                .filterTerminalValues()
    }

    private val promotionInfoObserve by lazy {
        userRepository.getPromotionFlow()
    }
    private val promotionId by lazy {
        loyaltySharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchCampaignContent(mboxName: String) = combine(
            userInfoObserve,
            rewardInfoObserve,
            promotionInfoObserve
    ) { user, rewards, promotions ->
        val daysSinceJoining = rewards.value()?.daysSinceJoining(dateResolver).getOrDefault()
        DEMParameter.Builder()
                .setMbox(mboxName)
                .loadCustomizeSourceContent(true)
                .addTargetParams(daysSinceJoining, rewards.value(), promotionId)
                .addPromotionsParams(userPromotionsModel = promotions.value())
                .addAddressProperty(user.value())
                .build()
    }.flatMapLatest { demParameter ->
        campaignRepository.fetchCampaignContent(listOf(demParameter))
    }
}