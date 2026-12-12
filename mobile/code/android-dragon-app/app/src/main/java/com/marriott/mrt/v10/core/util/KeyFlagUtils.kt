package com.marriott.mrt.v10.core.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.telephony.TelephonyManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.MainApplication.Companion.instance
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Utility functions for accessing flag values with dynamic keys and rules.
 */
@SuppressWarnings(
    "kotlin:S3776",
    "kotlin:S6511"
) //suppressing SQ as any adjustments would make the code harder to read and manage
class KeyFlagUtils(
        applicationContext: Context,
        applicationScope: CoroutineScope,
        locationManager: LocationManager,
        private val localeManager: LocaleManager,
        private val mrtContentResolver: MRTContentResolver
) {

    private val storeCodeCN = "storeCN"
    private val keyFlagPermutations = mutableListOf<String>()
    private var lastKnownLocale: String? = null
    private var userLocationCountryCode: String? = null

    init {
        fun handleGeoLocation(address: Address?) {
            address?.countryCode?.let { countryCode ->
                userLocationCountryCode = countryCode.lowercase()
            } ?: run {
                // geo location not available - fall back to cell location
                applicationContext.getSystemService(TelephonyManager::class.java)
                        ?.let { telephonyManager ->
                            userLocationCountryCode =
                                    telephonyManager.networkCountryIso?.lowercase()
                        }
            }
        }

        locationManager.requestLastLocation { location ->
            when (location) {
                is LocationSuccess -> {
                    val geocoder = Geocoder(applicationContext, Locale.getDefault())
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        try {
                            geocoder.getFromLocation(
                                    location.latitude,
                                    location.longitude,
                                    1
                            ) { addresses ->
                                handleGeoLocation(addresses.firstOrNull())
                            }
                        } catch (e: Exception) {
                            TLogger.e(KeyFlagUtils::class.simpleName, e.message)
                            // Geocoder throws exceptions if lat/lon is considered invalid or there's no network
                            handleGeoLocation(null)
                        }
                    } else {
                        applicationScope.launch(Dispatchers.IO) {
                            try {
                                handleGeoLocation(
                                        geocoder.getFromLocation(
                                                location.latitude,
                                                location.longitude,
                                                1
                                        )?.firstOrNull()
                                )
                            } catch (e: Exception) {
                                TLogger.e(KeyFlagUtils::class.simpleName, e.message)
                                // Geocoder throws exceptions if lat/lon is considered invalid or there's no network
                                handleGeoLocation(null)
                            }
                        }
                    }
                }

                else -> {
                    handleGeoLocation(null)
                }
            }
        }
    }

    /**
     * Return a list of all permutations of: _{platform}_{app}_{store}_{locale}.
     *
     * Use this to check for map values in various backend responses (config, kill switch, etc.)
     * by appending the permutations to the base key for the value being checked.
     *
     * @return the list of all key flag permutations.
     */
    fun getKeyFlagPermutations(): List<String> {
        // if permutations have never been generated or if the locale has changed, generate them
        val localeCodes = instance.resources.getStringArray(R.array.config_locale_codes)
        if (keyFlagPermutations.isEmpty() || lastKnownLocale != localeCodes[0]) {
            val platformCode = instance.getString(R.string.config_platform_code)
            val appCode = instance.getString(R.string.config_app_code)
            val storeCode = "_${getCurrentStore()}"

            // reset permutations if previously populated and generate new ones with current locale
            lastKnownLocale = localeCodes[0]
            keyFlagPermutations.clear()
            // format: _[platform]_[app]_[store]_[locale]
            for (localeCode in localeCodes) {
                keyFlagPermutations.add(platformCode + appCode + storeCode + localeCode)
                keyFlagPermutations.add(platformCode + appCode + localeCode)
                keyFlagPermutations.add(platformCode + storeCode + localeCode)
                keyFlagPermutations.add(platformCode + localeCode)
                keyFlagPermutations.add(appCode + storeCode + localeCode)
                keyFlagPermutations.add(appCode + localeCode)
                keyFlagPermutations.add(storeCode + localeCode)
                keyFlagPermutations.add(localeCode)
            }
            keyFlagPermutations.add(platformCode + appCode + storeCode)
            keyFlagPermutations.add(platformCode + appCode)
            keyFlagPermutations.add(platformCode + storeCode)
            keyFlagPermutations.add(appCode + storeCode)
            keyFlagPermutations.add(platformCode)
            keyFlagPermutations.add(appCode)
            keyFlagPermutations.add(storeCode)
            keyFlagPermutations.add("") // the key with no flags
        }
        return keyFlagPermutations
    }

    /**
     * Get a value from the provided [map] using the specified [key] as a prefix for all possible
     * key permutations. Priority is given to the most specific permutation (ex. if a match exists
     * for both "key_{platform}_{store}" and "key_{platform}", the more specific
     * "key_{platform}_{store}" value will be returned).
     *
     * @return the found value in the [map] or null if nothing is found
     */
    inline fun <reified T> getValue(key: String, map: Map<String, Any>?): T? {
        map?.let {
            for (keyPermutation in getKeyFlagPermutations()) {
                val value = map[key + keyPermutation]
                if (value != null && value is T) {
                    return value
                }
            }
        }

        return null
    }

    /**
     * Get a value from the provided [valuesWithRulesString] String. This String should be a JSON
     * list that contains one or more objects/Maps that represent a block with a value and optionally
     * a series of rules for when that value should be used.
     *
     * An example of what this looks like:
     * [
     *  {
     *      "minAppVersion": "10.0.0",
     *      "maxAppVersion": "10.1.1",
     *      "someOtherRuleKey": "someOtherRuleCondition"
     *      "value": true
     *  },
     *  {
     *      "value": false
     *  }
     * ]
     *
     * If any of the rule conditions in a block are not satisfied, that block is skipped, the
     * value in that block will not be used, and the next block will be checked.
     *
     * @return The value from the first block in the list that satisfies all conditions. If no
     * satisfying block is found or if the JSON String can't be parsed, this will return null.
     */
    fun getValueWithRules(valuesWithRulesString: String?): String? =
            try {
                val valuesWithRules: List<Map<String, Any?>> = Gson().fromJson(
                        valuesWithRulesString,
                        object : TypeToken<List<Map<String, Any?>>>() {}.type
                )
                getValueWithRules(valuesWithRules)
            } catch (e: Exception) {
                TLogger.e(KeyFlagUtils::class.simpleName, e.message)
                null
            }

    /**
     * Get a value from the provided [valuesWithRules] list. This list contains one or more Maps
     * that represent a block with a value and optionally a series of rules for when that value
     * should be used.
     *
     * An example of what this looks like:
     * [
     *  {
     *      "minAppVersion": "10.0.0",
     *      "maxAppVersion": "10.1.1",
     *      "someOtherRuleKey": "someOtherRuleCondition"
     *      "value": true
     *  },
     *  {
     *      "value": false
     *  }
     * ]
     *
     * If any of the rule conditions in a block are not satisfied, that block is skipped, the
     * value in that block will not be used, and the next block will be checked.
     *
     * @return The value from the first block in the list that satisfies all conditions. If no
     * satisfying block is found, this will return null.
     */
    fun getValueWithRules(valuesWithRules: List<Map<String, Any?>>?): String? {
        if (valuesWithRules == null) {
            return null
        }

        ruleBlock@ for (ruleBlock in valuesWithRules) {
            // check all of the rules in this block and, if satisfied, use its value
            var value: String? = null
            for (ruleKey in ruleBlock.keys) {
                if (ruleKey == RuleKeys.KEY_MIN_APP_VERSION) {
                    val minAppVersion = ruleBlock[ruleKey].getAppVersionValue()
                    if (minAppVersion != null && !Versions.isNewerOrSameVersion(
                                Versions.getSimpleVersionName(), minAppVersion
                        )
                    ) {
                        // app version < minAppVersion - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_MAX_APP_VERSION) {
                    val maxAppVersion = ruleBlock[ruleKey].getAppVersionValue()
                    if (maxAppVersion != null && !Versions.isNewerOrSameVersion(maxAppVersion)) {
                        // app version > maxAppVersion - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_EXCEPT_APP_VERSIONS) {
                    val exceptAppVersions = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (exceptAppVersions?.contains(Versions.getSimpleVersionName()) == true) {
                        // excluded app version matches - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_APP_VERSIONS) {
                    val appVersions = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (appVersions?.contains(Versions.getSimpleVersionName()) != true) {
                        // app version missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_MIN_OS_VERSION) {
                    val minOSVersion = ruleBlock[ruleKey].getOSVersionValue()
                    if (minOSVersion != null && Build.VERSION.SDK_INT < minOSVersion) {
                        // OS Version < minOSVersion - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_MAX_OS_VERSION) {
                    val maxOSVersion = ruleBlock[ruleKey].getOSVersionValue()
                    if (maxOSVersion != null && Build.VERSION.SDK_INT > maxOSVersion) {
                        // OS Version > maxOSVersion - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_EXCEPT_OS_VERSIONS) {
                    val exceptOSVersions = ruleBlock[ruleKey].getOSVersionsListValue()
                    if (exceptOSVersions?.contains(Build.VERSION.SDK_INT) == true) {
                        // excluded OS version matches - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_OS_VERSIONS) {
                    val osVersions = ruleBlock[ruleKey].getOSVersionsListValue()
                    if (osVersions?.contains(Build.VERSION.SDK_INT) != true) {
                        // OS version missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_LANGUAGES) {
                    val languages = ruleBlock[ruleKey].getNormalizedStringListValue()
                    val localeCodes = instance.resources.getStringArray(R.array.config_locale_codes)
                            .map { it.removePrefix("_").lowercase() }
                    if (languages?.any { it in localeCodes } != true) {
                        // user's language missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_LANGUAGE_COUNTRIES) {
                    val languageCountries = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (languageCountries?.contains(
                                Locale.getDefault().country.lowercase()
                        ) != true
                    ) {
                        // user's country missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_LOCALES) {
                    val locales = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (locales?.contains(
                                localeManager.getApplicationLocale().toString().lowercase()
                        ) != true
                    ) {
                        // user's locale missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_STORE) {
                    val stores = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (stores?.contains(getCurrentStore().lowercase()) != true) {
                        // store missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_LOCATION_COUNTRIES) {
                    val countryCodes = ruleBlock[ruleKey].getNormalizedStringListValue()
                    if (userLocationCountryCode.isNullOrEmpty() ||
                        countryCodes?.contains(userLocationCountryCode) != true
                    ) {
                        // user country unknown or country code missing - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_MIN_DATE) {
                    val isDateInRange = ruleBlock[ruleKey].isDateInRange(true)
                    if (!isDateInRange) {
                        // min date invalid or is in the future - rule failed - check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_MAX_DATE) {
                    val isDateInRange = ruleBlock[ruleKey].isDateInRange(false)
                    if (!isDateInRange) {
                        // max date invalid or is in the past - rule failed- check next rule block
                        continue@ruleBlock
                    }
                } else if (ruleKey == RuleKeys.KEY_VALUE) {
                    value = ruleBlock[ruleKey]?.toString()
                    if (value == null) {
                        // value missing - treat as failure - check next rule block
                        continue@ruleBlock
                    }
                } else {
                    // unknown rule - treat as failed - check next rule block
                    continue@ruleBlock
                }
            }
            // all of the rules in this rule block were satisfied - use the value from this block
            if (value != null) {
                return value
            }
        }
        // no rule blocks were satisfied - no value to return
        return null
    }

    /**
     * Try to get a List of String values that are trimmed and lowercase.
     */
    private fun Any?.getNormalizedStringListValue(): List<String>? = try {
        Gson().fromJson<List<String>?>(
                Gson().toJson(this),
                object : TypeToken<List<String>>() {}.type
        ).map { it.trim().lowercase() }
    } catch (e: Exception) {
        TLogger.e(KeyFlagUtils::class.simpleName, e.message)
        null
    }

    /**
     * Try to get a [String] that should represent the app version.
     */
    private fun Any?.getAppVersionValue(): String? = this as? String

    /**
     * Try to get an [Int] that should represent an OS version. This OS version can be compared
     * against the system value [Build.VERSION.SDK_INT].
     */
    private fun Any?.getOSVersionValue(): Int? = when (this) {
        is Double -> (this as? Double)?.toInt()
        is Int -> this
        else -> (this as? String)?.toIntOrNull()
    }

    /**
     * Try to get a List of Ints that should represent OS versions. These versions can be compared
     * against the system value [Build.VERSION.SDK_INT].
     */
    private fun Any?.getOSVersionsListValue(): List<Int>? = try {
        val osVersionsListAny: List<Any> = Gson().fromJson(
                Gson().toJson(this),
                object : TypeToken<List<Any>>() {}.type
        )
        osVersionsListAny.mapNotNull { it.getOSVersionValue() }
    } catch (e: Exception) {
        TLogger.e(KeyFlagUtils::class.simpleName, e.message)
        null
    }

    /**
     * Try to check if the value is a date that's in range based on the [isMinDate] parameter.
     * @return
     *   - true if today >= date and [isMinDate] == true
     *   - true if today <= date and [isMinDate] == false
     *   - false if the above checks fail or the date is invalid
     */
    private fun Any?.isDateInRange(isMinDate: Boolean): Boolean {
        (this as? String)?.let { dateString ->
            val formats: List<Pair<String, Boolean>> = listOf(
                    Pair(
                            mrtContentResolver.getString(R.string.API_DEFAULT_FORMAT),
                        false
                    ), // yyyy-MM-dd
                    Pair(
                            mrtContentResolver.getString(R.string.DATE_TIME),
                        true
                    ) // yyyy-MM-dd'T'HH:mm:ss
            )

            for (format in formats) {
                try {
                    val currentDateString = DateUtils.getCurrentDate(format.first)
                    return if (isMinDate) {
                        // check if currentDate >= minDate
                        if (format.second) {
                            DateUtils.isEqualOrAfterDateTime(
                                    currentDateString,
                                dateString,
                                format.first
                            )
                        } else {
                            DateUtils.isEqualOrAfterDate(
                                    currentDateString,
                                dateString,
                                format.first
                            )
                        }
                    } else {
                        // check if currentDate <= maxDate
                        if (format.second) {
                            DateUtils.isEqualOrAfterDateTime(
                                    dateString,
                                currentDateString,
                                format.first
                            )
                        } else {
                            DateUtils.isEqualOrAfterDate(
                                    dateString,
                                currentDateString,
                                format.first
                            )
                        }
                    }
                } catch (e: Exception) {
                    TLogger.e(KeyFlagUtils::class.simpleName, e.message)
                    // issue parsing date - continue looping through supported formats
                }
            }
        }

        // date is either not a String as expected or is not in a supported format - treat as failure
        return false
    }

    /**
     * @return the code for the Google Play (storeGP) or China (storeCN) build
     */
    private fun getCurrentStore(): String = storeCodeCN
}

object RuleKeys {
    const val KEY_VALUE = "value"
    const val KEY_MIN_APP_VERSION = "minAppVersion"
    const val KEY_MAX_APP_VERSION = "maxAppVersion"
    const val KEY_EXCEPT_APP_VERSIONS = "exceptAppVersions"
    const val KEY_MIN_OS_VERSION = "minOSVersion"
    const val KEY_MAX_OS_VERSION = "maxOSVersion"
    const val KEY_EXCEPT_OS_VERSIONS = "exceptOSVersions"

    // support for the flags below was added in version 10.20.0
    const val KEY_OS_VERSIONS = "OSVersions"
    const val KEY_APP_VERSIONS = "appVersions"
    const val KEY_MIN_DATE = "minDate"
    const val KEY_MAX_DATE = "maxDate"
    const val KEY_LOCALES = "locales"
    const val KEY_LANGUAGES = "languages"
    const val KEY_LANGUAGE_COUNTRIES = "userLanguageCountries"
    const val KEY_LOCATION_COUNTRIES = "userKnownLocationCountries"
    const val KEY_STORE = "storefrontCountries"
}
