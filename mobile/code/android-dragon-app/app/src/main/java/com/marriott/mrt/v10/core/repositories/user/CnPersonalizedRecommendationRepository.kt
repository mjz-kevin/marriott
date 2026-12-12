package com.marriott.mrt.v10.core.repositories.user

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.util.LocaleUtils
import javax.inject.Inject
import javax.inject.Named

/**
 * Repository which query and store whether the user has selected personalized recommendation on the Settings page, For CN Locale Only
 */
class CnPersonalizedRecommendationRepository @Inject constructor(
        private val authManager: AuthManager,
        @Named(SharedPreferenceConstants.CnPersonalizedRecommendationPrefs.NAME)
        private val cnPersonalizedRecommendationPrefs: SharedPreferences
) {

    /***
     * Return true/false if User had opted for personalized recommendation. For CN Locale Only
     */
    fun isCheckedPersonalizedRecommendation(): Boolean = if (!LocaleUtils.isMainlandChinaLocale()) {
        false
    } else {
        cnPersonalizedRecommendationPrefs.getBoolean(
                SharedPreferenceConstants.CnPersonalizedRecommendationPrefs.Keys.getKeyIsCheckedPersonalizedRecommendation(
                    authManager.encryptedCustomerId
                ),
                false
        )
    }

    /***
     * Save the whether checked on cn personalized recommendation when user click the switch.
     *
     * @param isChecked the checked state of personalized recommendation.
     */
    fun savePersonalizedRecommendationChecked(isChecked: Boolean) {
        cnPersonalizedRecommendationPrefs.edit().putBoolean(
                SharedPreferenceConstants.CnPersonalizedRecommendationPrefs.Keys.getKeyIsCheckedPersonalizedRecommendation(
                        authManager.encryptedCustomerId
                ),
                isChecked
        ).apply()
    }
}
