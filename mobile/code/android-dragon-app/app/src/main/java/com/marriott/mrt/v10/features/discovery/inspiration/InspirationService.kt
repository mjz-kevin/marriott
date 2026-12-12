package com.marriott.mrt.v10.features.discovery.inspiration

import android.content.SharedPreferences
import androidx.core.content.edit
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.InspirationScreen
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.DiscoveryPrefs
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingCardItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class InspirationService @Inject constructor(
        private val inspirationRepository: InspirationRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        @Named(DiscoveryPrefs.NAME)
        private val discoverySharedPrefs: SharedPreferences,
        private val authManager: AuthManager,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
        private val loyaltySharedPrefs: SharedPreferences,
) {
    private val discoverMBoxes = listOf(
            TargetMbox.Discover.INSPIRATION_DESTINATION,
            TargetMbox.Discover.INSPIRATION_MERCHANDISING,
            TargetMbox.Discover.INSPIRATION_DAILY_POSTER
    )
    private val _hasMerchNotificationFlow = MutableStateFlow(false)
    val hasMerchNotificationFlow: Flow<Boolean> = _hasMerchNotificationFlow
    var tabSelected = false

    private val userInfoObserve by lazy {
        userRepository.userInfo.observeUser()
                .addTransactionTimerProperty(InspirationScreen.TRANSACTION, PROPERTY_TIMER_USER_INFO)
                .filterTerminalValues()
    }

    private val rewardInfoObserve by lazy {
        userRepository.rewards.observeUser()
                .addTransactionTimerProperty(InspirationScreen.TRANSACTION, PROPERTY_TIMER_USER_REWARDS)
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

    val inspirationResponsesStateFlow = inspirationRepository.inspirationResponsesStateFlow

    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun observeSignInStatusForFetchingInspirationContent() {
        authManager.signInStatusFlow.flatMapLatest { status ->
            when (status) {
                // Track there 2 status to show loading/skeleton before user info/rewards/promotion date ready
                AuthStatus.UserSignedInSuccess,
                AuthStatus.UserSignedOutManually -> flowOf(Pair(null, true))

                AuthStatus.UserSignedIn -> {
                    combine(
                            userInfoObserve,
                            rewardInfoObserve,
                            promotionInfoObserve
                    ) { user, rewards, promotions ->
                        val daysSinceJoining = rewards.value()?.daysSinceJoining(dateResolver).getOrDefault()
                        discoverMBoxes.map { mbox ->
                            DEMParameter.Builder()
                                    .setMbox(mbox)
                                    .loadCustomizeSourceContent(true)
                                    .addTargetParams(daysSinceJoining, rewards.value(), promotionId)
                                    .addPromotionsParams(userPromotionsModel = promotions.value())
                                    .addAddressProperty(user.value())
                                    .build()
                        } to false
                    }
                }

                AuthStatus.UserNotSignedIn -> {
                    flowOf(
                            discoverMBoxes.map { mbox ->
                                DEMParameter.Builder()
                                        .setMbox(mbox)
                                        .loadCustomizeSourceContent(true)
                                        .build()
                            } to false)
                }

                else -> flowOf(Pair(null, false))
            }
        }.collectLatest { pair ->
            val demParameterList = pair.first
            val loading = pair.second
            if (demParameterList != null) {
                inspirationRepository.refreshInspirationContent(demParameterList)
            } else if (loading) {
                inspirationRepository.showLoading()
            }
        }
    }

    suspend fun unReadMerchItems(merchItems: List<MerchandisingCardItem>?): List<MerchandisingCardItem> = withContext(Dispatchers.IO) {
        val unReadItems = when {
            authManager.customerIdOrEmpty.isEmpty() || merchItems.isNullOrEmpty() -> emptyList()
            else -> {
                val lastReadPostDate = discoverySharedPrefs.getLong(
                        DiscoveryPrefs.Keys.getMerchReadPostDateKey(authManager.customerIdOrEmpty),
                        -1
                )
                val unReadMerchItems = merchItems
                        .filter {
                            it.isNew() && (it.parsePostDateToMilli()?.let { millis ->
                                millis > lastReadPostDate
                            } ?: true)
                        }
                unReadMerchItems
            }
        }
        unReadItems
    }

    suspend fun markMerchPostDateAsRead(postDate: Long?) = withContext(Dispatchers.IO) {
        if (authManager.customerIdOrEmpty.isNotEmpty() && postDate != null) {
            discoverySharedPrefs.edit {
                putLong(
                        DiscoveryPrefs.Keys.getMerchReadPostDateKey(authManager.customerIdOrEmpty),
                        postDate
                )
            }
        }
    }

    fun updateMerchNotification(show: Boolean) {
        if (show && tabSelected) return
        _hasMerchNotificationFlow.value = show
    }
}