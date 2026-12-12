package com.marriott.mrt.v10.core.repositories.home_search_hub_coach

import android.content.SharedPreferences
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton


/**
 * Repository to support the home search hub coach.
 */
@Singleton
class HomeSearchHubCoachRepository @Inject constructor(
    @Named(SharedPreferenceConstants.HomeSearchHubCoachPrefs.NAME) private val sharedPrefs: SharedPreferences
) {

    /**
     * Sets true for shared preference key [SharedPreferenceConstants.HomeSearchHubCoachPrefs.Keys.HOME_SEARCH_HUB_COACH_TIP_DISPLAYED]
     */
    fun updateHomeSearchHubCoachDisplayed() {
        sharedPrefs.edit().putBoolean(SharedPreferenceConstants.HomeSearchHubCoachPrefs.Keys.HOME_SEARCH_HUB_COACH_TIP_DISPLAYED, true)?.apply()
    }

    fun isHomeSearchHubCoachDisplayed(): Boolean{
        return sharedPrefs.getBoolean(SharedPreferenceConstants.HomeSearchHubCoachPrefs.Keys.HOME_SEARCH_HUB_COACH_TIP_DISPLAYED, false)
    }
}
