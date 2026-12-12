package com.marriott.mrt.core.network.services.config.response

import android.util.Base64
import com.google.gson.annotations.SerializedName
import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.MainApplication.Companion.instance
import com.marriott.mrt.R
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.extensions.cleanToEnglishAndChinese
import com.marriott.mrt.core.extensions.isBase64
import com.marriott.mrt.v10.core.persistence.models.config.CitySuggestionMapping
import com.marriott.mrt.v10.core.persistence.models.config.EarnRedeemConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.config.PartnerPointsProgramModel
import com.marriott.mrt.v10.core.repositories.dem.getString
import org.apache.commons.lang3.StringUtils

/**
 * Provides app config content such as soft/forced upgrade versions and messages, base URLs, etc.
 */
class MobileConfigResponse(
        @SerializedName("configHashMap")
        private var configHashMap: HashMap<String, Any>?
) : BaseConfigResponse() {

    val latestVerAndroid: String?
        /**
         * Get the latest version used for SOFT UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_LATEST_VER_ANDROID)
    val upgradeMsgAndroid: String?
        /**
         * Get the upgrade message used for SOFT UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_UPGRADE_MSG_ANDROID)
    val urgentUpdateVerAndroid: String?
        /**
         * Get the urgent update version used for FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_URGENT_UPDATE_VER_ANDROID)
    val urgentUpgradeMsgAndroid: String?
        /**
         * Get the urgent upgrade message used for FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_URGENT_UPGRADE_MSG_ANDROID)
    val enhancedUrgentUpdateVersion: String?
        /**
         * Get the urgent update version used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_VERSION)
    val enhancedUrgentUpdateTitle: String?
        /**
         * Get the urgent update title used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_TITLE)
    val enhancedUrgentUpdateMessage: String?
        /**
         * Get the urgent update message used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_MESSAGE)
    val enhancedUrgentUpdateIconUrl: String?
        /**
         * Get the urgent update icon URL used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_ICON_URL)
    val enhancedUrgentUpdateLearnMoreUrl: String?
        /**
         * Get the urgent update learn more URL used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_LEARN_MORE_URL)
    val enhancedUrgentUpdateStoreUrl: String?
        /**
         * Get the urgent update store URL used for ENHANCED FORCE UPGRADE
         *
         * @return
         */
        get() = getValue(KEY_ENHANCED_URGENT_UPDATE_STORE_URL)
    val userNotificationMsgVerAndroid: String?
        /**
         * Get the user notification version
         *
         * @return
         */
        get() = getValue(KEY_USER_NOTIFICATION_MSG_VER_ANDROID)
    val userNotificationMsgAndroid: String?
        /**
         * Get the user notification message
         *
         * @return
         */
        get() = getValue(KEY_USER_NOTIFICATION_MSG_ANDROID)
    val noRewardsParticipationProperties: String?
        /**
         * Get the list of marsha codes for properties that do not participate in rewards
         *
         * @return
         */
        get() = getValue(KEY_NO_REWARDS_PARTICIPATION_PROPERTIES)
    val ritzCarltonNoServiceRequests: String?
        /**
         * Get the list of marsha codes for RC properties that do not have service requests
         *
         * @return
         */
        get() = getValue(KEY_RITZ_CARLTON_NO_SERVICE_REQUESTS)
    val brandForfeitingProperties: String?
        /**
         * Get the list of Brand Forfeiting properties that do not want the brand logo to be displayed.
         *
         * @return
         */
        get() = getValue(KEY_BRAND_FORFEITING_PROPERTIES)
    val hotelShuttleProperties: String?
        /**
         * Get the list of properties that support hotel shuttle tracker.
         *
         * @return the list of property codes
         */
        get() = getValue(KEY_HOTEL_SHUTTLE_PROPERTIES)
    val luxuryBrandIdentifiers: String?
        /**
         * @return the list of luxury brand codes
         */
        get() = getValue(KEY_LUXURY_BRAND_IDENTIFIERS)
    val numberOfDaysInRedemptionWindow: String?
        /**
         * Get the redemption window period (in days), if there is one. This value determines whether
         * guests can book through the app, or if they need to complete the reservation on M.com.
         *
         * @return The redemption window period (in days), if there is one.
         */
        get() = getValue(KEY_NUMBER_OF_DAYS_IN_REDEMPTION_WINDOW)
    val baseUrl: String?
        /**
         * Method returns the base url base upon the app flavor.
         *
         *
         * If Application is the Ritz application, then Ritz base url is returned otherwise Marriott's
         * base url
         */
        get() {
            var baseUrl = getValue(KEY_BASE_URL)
            if (StringUtils.isEmpty(baseUrl)) {
                baseUrl = AppConfig.MARRIOTT_BASE_URL
            }
            return baseUrl
        }
    val baseUrlZh: String?
        /**
         * Method returns the china consent base url.
         */
        get() = getValue(KEY_BASE_URL_ZH)

    /** Optional DSAP REST / GQL gateway host override (scheme + host, optional port). */
    val dynamicHostUrl: String?
        get() = getValue(KEY_DYNAMIC_HOST_URL)

    val noLateCheckoutPropertiesUrl: String?
        /**
         * Get the url for a JSON response containing the marsha codes of properties without late check
         * out.
         */
        get() = getValue(KEY_NO_LATE_CHECKOUT_PROPERTIES_URL)
    val onityExclusionListForMobileKey: String?
        get() = getValue(KEY_ONITY_EXCLUSION_LIST_FOR_MOBILE_KEY)
    val lateCheckoutNonFossePropertiesUrl: String?
        /**
         * Get the url for a JSON response containing the marsha codes of non-fosse properties.
         */
        get() = getValue(KEY_LATE_CHECKOUT_NON_FOSSE_PROPERTIES_URL)
    val flexibleDatesRateCodes: String?
        /**
         * Get list of rate codes eligible for flexible dates calendar
         */
        get() = getValue(KEY_FLEXIBLE_DATES_CODES)
    val flexibleDatesRedemptionCodes: String?
        /**
         * Get list of redemption rate codes eligible for flexible dates calendar
         */
        get() = getValue(KEY_FLEXIBLE_DATES_POINTS_CODES)
    val displayRoomNumberProperties: String?
        /**
         * Get the list of marsha codes for properties that will display the room number on the active
         * stay screen
         */
        get() = getValue(KEY_DISPLAY_ROOM_NUMBER_PROPERTIES)
    val qrCodeOfflinePoolSize: String?
        /**
         * Get offline QR code pool size value
         */
        get() = getValue(KEY_QR_CODE_OFFLINE_POOL_SIZE)
    val keyNoComplimentaryUpgradeBrands: String?
        /**
         * Gets the list of excluded brands from complimentary upgrades
         */
        get() = getValue(KEY_NO_COMPLIMENTARY_UPGRADE_BRANDS)
    val keyNoWelcomeGiftBrands: String?
        /**
         * Gets the list of excluded brands from welcome gift
         */
        get() = getValue(KEY_NO_WELCOME_GIFT_BRANDS)
    val keyEliteNightCreditsLimitedBrands: String?
        /**
         * Gets the list of brands with limited elite night credits
         */
        get() = getValue(KEY_ELITE_NIGHT_CREDITS_LIMITED_BRANDS)
    val keyNoEliteGiftUpgradeProperties: String?
        /**
         * Gets the list of Excluded elite gift upgrade properties
         */
        get() = getValue(KEY_NO_ELITE_GIFT_UPGRADE_PROPERTIES)
    val keyNoComplimentaryUpgradeProperties: String?
        /**
         * Gets the list of Excluded upgrade properties for complimentary gift
         */
        get() = getValue(KEY_NO_COMPLIMENTARY_UPGRADE_PROPERTIES)
    val excludedPreferences: String?
        /**
         * Gets the list of Excluded non guaranteed preferences for reservation
         *
         * @return excluded preferences ids
         */
        get() = getValue(KEY_EXCLUDED_PREFERENCES)
    val currentTripsTabForceRefreshThreshold: String?
        /**
         * Get current trips tab force refresh threshold
         *
         * @return threshold in milliseconds
         */
        get() = getValue(KEY_CURRENT_TRIPS_TAB_FORCE_REFRESH_THRESHOLD)
    val activeTripDetailsCardForceRefreshThreshold: String?
        /**
         * Get active trip details card force refresh threshold
         *
         * @return threshold in milliseconds
         */
        get() = getValue(KEY_ACTIVE_TRIP_DETAILS_CARD_FORCE_REFRESH_THRESHOLD)
    val stayDetailsForceRefreshThreshold: String?
        /**
         * Get stay details force refresh threshold
         *
         * @return threshold in milliseconds
         */
        get() = getValue(KEY_STAY_DETAILS_FORCE_REFRESH_THRESHOLD)
    val maxSelectableRatesForSearch: String?
        /**
         * Get max selectable rates for search
         */
        get() = getValue(KEY_MAX_SELECTABLE_RATES_FOR_SEARCH)
    val maxWishlistAllowed: String?
        /**
         * Get max wishlist allowed
         */
        get() = getValue(KEY_MAX_WISHLIST_ALLOWED)
    val maxPropertiesAllowedPerWishlist: String?
        /**
         * Get max properties allowed per wishlist
         */
        get() = getValue(KEY_MAX_PROPERTIES_ALLOWED_PER_WISHLIST)
    val mostLovedProperties: String?
        /**
         * Get most loved properties
         */
        get() = getValue(KEY_MOST_LOVED_PROPERTIES)
    val rewardsAccountRequiredLevelRevenue: String?
        /**
         * Get Rewards Account Required Level Revenue
         *
         * @return String containing Revenue levels separated by ","
         */
        get() = getValue(KEY_REWARDS_ACCOUNT_REQUIRED_LEVEL_REVENUE)
    val nightDetailsBearWithUsMessagingDate: String?
        /**
         * Get Night Details screen Bear With Us Messaging Date
         */
        get() = getValue(KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_DATE_DD_MM_YYYY)
    val nightDetailsBearWithUsMessagingTitle: String?
        /**
         * Get Night Details screen Bear With Us Messaging Title
         */
        get() = getValue(KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_TITLE)
    val nightDetailsBearWithUsMessagingSubTitle: String?
        /**
         * Get Night Details screen Bear With Us Messaging SubTitle
         */
        get() = getValue(KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_SUB_TITLE)
    val adultOnlyProperties: String?
        get() = getValue(KEY_ADULT_ONLY_PROPERTIES)
    val allInclusiveProperties: String?
        get() = getValue(KEY_ALL_INCLUSIVE_PROPERTIES)
    val anaheimDisclaimerProperties: String?
        /**
         * This returns a list of specific properties in Anaheim, California
         * that are required to adhere local legal requirements
         */
        get() = getValue(KEY_ANAHEIM_DISCLAIMER_PROPERTIES)
    val hiddenUIBrandIdentifiers: String?
        /**
         * Get the list of brand identifiers/codes for brands that should have their UI elements hidden
         * (ex. hiding brand logo on filter screens)
         */
        get() = getValue(KEY_HIDDEN_UI_BRAND_IDENTIFIERS)
    val ignorePreloadDBPropertiesLAR: String?
        /**
         * Get the list of property IDs (marsha codes) that the app should intentionally skip
         * the Preload Property DB for on the LAR Search Results screen.
         * On LAR this will force a propertyBasicInfo call for the listed properties once then
         * store property data as per normal caching policies for PropertyRepository.
         */
        get() = getValue(KEY_IGNORE_PRELOAD_DB_PROPERTIES_LAR)
    val customBrands: String?
        /**
         * Get the list of custom brands that will show the new custom brand experience UI
         * feature to the customer. Any brands on this list will show the custom brand experience
         * UI on the RoomList, a new Bottom sheet UI, and on the Reservation Confirmation Screen.
         */
        get() = getValue(KEY_CUSTOM_BRANDS)
    val keyLinkCaliforniaPrivacyActStmtUrl: String?
        /**
         * Get California Privacy Policy URL for Join and Privacy & Account Management screens
         */
        get() = getValue(KEY_LINK_CALIFORNIA_PRIVACY_POLICY_URL)
    val keyLinkCreditCardsUrl: String?
        /**
         * Returns the Credit Cards URL from Artifactory.
         *
         * @return the credit cards URL
         */
        get() = getValue(KEY_LINK_CREDIT_CARDS_URL)
    val lookUpsExpiry: String?
        /**
         * Returns the Expiration in seconds for Look Ups call
         *
         * @return Duration in Seconds
         */
        get() = getValue(LOOK_UPS_EXPIRY)
    val propertyDetailsExpiry: String?
        /**
         * Returns the Expiration in seconds for Property Details call
         *
         * @return Duration in Seconds
         */
        get() = getValue(PROPERTY_DETAILS_EXPIRY)
    val privacyCenterUrlVersion: String?
        /**
         * Returns the url version of privacy Center in setting page.
         */
        get() = getValue(KEY_PRIVACY_CENTER_URL_VERSION)
    val fnaTopOffPoints: String?
        get() = getValue(KEY_FNA_TOP_OFF_POINTS)
    val fraudMitigationAgeRangeLowerBound: String?
        get() = getValue(FRAUD_MITIGATION_AGE_RANGE_LOWER_BOUND)
    val fraudMitigationAgeRangeUpperBound: String?
        get() = getValue(FRAUD_MITIGATION_AGE_RANGE_UPPER_BOUND)
    val fraudMitigationNewAccountDays: String?
        get() = getValue(FRAUD_MITIGATION_NEW_ACCOUNT_DAYS)
    val fraudMitigationMaxPaymentMethods: String?
        get() = getValue(FRAUD_MITIGATION_MAX_PAYMENT_METHODS)
    val fraudMitigationMaxFutureTrips: String?
        get() = getValue(FRAUD_MITIGATION_MAX_FUTURE_TRIPS)

    val defaultProfileRefreshNudgeAskDays: String?
        /**
         * Returns the days as default value for showing profile refresh nudge after first time to sign in
         * @return Duration in days
         */
        get() = getValue(KEY_PROFILE_REFRESH_NUDGE_ASK_DAYS)

    // ENC Limited Brands
    val eliteNightCreditsLimitedBrands: List<EarnSummaryEncLimitedBrand>?
        get() = (
            configHashMap?.get(KEY_ELITE_NIGHT_CREDITS_LIMITED_BRANDS) as?
                List<LinkedTreeMap<String, Double>>
        )?.map {
            EarnSummaryEncLimitedBrand(
                    it.getString("brandCode"),
                    it.getValue("scaleDivisor").toInt()
            )
        }

    //Map key: earnPointsProgram/redeemPointsProgram value: List<PartnerPointsProgramModel>
    val earnRedeemConfigModel: EarnRedeemConfigModel
        get() = EarnRedeemConfigModel(
                (
                        configHashMap?.get(
                                EARN_REDEEM_CONFIG
                        ) as? LinkedTreeMap<String, List<PartnerPointsProgramModel>>
                        )?.get(EARN_POINTS_PROGRAM),
                (
                        configHashMap?.get(
                                EARN_REDEEM_CONFIG
                        ) as? LinkedTreeMap<String, List<PartnerPointsProgramModel>>
                        )?.get(REDEEM_POINTS_PROGRAM)
        )

    val sensitiveDestinationWordList: List<String>?
        get() = (configHashMap?.get(KEY_SEARCH_SENSITIVE_WORDS_LIST) as? List<String>)?.map { word ->
            val decodedWord = if (word.isBase64()) {
                runCatching {
                    val bytes = Base64.decode(word, Base64.NO_WRAP)
                    String(bytes)
                }.getOrDefault(word)
            } else {
                word
            }

            decodedWord.cleanToEnglishAndChinese()
        }

    /**
     * Returns the quick access filter map for city aliases
     *
     * Convert [{aliases: ["上海", "中国上海市上海"], amenities:["pool", "family"]}] to
     * {"上海":["pool", "family"], "中国上海市上海":["pool", "family"]}
     *
     * @return city quick access filter map
     */
    val cityQuickAccessFilterMap: Map<String, List<String>>?
        get() = (configHashMap?.get(CITY_QUICK_ACCESS_FILTERS) as? List<*>?)
            ?.filterIsInstance<Map<String, List<String>>>()
            ?.flatMap { filter ->
                val aliases = filter[KEY_QUICK_FILTERS_CITY_ALIASES].orEmpty()
                val amenities = filter[KEY_QUICK_FILTERS_AMENITIES].orEmpty()
                aliases.map { alias -> alias to amenities }
            }?.toMap()

    /**
     * Returns city suggestion display-name mappings for location auto-suggestions.
     */
    val citySuggestionMappings: Map<String, CitySuggestionMapping>?
        get() = (configHashMap?.get(CITY_SUGGESTION_MAPPINGS) as? List<*>?)
            ?.mapNotNull { item ->
                (item as? Map<*, *>)?.let { mapping ->
                    val query = mapping[KEY_CITY_SUGGESTION_MAPPING_QUERY] as? String
                        ?: return@mapNotNull null
                    val originalSuggestions = (mapping[KEY_CITY_SUGGESTION_MAPPING_ORIGINAL] as? List<*>)
                        ?.filterIsInstance<String>()
                        .orEmpty()
                    val updatedSuggestion = mapping[KEY_CITY_SUGGESTION_MAPPING_UPDATED] as? String
                        ?: return@mapNotNull null
                    query to CitySuggestionMapping(
                            query = query,
                            originalSuggestions = originalSuggestions,
                            updatedSuggestion = updatedSuggestion,
                    )
                }
            }
            ?.toMap()

    /**
     * Returns the China app identifier SRC code
     */
    val chinaAppIdentifier: String?
        get() = getValue(CHINA_APP_IDENTIFIER)

    /**
     * Looks up the value in `configHashMap` for the given key parameter. The app's platform,
     * app type, store, and/or current locale will be appended to the key in all possible
     * combinations, including without any.
     *
     * @param key the base key with no flags
     * @return the value if found or null
     */
    private fun getValue(key: String): String? {
        var value: Any? = null
        if (configHashMap != null) {
            for (keyPermutation in keyFlagPermutations) {
                value = configHashMap!![key + keyPermutation]
                if (value is String &&
                    StringUtils.isNotEmpty(value.toString())
                ) {
                    return value.toString()
                }
            }
        }
        return (value as? String)?.toString()
    }

    private val keyFlagPermutations: MutableList<String> = mutableListOf()
        /**
         * Use this to get the full list of key flag permutations that should be used to check for
         * Config values. This will return just the flags without the base key. For example the full key
         * can be key_[platform]_[app]_[store]_[locale], but this will just contain
         * _[platform]_[app]_[store]_[locale]. This allows us to generate all of the permutations one
         * time and then just append them to any base key later.
         *
         * @return the list of all key flag permutations.
         */
        get() {
            // if permutations have never been generated or if the locale has changed, generate them
            val localeCodes = instance.resources.getStringArray(R.array.config_locale_codes)
            if (field.isEmpty() || lastKnownLocale != localeCodes[0]) {
                val platformCode = instance.getString(R.string.config_platform_code)
                val appCode = instance.getString(R.string.config_app_code)
                var storeCode = "_storeCN"
                // reset permutations if previously populated and generate new ones with current locale
                lastKnownLocale = localeCodes[0]
                field.clear()
                //key format: key_[platform]_[app]_[store]_[locale]
                for (localeCode in localeCodes) {
                    field.add(platformCode + appCode + storeCode + localeCode)
                    field.add(platformCode + appCode + localeCode)
                    field.add(platformCode + storeCode + localeCode)
                    field.add(platformCode + localeCode)
                    field.add(appCode + storeCode + localeCode)
                    field.add(appCode + localeCode)
                    field.add(storeCode + localeCode)
                    field.add(localeCode)
                }
                field.add(platformCode + appCode + storeCode)
                field.add(platformCode + appCode)
                field.add(platformCode + storeCode)
                field.add(appCode + storeCode)
                field.add(platformCode)
                field.add(appCode)
                field.add(storeCode)
                field.add("") // the key with no flags
            }
            return field
        }

    private var lastKnownLocale: String? = null

    companion object {
        // soft upgrade
        private const val KEY_LATEST_VER_ANDROID = "latestVer"
        private const val KEY_UPGRADE_MSG_ANDROID = "upgradeMsg"

        private const val KEY_PRIVACY_CENTER_URL_VERSION = "privacyCenterUrlVersion"

        // force upgrade
        private const val KEY_URGENT_UPDATE_VER_ANDROID = "urgentUpdateVer"
        private const val KEY_URGENT_UPGRADE_MSG_ANDROID = "urgentUpdateMessage"

        // dynamic forced upgrade
        private const val KEY_ENHANCED_URGENT_UPDATE_VERSION = "enhancedUrgentUpdateVersion"
        private const val KEY_ENHANCED_URGENT_UPDATE_TITLE = "enhancedUrgentUpdateTitle"
        private const val KEY_ENHANCED_URGENT_UPDATE_MESSAGE = "enhancedUrgentUpdateMessage"
        private const val KEY_ENHANCED_URGENT_UPDATE_ICON_URL = "enhancedUrgentUpdateIconURL"
        private const val KEY_ENHANCED_URGENT_UPDATE_LEARN_MORE_URL =
                "enhancedUrgentUpdateLearnMoreURL"
        private const val KEY_ENHANCED_URGENT_UPDATE_STORE_URL = "enhancedUrgentUpdateStoreURL"

        // notification
        private const val KEY_USER_NOTIFICATION_MSG_VER_ANDROID = "userNotificationMsgVer"
        private const val KEY_USER_NOTIFICATION_MSG_ANDROID = "userNotificationMsg"

        // base urls
        private const val KEY_BASE_URL = "baseUrl"
        private const val KEY_BASE_URL_ZH = KEY_BASE_URL + "_zh"
        private const val KEY_DYNAMIC_HOST_URL = "dynamicHostUrl"
        private const val KEY_NO_REWARDS_PARTICIPATION_PROPERTIES =
                "NoRewardsParticipationProperties"
        private const val KEY_RITZ_CARLTON_NO_SERVICE_REQUESTS = "RitzCarltonNoServiceRequests"
        private const val KEY_NUMBER_OF_DAYS_IN_REDEMPTION_WINDOW = "numberOfDaysInRedemptionWindow"
        private const val KEY_NO_LATE_CHECKOUT_PROPERTIES_URL =
                "LATE_CHECKOUT_no_late_checkout_properties_v2"
        private const val KEY_LATE_CHECKOUT_NON_FOSSE_PROPERTIES_URL =
                "LATE_CHECKOUT_non_fosse_properties"
        private const val KEY_DISPLAY_ROOM_NUMBER_PROPERTIES = "DisplayRoomNumberProperties"
        private const val KEY_HOTEL_SHUTTLE_PROPERTIES = "HotelShuttleProperties"
        private const val KEY_FLEXIBLE_DATES_CODES = "FlexibleDatesCodes"
        private const val KEY_FLEXIBLE_DATES_POINTS_CODES = "FlexibleDatesPointsCodes"
        private const val KEY_QR_CODE_OFFLINE_POOL_SIZE = "rewardsQRCodePoolSize"
        private const val KEY_BRAND_FORFEITING_PROPERTIES = "BrandForfeitingProperties"
        private const val KEY_LUXURY_BRAND_IDENTIFIERS = "LuxuryBrandIdentifiers"

        // Brand Exclusions
        private const val KEY_NO_COMPLIMENTARY_UPGRADE_BRANDS = "NoComplimentaryUpgradeBrands"
        private const val KEY_NO_WELCOME_GIFT_BRANDS = "NoWelcomeGiftBrands"
        private const val KEY_ELITE_NIGHT_CREDITS_LIMITED_BRANDS = "EliteNightCreditsLimitedBrands"

        // Property exclusions
        private const val KEY_NO_ELITE_GIFT_UPGRADE_PROPERTIES = "NoEliteGiftUpgradeProperties"
        private const val KEY_NO_COMPLIMENTARY_UPGRADE_PROPERTIES =
                "NoComplimentaryUpgradeProperties"
        private const val KEY_ONITY_EXCLUSION_LIST_FOR_MOBILE_KEY = "OnityExclusionPropertyList"
        private const val KEY_EXCLUDED_PREFERENCES = "ExcludedPreferences"

        //Wishlist
        private const val KEY_MAX_WISHLIST_ALLOWED = "maxWishlistAllowed"
        private const val KEY_MAX_PROPERTIES_ALLOWED_PER_WISHLIST =
                "maxPropertiesAllowedPerWishlist"
        private const val KEY_MOST_LOVED_PROPERTIES = "mostLovedProperties"

        //Trips Refresh Thresholds
        private const val KEY_CURRENT_TRIPS_TAB_FORCE_REFRESH_THRESHOLD =
                "currentTripsTabForceRefreshThreshold"
        private const val KEY_ACTIVE_TRIP_DETAILS_CARD_FORCE_REFRESH_THRESHOLD =
                "activeTripDetailsCardForceRefreshThreshold"
        private const val KEY_STAY_DETAILS_FORCE_REFRESH_THRESHOLD =
                "stayDetailsForceRefreshThreshold"

        // Notification Prompt
        private const val KEY_REWARDS_ACCOUNT_REQUIRED_LEVEL_REVENUE =
                "RewardsAccountRequiredLevelRevenue"
        private const val KEY_PROFILE_REFRESH_NUDGE_ASK_DAYS = "defaultProfileRefreshNudgeAskDays"

        //NightDetails Bear With Us Messaging Alert
        private const val KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_DATE_DD_MM_YYYY =
                "nightDetailsBearWithUsMessagingDate_mm_dd_yyyy"
        private const val KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_TITLE =
                "nightDetailsBearWithUsMessagingTitle"
        private const val KEY_NIGHT_DETAILS_BEAR_WITH_US_MESSAGING_SUB_TITLE =
                "nightDetailsBearWithUsMessagingSubTitle"
        private const val KEY_ADULT_ONLY_PROPERTIES = "AdultOnlyProperties"
        private const val KEY_ALL_INCLUSIVE_PROPERTIES = "AllInclusiveProperties"
        private const val KEY_ANAHEIM_DISCLAIMER_PROPERTIES = "anaheimDisclaimerProperties"
        private const val KEY_HIDDEN_UI_BRAND_IDENTIFIERS = "hiddenUIBrandIdentifiers"

        // Search
        private const val KEY_MAX_SELECTABLE_RATES_FOR_SEARCH = "maxSelectableRatesForSearch"

        /**
         * LAR Ignore Preload DB for Properties
         */
        private const val KEY_IGNORE_PRELOAD_DB_PROPERTIES_LAR = "ignorePreloadDBPropertiesLAR"

        private const val KEY_CUSTOM_BRANDS = "customBrands"

        /**
         * Constant California Privacy Policy URL for Join and Privacy & Account Management screens.
         */
        private const val KEY_LINK_CALIFORNIA_PRIVACY_POLICY_URL = "californiaPrivacyActStmtUrl"
        private const val KEY_LINK_CREDIT_CARDS_URL = "creditCardsUrl"

        /**
         * Caching Policies
         */
        private const val LOOK_UPS_EXPIRY = "cacheLookupCodesExpiryInSec"
        private const val PROPERTY_DETAILS_EXPIRY = "cachePropertyExpiryInSec"

        /**
         * Fraud Mitigation
         */
        private const val FRAUD_MITIGATION_AGE_RANGE_LOWER_BOUND = "fmAgeRangeLowerBound"
        private const val FRAUD_MITIGATION_AGE_RANGE_UPPER_BOUND = "fmAgeRangeUpperBound"
        private const val FRAUD_MITIGATION_NEW_ACCOUNT_DAYS = "fmNewAccountThreshold"
        private const val FRAUD_MITIGATION_MAX_PAYMENT_METHODS = "fmCreditCardCountThreshold"
        private const val FRAUD_MITIGATION_MAX_FUTURE_TRIPS = "fmFutureReservationCountThreshold"

        private const val EARN_REDEEM_CONFIG = "EarnAndRedeemConfig" // JSON tag has AND between Earn and Redeem
        const val EARN_POINTS_PROGRAM = "EarnPointsProgram"
        const val REDEEM_POINTS_PROGRAM = "RedeemPointsProgram"
        private const val KEY_FNA_TOP_OFF_POINTS = "fnaTopOffPoints"
        private const val KEY_SEARCH_SENSITIVE_WORDS_LIST = "sensitiveDestinationWordList"

        /**
         * Quick access filters
         */
        const val CITY_QUICK_ACCESS_FILTERS = "quickFiltersByCity"
        const val KEY_QUICK_FILTERS_CITY_ALIASES = "aliases"
        const val KEY_QUICK_FILTERS_AMENITIES = "amenities"

        /**
         * Use the SRC code to identify booking channel
         */
        const val CHINA_APP_IDENTIFIER = "chinaAppIdentifier"

        const val CITY_SUGGESTION_MAPPINGS = "CitySuggestionMappings"
        const val KEY_CITY_SUGGESTION_MAPPING_QUERY = "query"
        const val KEY_CITY_SUGGESTION_MAPPING_ORIGINAL = "originalSuggestions"
        const val KEY_CITY_SUGGESTION_MAPPING_UPDATED = "updatedSuggestion"
    }
}
