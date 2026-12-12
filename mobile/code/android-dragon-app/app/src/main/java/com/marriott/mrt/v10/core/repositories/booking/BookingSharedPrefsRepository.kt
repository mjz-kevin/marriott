package com.marriott.mrt.v10.core.repositories.booking

import android.content.SharedPreferences
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.Converters
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.BookingPrefs.Keys.STUDIO_RES
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository used to save and retrieve shared prefs used in the booking flow such as
 * taxes and fees boolean and user preferred currency code.
 */
@Singleton
class BookingSharedPrefsRepository @Inject constructor(
        private val authManager: AuthManager,
        private val featureFlagRepository: FeatureFlagRepository,
        @Named(SharedPreferenceConstants.BookingPrefs.NAME)
        private val bookingSharedPrefs: SharedPreferences
) {
    /**
     * Save taxesAndFees boolean into the shared Preferences.
     *
     * @param includeTaxesAndFees - boolean value to save
     */
    fun setTaxesAndFeesSetting(includeTaxesAndFees: Boolean) {
        bookingSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BookingPrefs.Keys.getTaxesAndFeesKey(
                        authManager.customerIdOrEmpty
                ),
                includeTaxesAndFees
        ).apply()
    }

    /**
     * Returns the taxes and fees Boolean when booking model is first initialized. Returns true if [isFullPriceDisplayRequired] is true
     * otherwise returns the value from the shared preferences.
     */
    suspend fun getTaxesAndFeesSetting(): Boolean = if (isFullPriceDisplayRequired()) {
        true
    } else {
        getTaxesAndFeesFromSharedPrefs()
    }

    /**
     * Saves user's preferred currency into the shared preferences
     *
     * @param currencyCode
     */
    fun setUserPreferredCurrency(currencyCode: String?) {
        bookingSharedPrefs.edit().putString(
                SharedPreferenceConstants.BookingPrefs.Keys.USER_PREFERRED_CURRENCY,
                currencyCode
        ).apply()
    }

    /**
     * Get user preferred currency from the booking shared prefs
     *
     * NOTE: Calling function on the IO thread to prevent access of shared prefs on the main
     * thread
     *
     * https://android-developers.googleblog.com/2020/09/prefer-storing-data-with-jetpack.html
     */
    suspend fun getUserPreferredCurrency(): CurrencyType? = withContext(Dispatchers.IO) {
        bookingSharedPrefs.getString(
                SharedPreferenceConstants.BookingPrefs.Keys.USER_PREFERRED_CURRENCY,
                null
        )?.getEnumValue<CurrencyType>()
    }

    /**
     * Retrieve taxes and fees from shared preferences if any otherwise retrieve default
     * value.
     *
     * NOTE: Calling function on the IO thread to prevent access of shared prefs on the main
     * thread
     *
     * https://android-developers.googleblog.com/2020/09/prefer-storing-data-with-jetpack.html
     */
    private suspend fun getTaxesAndFeesFromSharedPrefs(): Boolean = withContext(Dispatchers.IO) {
        val isFullPriceDefaultDisplayFFEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FULL_PRICE_DISPLAY
        )
        bookingSharedPrefs.getBoolean(
                SharedPreferenceConstants.BookingPrefs.Keys.getTaxesAndFeesKey(
                        authManager.customerIdOrEmpty
                ),
                isFullPriceDefaultDisplayFFEnabled
        )
    }

    /**
     * LEGAL REQUIREMENT: Countries that require to show full price display as
     * the initial default setting.
     */
    private fun isFullPriceDisplayRequired(): Boolean =
            LocaleUtils.isJPLocale() || LocaleUtils.isUKLocale()

    /**
     * Saves user's preferred rooms and guests details into the shared preferences
     *
     * @param travelerDetailsModel
     */
    fun setTravelerDetailsModel(travelerDetailsModel: TravelerDetailsModel?) {
        val travelerDetailsModelString = Converters.saveTravelerDetailsModel(travelerDetailsModel)
        bookingSharedPrefs.edit().putString(
                SharedPreferenceConstants.BookingPrefs.Keys.USER_TRAVELER_DETAIL,
                travelerDetailsModelString
        ).apply()
    }

    /**
     * Get user's preferred rooms and guests detail from the booking shared prefs
     *
     * NOTE: Calling function on the IO thread to prevent access of shared prefs on the main
     * thread
     *
     * https://android-developers.googleblog.com/2020/09/prefer-storing-data-with-jetpack.html
     */
    suspend fun getTravelerDetailsModel(): TravelerDetailsModel? = withContext(Dispatchers.IO) {
        bookingSharedPrefs.getString(
                SharedPreferenceConstants.BookingPrefs.Keys.USER_TRAVELER_DETAIL,
                null
        )?.let {
            Converters.restoreTravelerDetailsModel(it)
        }
    }

    /**
     * This functions sets the boolean user selection when a user interacts with Studio Res dialog.
     * This saves whether the user has decided to not see the dialog again
     */
    fun setStudioResShowDialogFlag(showDialog: Boolean) {
        bookingSharedPrefs.edit().putBoolean(
                STUDIO_RES,
                showDialog
        ).apply()
    }

    /**
     * This function gets the user's selection for the StudioRes dialog.
     */
    fun getStudioResShowDialogFlag(): Boolean =
            bookingSharedPrefs.getBoolean(
                    STUDIO_RES,
                    false
            )

    /**
     * This function saves when a user has been shown a custom brand dialogue
     * for a specific custom brand. Once they have been shown
     * that dialogue, we don't want to automatically show it again.
     */
    fun setCustomBrandDialogDisplayFlag(brandCode: String, autoDisplay: Boolean) {
        bookingSharedPrefs.edit().putBoolean(
                SharedPreferenceConstants.BookingPrefs.Keys.getCustomBrandDisplayKey(
                        encryptedCustomerId = authManager.encryptedCustomerId,
                        brandCode = brandCode
                ),
                autoDisplay
        ).apply()
    }

    /**
     * This function retrieves the saved value for whether a custom brand
     * dialogue should auto-display for a given brand.  Defaults to true,
     * as we always want to start by showing a user a dialogue the first
     * time they encounter a brand.
     */
    fun getCustomBrandDialogDisplayFlag(brandCode: String): Boolean =
        bookingSharedPrefs.getBoolean(
                SharedPreferenceConstants.BookingPrefs.Keys.getCustomBrandDisplayKey(
                        encryptedCustomerId = authManager.encryptedCustomerId,
                        brandCode = brandCode
                ),
                true
        )
}
