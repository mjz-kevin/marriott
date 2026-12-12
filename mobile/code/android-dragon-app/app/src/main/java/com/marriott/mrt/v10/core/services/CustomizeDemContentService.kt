package com.marriott.mrt.v10.core.services

import android.content.SharedPreferences
import androidx.annotation.RawRes
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.CustomizeTargetResponse
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_SIX_HOURS
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWELVE_HOURS
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.dem.DEMCustomizeContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import java.lang.reflect.Type
import javax.inject.Inject
import javax.inject.Named

class CustomizeDemContentService @Inject constructor(
    val demCustomizeContentRepository: DEMCustomizeContentRepository,
    private val userRepository: UserRepository,
    private val dateResolver: MRTDateResolver,
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,
) {
    private var transactionTag: String = ""

    /** DEFAULT EXPIRY POLICY  **/
    fun targetExpiryPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_SIX_HOURS) }

    fun targetRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_TWELVE_HOURS) }

    private val userInfoObserve by lazy {
        userRepository.userInfo.observeUser()
            .addTransactionTimerProperty(transactionTag, PROPERTY_TIMER_USER_INFO)
            .filterTerminalValues()
    }

    private val rewardInfoObserve by lazy {
        userRepository.rewards.observeUser()
            .addTransactionTimerProperty(transactionTag, PROPERTY_TIMER_USER_REWARDS)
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
    fun fetchCustomizeSourceContent(
        mboxMap: Map<String, Type>,
        transactionTag: String,
        hasExpired: ExpiryPolicy<List<BaseModel>> = targetExpiryPolicy(),
        shouldRefresh: ExpiryPolicy<List<BaseModel>> = targetRefreshPolicy()
    ): Flow<LoadingState<List<CustomizeTargetResponse>>> {
        this.transactionTag = transactionTag
        return combine(
            userInfoObserve,
            rewardInfoObserve,
            promotionInfoObserve
        ) { user, rewards, promotions ->
            val daysSinceJoining = rewards.value()?.daysSinceJoining(dateResolver).getOrDefault()
            mboxMap.keys.map {
                DEMParameter.Builder()
                    .setMbox(it)
                    .loadCustomizeSourceContent(true)
                    .addTargetParams(daysSinceJoining, rewards.value(), promotionId)
                    .addPromotionsParams(userPromotionsModel = promotions.value())
                    .addAddressProperty(user.value())
                    .build()
            }
        }.flatMapLatest { demList ->
            demCustomizeContentRepository.fetchCustomizeSourceContent(demList, mboxMap, hasExpired, shouldRefresh)
        }
    }

    suspend inline fun <reified T> fetchCustomizeSourceContent(
        mbox: String,
        @RawRes localResourceId: Int,
        transactionTag: String,
        noinline hasExpired: ExpiryPolicy<List<BaseModel>> = targetExpiryPolicy(),
        noinline shouldRefresh: ExpiryPolicy<List<BaseModel>> = targetRefreshPolicy(),
    ): List<T>? {
        val targetResponse = fetchCustomizeSourceContent(
            mboxMap = mapOf(mbox to object : TypeToken<List<T>>() {}.type),
            transactionTag = transactionTag,
            hasExpired = hasExpired,
            shouldRefresh = shouldRefresh
        ).filterTerminalValues().firstOrNull()
        return when (targetResponse) {
            is LoadingState.Success -> {
                val list = targetResponse.value.firstOrNull()?.contentList as? List<T>
                if (list.isNullOrEmpty()) {
                    getFallback(localResourceId)
                } else {
                    list
                }
            }

            else -> getFallback(localResourceId)
        }
    }

    inline fun <reified T> getFallback(@RawRes localResourceId: Int): List<T>? {
        val jsonElement = demCustomizeContentRepository.loadSourceContent(localResourceId)
        return demCustomizeContentRepository.parseSourceContent(jsonElement)
    }
}