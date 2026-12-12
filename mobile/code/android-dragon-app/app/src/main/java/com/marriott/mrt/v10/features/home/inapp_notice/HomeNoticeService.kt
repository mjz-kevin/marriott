package com.marriott.mrt.v10.features.home.inapp_notice

import android.content.SharedPreferences
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSignedInStatus
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.filterUnsigned
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class HomeNoticeService @Inject constructor(
    private val noticeRepository: HomeNoticeRepository,
    private val userRepository: UserRepository,
    private val dateResolver: MRTDateResolver,
    private val authManager: AuthManager,
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,
) {
    private val userInfoObserveUnsigned by lazy {
        userRepository.userInfo.observeUser()
            .filterTerminalValues()
            .filterUnsigned(authManager)
    }

    private val userInfoObserveSignedIn by lazy {
        userRepository.userInfo.observeUser()
            .filterTerminalValues()
            .filterSignedInStatus(authManager)
    }

    private val rewardInfoObserveUnsigned by lazy {
        userRepository.rewards.observeUser()
            .filterTerminalValues()
            .filterUnsigned(authManager)
    }

    private val rewardInfoObserveSignedIn by lazy {
        userRepository.rewards.observeUser()
            .filterTerminalValues()
            .filterSignedInStatus(authManager)
    }

    private val promotionInfoObserveUnsigned by lazy {
        userRepository.getPromotionFlow().filterUnsigned(authManager)
    }

    private val promotionInfoObserveSignedIn by lazy {
        userRepository.getPromotionFlow().filterSignedInStatus(authManager)
    }
    private val promotionId by lazy {
        loyaltySharedPrefs.getString(
            SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
            null
        )
    }

    /**
     * Try to fetch notice banner content for both HomeFragment & HomeSignedOutFragment.
     * For HomeFragment, we will need to fetch member content if any, so this is done by waiting for the auth state
     * to be changed to AuthStatus.UserSignedIn, since HomeFragment instance exists, even if we are unsigned.
     *
     * For HomeSignedOutFragment, occasionally its instance also exists even if we are signed in, so we also need to
     * wait until we are unsigned.
     *
     * Based on the above analysis, both fragments should wait until in cond. :
     *  - HomeFragment && signed in --> continue the flow to fetch
     *  - HomeSignedOutFragment && signed out --> continue the flow to fetch
     * Note: they are using the same target key, one will override the other.
     *
     * @param isMemberContentRequired true, wait to be signed to query; false, wait to be unsigned to query
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchNoticeContent(
        mboxName: String = TargetMbox.Home.TARGET_KEY_HOME_NOTICE_BANNER.mbox,
        isMemberContentRequired: Boolean
    ) = combine(
        if (isMemberContentRequired) userInfoObserveSignedIn else userInfoObserveUnsigned,
        if (isMemberContentRequired) rewardInfoObserveSignedIn else rewardInfoObserveUnsigned,
        if (isMemberContentRequired) promotionInfoObserveSignedIn else promotionInfoObserveUnsigned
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
        noticeRepository.fetchNoticeContent(listOf(demParameter))
    }
}
