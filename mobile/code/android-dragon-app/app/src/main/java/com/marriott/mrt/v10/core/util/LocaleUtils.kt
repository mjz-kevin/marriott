package com.marriott.mrt.v10.core.util

import android.content.Context
import com.marriott.mrt.MainApplication
import java.util.Locale

/**
 * Utility class for device Locale
 */
object LocaleUtils {

    /**
     * Is the Vietnam country code
     */
    const val VIETNAM_COUNTRY_CODE = "VN"
    const val AUSTRALIA_COUNTRY_CODE = "AU"
    const val BANGLADESH_COUNTRY_CODE = "BD"
    const val BHUTAN_COUNTRY_CODE = "BT"
    const val CAMBODIA_COUNTRY_CODE = "KH"
    const val FIJI_COUNTRY_CODE = "FJ"
    const val FRENCH_POLYNESIA_COUNTRY_CODE = "PF"
    const val GUAM_COUNTRY_CODE = "GU"
    const val HONG_KONG_COUNTRY_CODE = "HK"
    const val MARCO_COUNTRY_CODE = "MO"
    const val INDIA_COUNTRY_CODE = "IN"
    const val INDONESIA_COUNTRY_CODE = "ID"
    const val JAPAN_COUNTRY_CODE = "JP"
    const val MACAU_COUNTRY_CODE = "MO"
    const val MALAYSIA_COUNTRY_CODE = "MY"
    const val MALDIVES_COUNTRY_CODE = "MV"
    const val NEPAL_COUNTRY_CODE = "NP"
    const val NEW_CALEDONIA_COUNTRY_CODE = "NC"
    const val NEW_ZEALAND_COUNTRY_CODE = "NZ"
    const val PAKISTAN_COUNTRY_CODE = "PK"
    const val PHILIPPINES_COUNTRY_CODE = "PH"
    const val SINGAPORE_COUNTRY_CODE = "SG"
    const val SRI_LANKA_COUNTRY_CODE = "LK"
    const val TAIWAN_COUNTRY_CODE = "TW"
    const val THAILAND_COUNTRY_CODE = "TH"
    const val WESTERN_SAMOA_COUNTRY_CODE = "WS"

    private val asiaPacificCountryCodeList = listOf(
        AUSTRALIA_COUNTRY_CODE,
        BANGLADESH_COUNTRY_CODE,
        BHUTAN_COUNTRY_CODE,
        CAMBODIA_COUNTRY_CODE,
        FIJI_COUNTRY_CODE,
        FRENCH_POLYNESIA_COUNTRY_CODE,
        GUAM_COUNTRY_CODE,
        HONG_KONG_COUNTRY_CODE,
        INDIA_COUNTRY_CODE,
        INDONESIA_COUNTRY_CODE,
        JAPAN_COUNTRY_CODE,
        MACAU_COUNTRY_CODE,
        MALAYSIA_COUNTRY_CODE,
        MALDIVES_COUNTRY_CODE,
        NEPAL_COUNTRY_CODE,
        NEW_CALEDONIA_COUNTRY_CODE,
        NEW_ZEALAND_COUNTRY_CODE,
        PHILIPPINES_COUNTRY_CODE,
        SINGAPORE_COUNTRY_CODE,
        SRI_LANKA_COUNTRY_CODE,
        TAIWAN_COUNTRY_CODE,
        THAILAND_COUNTRY_CODE,
        VIETNAM_COUNTRY_CODE,
        WESTERN_SAMOA_COUNTRY_CODE
    )

    fun isAsiaPacificLocal(countryCode: String) = asiaPacificCountryCodeList.contains(countryCode)

    /**
     * Is the device Locale based on US
     */
    fun isUSLocale() = Locale.US.country.contentEquals(Locale.getDefault().country)

    /**
     * Is the device Locale based on United Kingdom (UK)
     */
    fun isUKLocale() = Locale.UK.country.contentEquals(Locale.getDefault().country)

    /**
     * Is the device Locale based on Korea
     */
    fun isKRLocale() = Locale.KOREA.country.contentEquals(Locale.getDefault().country)

    /**
     * Is the device Locale based on Japan
     */
    fun isJPLocale() = Locale.JAPAN.country.contentEquals(Locale.getDefault().country)

    /**
     * Is the device Locale based on China
     */
    fun isCNLocale() = Locale.CHINA.country.contentEquals(Locale.getDefault().country)

    /**
     * Is the device Locale or input Code based on Hong Kong, Macau, Taiwan
     */
    fun isHMTLocale(code: String? = Locale.getDefault().country) =
        when (code) {
            HONG_KONG_COUNTRY_CODE,
            MARCO_COUNTRY_CODE,
            TAIWAN_COUNTRY_CODE -> true

            else -> false
        }

    /**
     * Is the device Locale based on Germany
     */
    fun isDELocale() = Locale.GERMANY.country.contentEquals(Locale.getDefault().country)

    /**
     * Method checks if current locale is Chinese.
     *
     * @return `true` if current locale is Chinese otherwise `false`.
     */
    fun isChineseLocale(): Boolean {
        val locale = getCurrentLocale(MainApplication.getInstance())
        return locale.language.equals(Locale.CHINA.language) ||
            locale.language.equals(Locale.CHINESE.language) ||
            locale.language.equals(Locale.SIMPLIFIED_CHINESE.language) ||
            locale.language.equals(Locale.TRADITIONAL_CHINESE.language)
    }

    /**
     * Method to check if the current device language is English
     *
     * @return returns true if the current device language is English
     */
    fun isEnglishLocale(): Boolean {
        return Locale.getDefault().language.equals(Locale.ENGLISH.language)
    }

    /**
     * Method to check if the current device language is Korean
     *
     * @return
     * if the current device language is Korean, returns true,
     * otherwise, return false
     */
    fun isKoreanLocale(): Boolean {
        return Locale.getDefault().language.equals(Locale.KOREAN.language)
    }

    private fun getCurrentLocale(mContext: Context?): Locale =
        if (mContext == null) {
            Locale.getDefault()
        } else {
            val config = mContext.resources.configuration
            val list = config.locales
            list[0]
        }

    /**
     * Method checks if current locale is simplified chinese-only for Chinese Mainland
     * Not Traditional - Taiwan, Hong Kong
     */
    fun isMainlandChinaLocale(): Boolean {
        val locale: Locale = Locale.getDefault()
        return (
            locale.country.equals(Locale.SIMPLIFIED_CHINESE.country, true) &&
                locale.language.equals(Locale.SIMPLIFIED_CHINESE.language, true)
            )
    }

    /**
     * checks for china locale and if app is a china build
     */
    fun isChinaMarketCustomer(): Boolean = isChineseLocale()

    /**
     * get current locale country
     */
    fun getCurrentLocaleCountry(): String = Locale.getDefault().country

    /**
     * Returns the current language in the device
     */
    fun getDeviceLanguage(): String = Locale.getDefault().language

    /***
     * when change [Simplified Chinese] to [Traditional Chinese], app need to refresh data.
     * Returns the current language in the device.
     */
    fun getDeviceLanguageOrTag(): String {
        return if (Locale.CHINA.language == Locale.getDefault().language) {
            Locale.getDefault().toLanguageTag()
        } else {
            getDeviceLanguage()
        }
    }

    /**
     * Method to check if the current device language is in supported locales
     *
     * @return
     * if the current device language is in list of supported locales, returns true,
     * otherwise, return false
     */
    fun isLocaleLanguageSupported(): Boolean {
        val locale = getCurrentLocale(MainApplication.getInstance()).language
        val supportedLocales = arrayOf(
            Locale.US,
            Locale.UK,
            Locale.FRANCE,
            Locale.SIMPLIFIED_CHINESE,
            Locale.KOREA,
            Locale.JAPAN,
            Locale.GERMANY,
            Locale("es", "ES"),
            Locale("es", "US")
        )
        return supportedLocales.any {
            it.language.contentEquals(locale, true)
        }
    }
}
