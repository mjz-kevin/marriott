package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.common

import android.content.SharedPreferences
import com.marriott.mrt.core.extensions.isGreaterThanOrEqual
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import javax.inject.Inject
import javax.inject.Named

class MemberPointUtils @Inject constructor(
        @Named(
                SharedPreferenceConstants.WelcomeToTheProgramPrefs.NAME
        ) private val promotionSharedPrefs: SharedPreferences,
        private val authManager: AuthManager
) {
    companion object {
        const val WELCOME_TO_THE_PROGRAM_MAX_DAYS = 5
    }

    /**
     * Returns true if nudge is greater than or equal to [WELCOME_TO_THE_PROGRAM_MAX_DAYS].
     * whenever this check happens, the nudge count is incremented until
     * it is greater than or equal to [WELCOME_TO_THE_PROGRAM_MAX_DAYS].
     */
    fun shouldDisplayWelcomeToTheProgram(): Boolean {
        val storedLastPromotionKey = SharedPreferenceConstants.WelcomeToTheProgramPrefs.Keys.getWelcomeToTheProgramKey(
                authManager.customerId,
        )
        var lastNudgeCount: Int = promotionSharedPrefs.getInt(storedLastPromotionKey, 0)
        return if (lastNudgeCount.isGreaterThanOrEqual(WELCOME_TO_THE_PROGRAM_MAX_DAYS) == true) {
            true
        } else {
            lastNudgeCount = lastNudgeCount.plus(1)
            promotionSharedPrefs.edit()
                    .putInt(storedLastPromotionKey, lastNudgeCount).apply()
            false
        }
    }

    fun saveCompletedLastWelcomeToProgram() {
        val storedLastPromotionKey = SharedPreferenceConstants.WelcomeToTheProgramPrefs.Keys.getWelcomeToTheProgramKey(
                authManager.customerId
        )
        promotionSharedPrefs.edit()
                .putInt(
                        storedLastPromotionKey,
                        WELCOME_TO_THE_PROGRAM_MAX_DAYS
                ).apply()
    }

}
