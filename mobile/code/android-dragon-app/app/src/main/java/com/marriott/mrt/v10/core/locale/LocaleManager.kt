package com.marriott.mrt.v10.core.locale

import android.content.Context
import com.marriott.mrt.MainApplication
import java.util.Locale

/**
 * Manages returning the correct locale for parts of the app that need to pass the device locale
 * to the back end. This cross references our supported locales with the list of Locales the user
 * has on their device. It then selects the first one on the list that both the app and the user
 * supports. If a match is not found, it defaults to EN-US.
 */
class LocaleManager {

    companion object {

        @JvmStatic
        val INSTANCE by lazy {
            LocaleManager()
        }

        val US = Locale.US
        val UK = Locale.UK
        val FRANCE = Locale.FRANCE
        val SIMPLIFIED_CHINESE = Locale.SIMPLIFIED_CHINESE
        val KOREA = Locale.KOREA
        val JAPAN = Locale.JAPAN
        val GERMANY = Locale.GERMANY
        val ES = Locale("es", "ES")

        private val mrtSupportedLocales = arrayOf(US, UK, FRANCE, SIMPLIFIED_CHINESE, KOREA, JAPAN, GERMANY, ES)

    }

    /*
    the locale of the device based on what Marriott supports. Defaults to EN-US
    if the user selected locale is not supported
     */
    private var _appLocale: Locale = Locale(US.language, US.country)

    init {
        updateLocale(MainApplication.instance.applicationContext)
    }

    /**
     * New Config hit. Lets update our locale deviceLocale
     */
    fun updateLocale(context: Context) {
        val userDeviceLocales = context.applicationContext.resources.configuration.locales
        userDeviceLocales.getFirstMatch(mrtSupportedLocales.map { it.language }.toTypedArray())?.let {
            _appLocale = Locale(it.language, it.country)
        }
        Locale.setDefault(_appLocale)
    }

    /**
     * Returns the device locale. If the user has a locale selected that Marriott doesn't support,
     * then EN-US is defaulted for the user.
     */
    fun getApplicationLocale(): Locale = _appLocale

}
