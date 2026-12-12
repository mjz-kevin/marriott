package com.marriott.mrt.v10.core.repositories.startup_consent

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.StartUpConsentPrefs
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class StartUpConsentRepository @Inject constructor(
        private val startUpConsentBuilder: StartUpConsentBuilder,
        @Named(StartUpConsentPrefs.NAME) val consentSharedPrefs: SharedPreferences,
) {

    companion object {
        private var instance: StartUpConsentRepository? = null

        /**
         * Instance function creation for quick building outside of DI.
         */
        fun getInstance(context: Context): StartUpConsentRepository {
            if (instance == null) {
                val prefs = context.getSharedPreferences(StartUpConsentPrefs.NAME, Context.MODE_PRIVATE)
                val contentResolver = MRTContentResolverImpl(context)

                instance = StartUpConsentRepository(StartUpConsentBuilder(contentResolver), prefs)
            }
            return instance!!
        }
    }

    /**
     * Function that indicates whether sign in is required to start up the SDKs in the app.
     */
    fun isConsentRequiredToStartSDKs(): Boolean {
        val hasConsented = consentSharedPrefs.getBoolean(getConsentKey(), false)
        // Check if the consent for the locale is already accepted
        return !hasConsented
    }

    /**
     * Checked to see if consent is necessary. This is used when determining what to do on Splash etc.
     * Please use isConsentRequiredToStartSDKs if you are trying to determine whether SDKs can run
     * or not.
     */
    fun isConsentRequired(): Boolean {
        // Show startup consent for CN Build, irrespective of the device locale
        val hasConsented = consentSharedPrefs.getBoolean(getConsentKey(), false)
        // Check if the consent for the locale is already accepted
        return !hasConsented
    }

    fun setConsentAccepted(isAccepted: Boolean) {
        consentSharedPrefs.edit().putBoolean(getConsentKey(), isAccepted)?.apply()
    }

    suspend fun getStartUpConsentData(): Pair<String, List<StartUpConsentModel>> {
        return startUpConsentBuilder.build()
    }

    private fun getConsentKey(): String =
        StartUpConsentPrefs.Keys.START_UP_CONSENT_ACCEPTED + Locale.SIMPLIFIED_CHINESE.country
}
