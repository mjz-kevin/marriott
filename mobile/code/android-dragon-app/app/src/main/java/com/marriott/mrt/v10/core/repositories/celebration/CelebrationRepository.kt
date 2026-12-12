package com.marriott.mrt.v10.core.repositories.celebration

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.CelebrationConfettiPrefs
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class CelebrationRepository @Inject constructor(
        @Named(CelebrationConfettiPrefs.NAME) val celebrationConfettiPreferences: SharedPreferences,
        val authManager: AuthManager
) {

    private fun getCelebrationSharedPreferenceEditor(): SharedPreferences.Editor? {
        return celebrationConfettiPreferences.edit()
    }

    /**
     * This is synchronously committed to SharedPreferences since the flag is immediately read
     * after Join succeeds and used to display the celebration animation upon successful sign-in.
     */
    fun saveIsNewJoiner(isNewJoiner: Boolean) {
        getCelebrationSharedPreferenceEditor()?.putBoolean(
                CelebrationConfettiPrefs.Keys.IS_JOINING,
                isNewJoiner
        )?.commit()
    }

    fun saveIsNewJoinerFromTrips(isNewJoinerFromTrips: Boolean) {
        getCelebrationSharedPreferenceEditor()?.putBoolean(
                CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS,
                isNewJoinerFromTrips
        )?.apply()
    }

    fun saveBirthdayCelebrationShownYear(yearValue: Int) {
        getCelebrationSharedPreferenceEditor()?.putInt(
                CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                yearValue
        )?.apply()
    }

    fun getIsNewJoiner(): Boolean {
        return celebrationConfettiPreferences.getBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING, false)
    }

    fun getIsNewJoinerFromTrips(): Boolean {
        return celebrationConfettiPreferences.getBoolean(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS, false)
    }

    fun getBirthdayCelebrationShownYearValue(): Int {
        return celebrationConfettiPreferences.getInt(
                CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE,
                0
        )
    }

    /**
     * Save the elite lifetime level of user
     *
     * @param lifeTimeLevel - Next Elite Life Time level of user
     */
    fun saveLifeTimeLevelValue(lifeTimeLevel: String?) {
        getCelebrationSharedPreferenceEditor()?.putString(
                CelebrationConfettiPrefs.Keys.lifetimeLevelValue(authManager.customerIdOrEmpty),
                lifeTimeLevel
        )?.apply()
    }

    /**
     * Save the next level of user
     *
     * @param level - Next level of user
     */
    fun saveMemberLevelCode(level: String) {
        getCelebrationSharedPreferenceEditor()?.putString(
                CelebrationConfettiPrefs.Keys.memberLevelCode(authManager.customerIdOrEmpty),
                level
        )?.apply()
    }

    /**
     * Save the next level of user for Nights details popup
     *
     * @param level - Next level of user
     */
    fun saveNightsDetailMemberLevelCode(level: String) {
        getCelebrationSharedPreferenceEditor()?.putString(
                CelebrationConfettiPrefs.Keys.nightsDetailMemberLevelCode(authManager.customerIdOrEmpty),
                level
        )?.apply()
    }

    /**
     * Save the renewal year
     *
     * @param year - renewal year of user
     */
    fun saveRenewalYear(year: Int) {
        getCelebrationSharedPreferenceEditor()?.putInt(CelebrationConfettiPrefs.Keys.RENEWAL_YEAR, year)?.apply()
    }

    /**
     * Get the saved life time elite level of the user.
     * For old user remove existing key.
     * @return - Elite lifetime level that was saved previously
     */
    fun getSavedLifeTimeLevelValue(): String? =
            if (!celebrationConfettiPreferences.getString(
                            CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE,
                            null
                    ).isNullOrBlank()
            ) {
                val storedLevel = celebrationConfettiPreferences.getString(
                        CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE,
                        null
                )
                celebrationConfettiPreferences.edit().apply {
                    remove(CelebrationConfettiPrefs.Keys.LIFETIME_LEVEL_VALUE)
                }.apply()
                storedLevel
            } else {
             celebrationConfettiPreferences.getString(
                        CelebrationConfettiPrefs.Keys.lifetimeLevelValue(authManager.customerIdOrEmpty),
                        ""
                )
            }

    /**
     * Get the next level code for the user.
     * For old user remove existing key
     * @return - next level that was saved previously
     */
    fun getMemberLevelCode(): String? =
        if (!celebrationConfettiPreferences.getString(
                CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE,
                null
            ).isNullOrBlank()
        ) {
            val storedLevel = celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE,
                    null
            )
            celebrationConfettiPreferences.edit().apply {
                remove(CelebrationConfettiPrefs.Keys.MEMBER_LEVEL_CODE)
            }.apply()
            storedLevel
        } else {
            celebrationConfettiPreferences.getString(
                    CelebrationConfettiPrefs.Keys.memberLevelCode(authManager.customerIdOrEmpty),
                    null
            )
        }

    /**
     * - In If Condition fetching the stored elite member level code from old sharedPref key if it's present for existing user and in the mean time removing
     * old key and replacing old key value to new key with unique customerId
     *
     * - In else Condition fetching the stored elite member level code from new sharedPref key
     *
     * @return - next level that was saved previously
     */
    fun getNightsDetailMemberLevelCode(): String? =
            if (!celebrationConfettiPreferences.getString(
                        CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE,
                        null
                ).isNullOrBlank()
            ) {
                val storedLevel = celebrationConfettiPreferences.getString(
                        CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE,
                        null
                )
                celebrationConfettiPreferences.edit().apply {
                    remove(CelebrationConfettiPrefs.Keys.NIGHTS_DETAIL_MEMBER_LEVEL_CODE)
                }.apply()
                storedLevel
            } else {
                celebrationConfettiPreferences.getString(
                        CelebrationConfettiPrefs.Keys.nightsDetailMemberLevelCode(
                                authManager.customerIdOrEmpty
                        ),
                        null
                )
            }

    /**
     * get the saved renewal year of the user
     *
     * @return - renewal year that was saved previously
     */
    fun getRenewalYear(): Int {
        return celebrationConfettiPreferences.getInt(CelebrationConfettiPrefs.Keys.RENEWAL_YEAR, 0)
    }

    // Clear all data that is not needed for logged out user
    fun signOut() {
        celebrationConfettiPreferences.edit().apply {
            remove(CelebrationConfettiPrefs.Keys.IS_JOINING)
            remove(CelebrationConfettiPrefs.Keys.IS_JOINING_FROM_TRIPS)
            remove(CelebrationConfettiPrefs.Keys.BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE)
            remove(CelebrationConfettiPrefs.Keys.RENEWAL_YEAR)
        }.apply()
    }
}
