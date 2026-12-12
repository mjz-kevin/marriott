package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase

import android.content.SharedPreferences
import androidx.core.content.edit
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AccountHub
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.isWithinXDays
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubViewModel.Companion.REWARDS_QUICK_ACCESS_EXPIRATION_LIMIT
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItemStatus
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class MyRewardsCountUseCase @Inject constructor(
    userRepository: UserRepository,
    private val authManager: AuthManager,
    @param:Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val sharedPrefs: SharedPreferences,
    private val mrtDateResolver: MRTDateResolver,
) {
    private val userRewardsState = MutableStateFlow<UserRewardsModel?>(null)

    private val rewardsCountFlow = userRepository.rewards
        .observeUser()
        .addTransactionTimerProperty(
            transactionTag = AccountHub.TRANSACTION,
            timerPropertyKey = PROPERTY_TIMER_USER_REWARDS,
        )
        .filter { it.isSuccess && authManager.customerIdOrEmpty.isNotEmpty() }
        .map(LoadingState<UserRewardsModel>::value)
        .onEach { userRewardsState.value = it }
        .map { userRewards ->
            userRewards ?: return@map Triple(
                first = false,
                second = 0,
                third = 0,
            )

            val currentFNACount = userRewards.certificates?.details?.size.getOrDefault()
            val previousFNACount =
                SharedPreferenceConstants.LoyaltyPrefs.Keys.getQuickAccessFNARewardDepositKey(
                    authManager.customerIdOrEmpty
                ).let {
                    sharedPrefs.getInt(it, currentFNACount)
                }

            val currentNUACount = userRewards.availableSNA?.count.getOrDefault()
            val previousNUACount =
                SharedPreferenceConstants.LoyaltyPrefs.Keys.getQuickAccessNUARewardDepositKey(
                    authManager.customerIdOrEmpty
                ).let {
                    sharedPrefs.getInt(it, currentNUACount)
                }

            val newAwards = currentFNACount > previousFNACount || currentNUACount > previousNUACount
            val expiringAwards = if (newAwards) 0 else userRewards.calculateExpiringRewardsCount()
            val currentAwards = currentFNACount + currentNUACount

            Triple(
                first = newAwards,
                second = expiringAwards,
                third = currentAwards,
            )
        }

    operator fun invoke() = rewardsCountFlow

    fun saveMyAwards(currentStatus: WalletRewardsItemStatus?): WalletRewardsItemStatus? {
        val userRewards = userRewardsState.value ?: return currentStatus

        val fnaCount = userRewards.certificates?.details?.size.getOrDefault()
        val nuaCount = userRewards.availableSNA?.count.getOrDefault()
        val customerId = authManager.customerIdOrEmpty

        sharedPrefs.edit {
            putInt(SharedPreferenceConstants.LoyaltyPrefs.Keys.getQuickAccessFNARewardDepositKey(customerId), fnaCount)
            putInt(SharedPreferenceConstants.LoyaltyPrefs.Keys.getQuickAccessNUARewardDepositKey(customerId), nuaCount)
        }

        return currentStatus?.let {
            if (it == WalletRewardsItemStatus.New) {
                val expiringRewardsCount = userRewards.calculateExpiringRewardsCount()
                if (expiringRewardsCount > 0) {
                    WalletRewardsItemStatus.ExpiringSoon(expiringRewardsCount)
                } else {
                    null
                }
            } else {
                it
            }
        }
    }

    private fun UserRewardsModel.calculateExpiringRewardsCount(): Int {
        val fnaExpiringCount = certificates?.details?.count {
            it.expirationDate.time.isWithinXDays(REWARDS_QUICK_ACCESS_EXPIRATION_LIMIT)
        }.getOrDefault()

        val snaExpiringCount = availableSNA?.details?.sumOf { details ->
            val expirationTime = parseDate(details.expirationDate, mrtDateResolver)?.time
            if (expirationTime?.isWithinXDays(REWARDS_QUICK_ACCESS_EXPIRATION_LIMIT) == true) {
                details.count.getOrDefault()
            } else {
                0
            }
        }.getOrDefault()

        return fnaExpiringCount + snaExpiringCount
    }
}
