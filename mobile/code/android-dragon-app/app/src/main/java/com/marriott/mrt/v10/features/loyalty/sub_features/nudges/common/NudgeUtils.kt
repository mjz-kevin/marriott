package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ProfileRefreshNudgePrefs.Keys.getIntervalInDaysForShowingProfileRefreshNudgeKey
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ProfileRefreshNudgePrefs.Keys.getLastProfilePromotionNudgeForUserInMills
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.PromotionNudgePrefs.Keys.getLastPromotionNudgeForUserInMills
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils.Companion.PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_CLOSE
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils.Companion.PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_VERIFICATION
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType.DUAL_NUDGE
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType.MARKETING_NUDGE
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType.NONE
import javax.inject.Inject
import javax.inject.Named

/**
 * Determine what nudge shall be shown to the user.
 *
 * [DUAL_NUDGE] is for users who have not consented to stay and marketing.
 * [MARKETING_NUDGE] is for users who have consented to stay and not consented to marketing.
 * [NONE] is for useres who do not fit in any conditions above.
 */
enum class NudgeViewType {
    DUAL_NUDGE,
    MARKETING_NUDGE,
    NONE
}

class NudgeUtils @Inject constructor(
        private val authManager: AuthManager,
        @Named(SharedPreferenceConstants.PromotionNudgePrefs.NAME) private val promotionSharedPrefs: SharedPreferences,
) {

    companion object {
        const val PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_CLOSE = 90
        const val PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_VERIFICATION = 365
        private const val NUDGE_MAX_DAYS = 30
        private const val PROFILE_REFRESH_INTERVAL_IN_DAYS_DEFAULT = 45
    }

    /**
     * Tells whether user has seen Nudge or not
     * @Return false says Dual Nudge not loaded even 1 time and True says user had seen Dual Nudge
     * and Timer has been started.
     */
    private val isNudgeSeenForUser: Boolean
        get() {
            val storedLastPromotionKey = getLastPromotionNudgeForUserInMills(
                    authManager.customerIdOrEmpty
            )
            return promotionSharedPrefs.getLong(storedLastPromotionKey, 0) > 0
        }

    /**
     * Returns the nudge view type depending on multiple conditionals.
     *
     *
     * It is the responsibility of the view model to determine what action
     * to take after a nudge view type is received.
     *
     * Before a nudge view type that is NOT [NudgeViewType.NONE] is returned,
     * the following actions are made:
     *
     *     - set the nudge as having been shown in local memory
     *     - time out any pending AJO interrupts
     *
     * @param userInfo the user data
     * @param isDualNudgeEnabled Dual FF state
     * @param isMarketingNudgeEnabled Marketing FF state
     * @param anyActiveTrips Are there any active trips
     * @return the nudge view type
     */
    fun getNudgeViewType(
            userInfo: UserInfoModel,
            isDualNudgeEnabled: Boolean,
            isMarketingNudgeEnabled: Boolean,
            anyActiveTrips: Boolean = false,
    ): NudgeViewType {
        val isStayConsented = userInfo.isNotificationSubscribed
        val isMarketingConsented = userInfo.isSubscribedForOffer

        return when {
            isDualNudgeEnabled && isStayConsented.not() && (
                    isNudgeSeenForUser.not() || // This is required for newly Signed In/ Joined user to go through for Nudge first load.
                            hasLastSeenNudgeTimeElapsed() // True when user had seen Dual Nudge >= 30days ago.
                    ) -> {
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
                DUAL_NUDGE
            }

            isMarketingNudgeEnabled && isMarketingConsented.not() &&
                    isStayConsented && hasLastSeenNudgeTimeElapsed() -> {
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()

                //Prevent Marketing Nudge when there are active trips in app start
                if (anyActiveTrips) {
                    NONE
                } else {
                    MARKETING_NUDGE
                }
            }

            else -> {
                NONE
            }
        }
    }

    /**
     * Storing current Millis to SharedPrefs
     */
    fun resetLastSeenPromotionNudgeTime() {
        promotionSharedPrefs.edit()
                .putLong(
                        getLastPromotionNudgeForUserInMills(
                                authManager.customerIdOrEmpty
                        ),
                        System.currentTimeMillis()
                ).apply()
    }

    /**
     * Returns true if the last time seen for promotion nudge
     * has passed [NUDGE_MAX_DAYS]. Else, false.
     *
     * @param customerId the user ID to check for last time seen for promotion nudge
     * @return true if last time seen for promotion nudge has passed [NUDGE_MAX_DAYS].
     * Else, false.
     */
    fun hasLastSeenNudgeTimeElapsed(): Boolean {
        val storedLastPromotionKey = getLastPromotionNudgeForUserInMills(
                authManager.customerIdOrEmpty
        )
        val lastNudgeTime = promotionSharedPrefs.getLong(storedLastPromotionKey, 0)
        return lastNudgeTime.hasElapsedNDaysToToday(NUDGE_MAX_DAYS)
    }

    /**
     *  System.currentTimeMillis() is the default value of last seen profile refresh nudge time. And
     *  it will be saved after the App first launched.
     * @return true if last edit profile has passed interval days
     * Else, false.
     */
    fun hasLastSeenProfileRefreshNudgeElapsed(): Boolean {
        val storedProfileDisplayedTimeKey = getLastProfilePromotionNudgeForUserInMills(
                authManager.customerIdOrEmpty
        )
        var lastNudgeTime = promotionSharedPrefs.getLong(storedProfileDisplayedTimeKey, 0)
        if (lastNudgeTime == 0L) {
            lastNudgeTime = DeviceUtils.Application.currentSystemTimeInMillis()
            resetProfileRefreshTime()
        }
        val delayDays = getIntervalDaysOfDisplayProfileRefreshNudge()
        return lastNudgeTime.hasElapsedNDaysToToday(delayDays)
    }

    /**
     * Storing current Millis to SharedPrefs to record the last edit profile information time
     */
    fun resetProfileRefreshTime() {
        promotionSharedPrefs.edit()
                .putLong(
                        getLastProfilePromotionNudgeForUserInMills(
                                authManager.customerIdOrEmpty
                        ),
                        DeviceUtils.Application.currentSystemTimeInMillis()
                ).apply()
    }

    /**
     *Store [PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_VERIFICATION] if [isUpdatedProfile] is true, else
     * [PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_CLOSE]
     * @param isUpdatedProfile To determine the interval days of display profile refresh nudge
     */
    fun resetIntervalDaysOfDisplayProfileRefreshNudge(isUpdatedProfile: Boolean) {
        val delayDays = if (isUpdatedProfile) {
            PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_VERIFICATION
        } else {
            PROFILE_REFRESH_INTERVAL_IN_DAYS_POST_CLOSE
        }

        promotionSharedPrefs.edit()
                .putInt(
                        getIntervalInDaysForShowingProfileRefreshNudgeKey(
                                authManager.customerIdOrEmpty
                        ),
                        delayDays
                )
                .apply()
    }

    /**
     * To set the default value for first time to show the profile refresh nudge
     * @param value This value only be used to determine the first time when to display the
     * profile refresh nudge.
     */
    fun setDefaultProfileRefreshNudgeAskDays(value: Int) {
        promotionSharedPrefs.edit()
                .putInt(
                        getIntervalInDaysForShowingProfileRefreshNudgeKey(
                                authManager.customerIdOrEmpty
                        ),
                        value
                )
                .apply()
    }

    /**
     * To get the interval days for displaying profile refresh nudge
     * @param customerId the user ID to check for last time seen for profile refresh nudge
     * @return true if last time seen for profile refresh nudge has passed [PROFILE_REFRESH_INTERVAL_IN_DAYS_DEFAULT].
     * Else, false.
     */
    fun getIntervalDaysOfDisplayProfileRefreshNudge(): Int {
        val storedDelayDaysKey = getIntervalInDaysForShowingProfileRefreshNudgeKey(
                authManager.customerIdOrEmpty
        )
        return promotionSharedPrefs.getInt(
                storedDelayDaysKey,
                PROFILE_REFRESH_INTERVAL_IN_DAYS_DEFAULT
        )
    }
}
