package com.marriott.mrt.v10.core.repositories.onboarding

import android.content.SharedPreferences
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository to support the Onboarding feature.
 */
@Singleton
class OnboardingRepository @Inject constructor(
    @Named(SharedPreferenceConstants.OnboardPrefs.NAME) private val sharedPrefs: SharedPreferences
) {

    /**
     * Sets true for shared preference key [SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED]
     */
    fun updateLastShownOnboarding() {
        sharedPrefs.edit().putBoolean(SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, true)?.apply()
    }
}
