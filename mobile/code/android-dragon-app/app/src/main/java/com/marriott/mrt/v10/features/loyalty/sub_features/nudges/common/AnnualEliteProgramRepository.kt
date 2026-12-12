package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common

import android.content.SharedPreferences
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import javax.inject.Inject
import javax.inject.Named

class AnnualEliteProgramRepository @Inject constructor(
        @Named(SharedPreferenceConstants.AnnualEliteProgramPrefs.NAME) private val annualEliteProgramPrefs:
        SharedPreferences
) {

    private val ANNUAL_ELITE_PROGRAM_NUDGE_MAX_DAYS = 30

    /**
     * Checking last stored TimeMillis aren't within 30 days.
     */
    fun hasLastSeenAnnualEliteProgramNudgeTimeElapsed(): Boolean {
        val lastNudgeTime = annualEliteProgramPrefs.getLong(
                SharedPreferenceConstants.AnnualEliteProgramPrefs.Keys.LAST_SEEN_ANNUAL_ELITE_NUDGE_IN_MILLIS,
                0
        )
        return lastNudgeTime.hasElapsedNDaysToToday(ANNUAL_ELITE_PROGRAM_NUDGE_MAX_DAYS)
    }

    /**
     * Storing current Millis to SharedPrefs
     */
    fun setLastSeenAnnualEliteProgramNudgeTime() {
        annualEliteProgramPrefs.edit()
                .putLong(
                        SharedPreferenceConstants.AnnualEliteProgramPrefs.Keys.LAST_SEEN_ANNUAL_ELITE_NUDGE_IN_MILLIS,
                        System.currentTimeMillis()
                ).apply()
    }
}
