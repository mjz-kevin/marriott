package com.marriott.mrt.v10.core.persistence.models.config

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.extensions.runIfNullOrEmpty
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.network.services.config.response.MobileConfigResponse.Companion.EARN_POINTS_PROGRAM
import com.marriott.mrt.core.network.services.config.response.MobileConfigResponse.Companion.REDEEM_POINTS_PROGRAM
import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_DEFAULT
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_DOMESTIC
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_GOLD
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_INTERNATIONAL
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_MOBILE_ARRIVAL
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_NON_RESORT
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_PLATINUM
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_RESORT
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.StringConstants

/**
 * Data model to collect and hold configuration data in a single location. This includes content
 * like forced updates, welcome gift messages, brand forfeiting properties, etc.
 *
 * @property dttProperties list of property ids migrated to using DTT UXL
 * @property allPropertiesUseDTT true if all properties migrated to DTT UXL otherwise false
 */
@Entity
data class ConfigModel(
        @PrimaryKey
        val primaryKey: String = "ConfigPrimaryKey",
        val configLastModified: String?,
        val contentLastModified: String?,
        val dttLastModified: String?,
        val lateCheckoutDisabledPropertiesLastModified: String?,
        val enhancedUrgentUpdate: EnhancedUrgentUpdateModel?,
        val urgentUpdate: UrgentUpdateModel?,
        val softUpdate: SoftUpdateModel?,
        var lastShownSoftUpdateVersion: String?,
        val notification: NotificationModel?,
        var lastShownNotificationVersion: String?,
        val noRewardsParticipationProperties: List<String>,
        @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
        val welcomeGiftMessages: Map<String, String>,
        val welcomeGiftMessagesV2: WelcomeGiftMessages,
        val adultOnlyProperties: List<String>,
        val allInclusiveProperties: List<String>,
        val brandForfeitingProperties: List<String>,
        val hotelShuttleTrackerProperties: List<String>,
        val luxuryBrandCodes: List<String>,
        val numberOfDaysInRedemptionWindow: Int,
        val lateCheckoutDisabledPropertiesUrl: String?,
        val lateCheckoutDisabledProperties: List<LateCheckoutDisabledPropertyModel>,
        val flexibleDatesCodes: List<String>,
        val qrCodePoolSize: Int,
        val baseUrl: String,
        val baseUrlZh: String,
        val dynamicHostUrl: String? = null,
        val memberCardDiningLinkUrl: String,
        val ccpaLinkUrl: String,
        val mNativeAppPhoneNumbers: Map<String, String>?,
        val mobileNativeAppLinks: Map<String, String> = emptyMap(),
        val mobilePasswordRulesHashMap: Map<String, Rules>? = emptyMap(),
        val noComplimentaryUpgradeBrands: List<String>,
        val noWelcomeGiftBrands: List<String>,
        val eliteNightCreditsLimitedBrands: List<EarnSummaryEncLimitedBrand>,
        val noComplimentaryUpgradeProperties: List<String>,
        val noEliteGiftUpgradeProperties: List<String>,
        val summaryOfChargesUrl: String,
        val onityExclusionListForMobileKey: List<String>,
        val excludedPreferences: List<String>,
        val maxWishlistAllowed: Int,
        val maxPropertiesAllowedPerWishlist: Int,
        val currentTripsTabForceRefreshThreshold: Long,
        val activeTripDetailsCardForceRefreshThreshold: Long,
        val stayDetailsForceRefreshThreshold: Long,
        val rewardsAccountRequiredLevelRevenue: List<String>,
        val nightDetailsBearWithUsMessagingDate_mm_dd_yyyy: String,
        val nightsDetailBearWithUsMessagingTitle: String,
        val nightsDetailBearWithUsMessagingSubTitle: String,
        val hiddenUIBrandIdentifiers: List<String>,
        val californiaPrivacyActStmtUrl: String,
        val creditCardsUrl: String,
        val lookUpsExpiry: Long,
        val propertyDetailsExpiry: Long,
        val fraudMitigationAgeRangeLowerBound: Int = 0,
        val fraudMitigationAgeRangeUpperBound: Int = 180,
        val fraudMitigationNewAccountDays: Int = 90,
        val fraudMitigationMaxPaymentMethods: Int = 7,
        val fraudMitigationMaxFutureTrips: Int = 30,
        val anaheimDisclaimerProperties: List<String>,
        val ignorePreloadDBPropertiesLAR: List<String>,
        val mostLovedProperties: List<String>,
        val dttProperties: List<String>,
        val allPropertiesUseDTT: Boolean,
        val privacyCenterUrlVersion: String,
        val defaultProfileRefreshNudgeAskDays: Int = 45,
        val customBrands: List<String>,
        val earningSummaryBrandShops: List<EarningSummaryBrandShops>,
        val maxSelectableRatesForSearch: Int,
        val earnRedeemConfigModel: EarnRedeemConfigModel,
        val fnaTopOffPoints: String? = null,
        val sensitiveDestinationWordList: List<String>? = null,
        val cityQuickAccessFilterMap: Map<String, List<String>>? = null,
        val citySuggestionMappings: Map<String, CitySuggestionMapping>? = null,
        val chinaAppIdentifier: String? = null
) : BaseModel(currentModelVersion = 6)

data class CitySuggestionMapping(
    val query: String,
    val originalSuggestions: List<String>,
    val updatedSuggestion: String,
)

data class EnhancedUrgentUpdateModel(
        val minAppVersion: String,
        val title: String?,
        val message: String?,
        val iconUrl: String?,
        val learnMoreUrl: String?,
        val storeUrl: String?
)

data class UrgentUpdateModel(
        val minAppVersion: String,
        val message: String?
)

data class SoftUpdateModel(
        val minAppVersion: String,
        val message: String?
)

data class NotificationModel(
        val messageVersion: String,
        val message: String?
)

data class LateCheckoutDisabledPropertyModel(
        val propertyCode: String,
        val pmsType: String
)

data class EarningSummaryBrandShops(
        val brandCode: String,
        val shopUrl: String,
        val imageUrl: String
)

/**
 * Represents the TTL (time-to-live)
 * boundaries for a dynamic cache policy
 * entry.
 *
 * @property lowerBound the TTL
 * value (in seconds) for refresh.
 *
 * @property upperBound the TTL
 * value (in seconds) for expiration.
 */
data class DynamicCachePolicy(
    val lowerBound: Long?,
    val upperBound: Long?
)

/**
 * Container for all gift card
 * TTL (time-to-live) configuration values.
 *
 * The mobile config provides two separate TTL policies:
 * - [giftCardListPolicy]: TTL rules for the main list of GCs.
 * - [giftCardTransactionPolicy]: TTL rules for the individual
 * GC transactions.
 * - [newGiftCardNotificationPolicy]: TTL rules for new gift card polling.
 *
 * These values are used to configure cache expiration and
 * refresh behavior within the GiftCardsRepository.
 */
data class GiftCardTtlConfig(
    val giftCardListPolicy: DynamicCachePolicy?,
    val giftCardTransactionPolicy: DynamicCachePolicy?,
    val newGiftCardNotificationPolicy: DynamicCachePolicy?
)

data class EarnSummaryEncLimitedBrand(
        val brandCode: String,
        val divisor: Int
)

data class PartnerPointsProgramModel(
        val programId: String,
        val points: Int,
        val usdValue: Double,
        val isExact: Boolean
)

data class EarnRedeemConfigModel(
        @SerializedName(EARN_POINTS_PROGRAM)
        val earnPointsProgramModel: List<PartnerPointsProgramModel>?,
        @SerializedName(REDEEM_POINTS_PROGRAM)
        val redeemPointsProgramModel: List<PartnerPointsProgramModel>?
)

/**
 * The elite benefits welcome gift content.
 *
 * Elite members are eligible for different welcome gifts upon arrival at the property.
 * The type of welcome gift they are eligible for is determined by the brand, member level,
 * and whether property is a resort. As such, welcome gifts will vary per reservation.
 *
 * @property welcomeGiftMessageKeys the map providing the welcome gift type for a given brand, member level, and resort flag.
 * The key should be dynamically generated and follow the structure below:
 * ```
 * {brand code}_{Gold|Platinum}_{Resort|NonResort}
 * ```
 * For example, 'AR_Gold_Resort' is the expected key for gold members staying at non-resort AC Hotels properties.
 * See example of key-values below.
 *
 * ```
 *     "Welcome_Gift_Message_Keys": {
 *       "AR_Gold_NonResort": "Benefits250",
 *       "AR_Platinum_NonResort": "Benefits500FB",
 *       "AL_Gold_NonResort": "Benefits250",
 *       "AL_Platinum_NonResort": "Benefits500FB",
 *       "AL_Platinum_Resort": "Benefits500FB",
 *       "AK_Gold_NonResort": "Benefits500",
 *       "AK_Platinum_NonResort": "Benefits1000FB",
 *       "AK_Platinum_Resort": "Benefits1000FB",
 *       ...
 * ```
 * @property welcomeGiftMessageKeys the map providing the localized welcome gift message for a given benefit type.
 * The key is the benefit type returned in [welcomeGiftMessageKeys] with the locale appended dynamically by the app.
 * See example of key-values below.
 * ```
 *    "Welcome_Gift_Message_Strings": {
 *       "Benefits250": "Enjoy a welcome gift of 250 points.",
 *       "Benefits250_de": "Freuen Sie sich auf ein Willkommensgeschenk in Form von 250 Punkten.",
 *       "Benefits250_es": "Disfrute de un regalo de bienvenida de 250 puntos.",
 *       "Benefits250_fr": "Profitez d’un cadeau de bienvenue de 250 points.",
 *       "Benefits250_it": "Ricevete un regalo di benvenuto di 250 punti.",
 *       "Benefits250_ja": "ウェルカムギフトとして250ポイントを進呈します。",
 *       "Benefits250_ko": "웰컴 기프트로 250 포인트를 드립니다.",
 *       "Benefits250_pt": "Você ganhou 250 pontos de boas-vindas.",
 *       ...
 *  ```
 */
data class WelcomeGiftMessages(
        // Maps a welcome gift to welcome gift, e.g. "AR_Gold_NonResort" -> "Benefits250"
        val welcomeGiftMessageKeys: Map<String, String>,
        // Maps a welcome gift to welcome gift message, e.g. "Benefits250" -> "Enjoy a welcome gift of 250 points."
        val welcomeGiftMessageStrings: Map<String, String>
)

/**
 * Gets the generic url for native app link. This may not always include the base url
 * (https://www.marriott.com, etc.). To generate the full url, use [getFullMobileNativeAppLink].
 *
 * @param key
 *
 * @return value for the key
 */
fun ConfigModel.getGenericMobileNativeAppLink(
        key: String,
        contentResolver: MRTContentResolver
): String =
        getMapValue(key = key, map = mobileNativeAppLinks, contentResolver = contentResolver)

/**
 * Gets the full url for the native app link. If the native app link is just a path (starts with /),
 * this will prepend the baseUrl based on the device's locale.
 */
fun ConfigModel.getFullMobileNativeAppLink(
        key: String,
        contentResolver: MRTContentResolver
): String =
        getGenericMobileNativeAppLink(
                key = key,
                contentResolver = contentResolver
        ).let { nativeAppLink ->
            if (nativeAppLink.startsWith("/")) {
                baseUrl + nativeAppLink
            } else {
                nativeAppLink
            }
        }

fun ConfigModel.getGenericMobileNativeAppPhoneNumbers(
        key: String,
        memberLevelDescription: String? = null,
        contentResolver: MRTContentResolver
): String = getMapValue(
        key = key,
        map = mNativeAppPhoneNumbers ?: emptyMap(),
        memberLevelDescription = memberLevelDescription,
        contentResolver = contentResolver
)

fun ConfigModel.getMobilePasswordRules(key: String) = mobilePasswordRulesHashMap?.let {
    val localeCode = StringConstants.UNDERSCORE + LocaleUtils.getDeviceLanguage()
    mobilePasswordRulesHashMap[key + localeCode] ?: mobilePasswordRulesHashMap[key]
}

fun ConfigModel.getWhatToExpectUrl(
        propertyCode: String,
        brandId: String,
        contentResolver: MRTContentResolver
): String =
        "${
            getFullMobileNativeAppLink(
                    // Check if brand code is Ritz-Carlton or not
                    if (BrandConstants.BRAND_RZ.contentEquals(
                                brandId
                        ) || BrandConstants.BRAND_ZC.contentEquals(brandId)
                    ) {
                        ConfigModelKeys.KEY_RITZ_WHAT_TO_EXPECT_URL
                    } else {
                        ConfigModelKeys.KEY_WHAT_TO_EXPECT_URL
                    },
                    contentResolver
            )
        }$propertyCode?mimdevice=app"

fun ConfigModel.getGlobalReservationNumber(
        memberLevelDescription: String? = null,
        contentResolver: MRTContentResolver
) =
        getGenericMobileNativeAppPhoneNumbers(
                key = ConfigModelKeys.KEY_GLOBAL_RESERVATIONS,
                memberLevelDescription = memberLevelDescription,
                contentResolver = contentResolver
        )

/**
 * Generates a key to get the welcome message based on the provided parameters.
 *
 *
 * The key is structured as follows by order of importance:
 *
 *
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum'][brandId/'Resort']_{language}
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum'][brandId/'Resort']
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum']['Default']_{language}
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum']['Default']
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum']_{language}
 * mobileArrival['Domestic'/'International']['Gold'/'Platinum']
 *
 * @param brandId
 * @param isPlatinumConsumer
 * @param isResort
 * @return The welcome message based on the provided parameters.
 */
@Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
fun ConfigModel.getMobileNativeAppEliteBenefitCheckInWelcomeMessage(
        brandId: String?,
        isPlatinumConsumer: Boolean,
        isResort: Boolean,
        isDomestic: Boolean,
        contentResolver: MRTContentResolver
): String {
    val baseMessageKey: String =
            getEliteBenefitCheckInWelcomeMessageKey(isDomestic, isPlatinumConsumer)

    return if (isResort && !BrandConstants.BRAND_RZ.contentEquals(
                brandId
        ) && !BrandConstants.BRAND_ZC.contentEquals(brandId) &&
        !BrandConstants.BRAND_GE.contentEquals(brandId)
    ) {
        // add "Resort" to key if it's a resort property, excluding Ritz and Gaylord properties
        getMapValue(
                key = baseMessageKey + KEY_RESORT,
                map = welcomeGiftMessages,
                contentResolver = contentResolver
        )
    } else {
        // add brand ID to key for all other properties
        getMapValue(
                key = baseMessageKey + brandId,
                map = welcomeGiftMessages,
                contentResolver = contentResolver
        ).runIfNullOrEmpty {
            // add "Default" to key and check for that value
            getMapValue(
                    key = baseMessageKey + KEY_DEFAULT,
                    map = welcomeGiftMessages,
                    contentResolver = contentResolver
            )
        }.runIfNullOrEmpty {
            // check for the base key
            getMapValue(
                    key = baseMessageKey,
                    map = welcomeGiftMessages,
                    contentResolver = contentResolver
            )
        }.orEmpty()
    }
}

/**
 * Returns elite benefits welcome gift message displayed during check in.
 *
 * There are different welcome gifts an elite member may be eligible for during their stay
 * This is determined by the brand, member level, and resort flag.
 *
 * This function performs two look ups inside our welcome gift content:
 * - The first lookup is used to determine which welcome gift they are eligible for.
 * - The second lookup gets the user-facing message (localized) for that welcome gift.
 *
 * See [WelcomeGiftMessages] for more details how welcome gift content is structured.
 *
 * @param brandId the brand code
 * @param currentLevelCode the current rewards level code
 * @param isResort whether the property is a resort
 * @param contentResolver the content resolver
 */
fun ConfigModel.getMobileNativeAppEliteBenefitCheckInWelcomeMessageV2(
        brandId: String?,
        currentLevelCode: String,
        isResort: Boolean,
        contentResolver: MRTContentResolver
): String {
    // Generate key using parameters, e.g. AR_Gold_NonResort
    val key = generateWelcomeGiftBenefitKey(brandId, currentLevelCode, isResort)

    // Now use generated key to get the welcome gift benefit,
    // e.g. AR_Gold_NonResort -> Benefits250
    val welcomeGiftKey = welcomeGiftMessagesV2.welcomeGiftMessageKeys[key]

    // Use welcome gift as key to get the welcome gift message string,
    // e.g. Benefits250 -> "Enjoy a welcome gift of 250 points."
    val welcomeMessageString = welcomeGiftKey?.let {
        getMapValue(
                key = it,
                map = welcomeGiftMessagesV2.welcomeGiftMessageStrings,
                contentResolver = contentResolver
        )
    }.orEmpty()

    return welcomeMessageString
}

/**
 * Generates key to lookup the welcome gift benefit for an eligible member's reservation.
 *
 * The generated key will use following structure:
 * ```
 * {brand code}_{Gold|Platinum}_{Resort|NonResort}
 * ```
 *
 * @param brandId the brand code
 * @param currentLevelCode the current rewards level code
 * @param isResort whether the property is a resort
 * @return string key using the provided parameters, e.g. 'AR_Gold_NonResort'
 */
fun generateWelcomeGiftBenefitKey(
        brandId: String?,
        currentLevelCode: String,
        isResort: Boolean
): String {
    // Generate key using parameters, e.g. AR_Gold_NonResort
    return buildString {
        // add brand code
        append("${brandId}_")

        // add rewards level
        val level = if (RewardLevelTypes.isPlatinumMember(currentLevelCode)) {
            KEY_PLATINUM
        } else {
            KEY_GOLD
        }
        append("${level}_")

        // add resort tag
        val resort = if (isResort) {
            KEY_RESORT
        } else {
            KEY_NON_RESORT
        }
        append(resort)
    }
}

fun ConfigModel.getWelcomeGiftMessage(
        brandId: String?,
        currentLevelCode: String,
        isResort: Boolean,
        isDomestic: Boolean,
        contentResolver: MRTContentResolver,
        isWelcomeGiftMessageV2Enabled: Boolean
): String {
    return if (isWelcomeGiftMessageV2Enabled) {
        getMobileNativeAppEliteBenefitCheckInWelcomeMessageV2(
                brandId,
                currentLevelCode,
                isResort,
                contentResolver
        )
    } else {
        getMobileNativeAppEliteBenefitCheckInWelcomeMessage(
                brandId,
                RewardLevelTypes.isPlatinumMember(currentLevelCode),
                isResort,
                isDomestic,
                contentResolver
        )
    }
}

/**
 * Generates the base message key depending on the user's country and rewards level. This will
 * be used to get the welcome message from [ContentResponse].
 *
 * @param isDomestic
 * @param isPlatinumConsumer
 * @return The base message key that can be used to get the welcome message from [ ]
 */
@Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
private fun getEliteBenefitCheckInWelcomeMessageKey(
        isDomestic: Boolean,
        isPlatinumConsumer: Boolean
) = //mobileArrival
        KEY_MOBILE_ARRIVAL +
                //Domestic or International
                (if (isDomestic) KEY_DOMESTIC else KEY_INTERNATIONAL) +
                //Platinum or Gold
                (if (isPlatinumConsumer) KEY_PLATINUM else KEY_GOLD)

/**
 * Look up the value in Map. Links will be searched for
 * with all combinations of the following parameters:
 * <p>
 * key_{platform}_[rewardsProgramType]_[memberLevelDescription]_{locale}
 *
 * @return the value found for the provided key, first checking with parameters appended.
 */
fun getMapValue(
        key: String,
        map: Map<String, String>,
        memberLevelDescription: String? = null,
        rewardsProgramType: String = Rewards.REWARDS_PROGRAM_TYPE_MARRIOTT,
        contentResolver: MRTContentResolver
): String {
    var value: String?
    val platformCode = contentResolver.getString(R.string.config_platform_code)
    val localeCodes = contentResolver.getStringArray(R.array.config_locale_codes)

    for (localeCode in localeCodes) {
        // key_[android/ios]_[HGA]_[locale]
        value =
                map[key + platformCode + StringConstants.UNDERSCORE + rewardsProgramType + localeCode]

        // key_[HGA]_[locale]
        value =
                value.runIfNullOrEmpty { map[key + StringConstants.UNDERSCORE + rewardsProgramType + localeCode] }

        // key_[android/ios]_[locale]
        value = value.runIfNullOrEmpty { map[key + platformCode + localeCode] }

        // key_[memberLevel]_[locale]
        value = value.runIfNullOrEmpty {
            if (memberLevelDescription?.isNotEmpty() == true) {
                map[key + "_$memberLevelDescription" + localeCode]
            } else {
                null
            }
        }

        // key_[locale]
        value = value.runIfNullOrEmpty { map[key + localeCode] }

        if (!value.isNullOrEmpty()) return value
    }

    // key_[android/ios]_[HGA]
    value = map[key + platformCode + StringConstants.UNDERSCORE + rewardsProgramType]

    // key_[HGA]
    value = value.runIfNullOrEmpty { map[key + StringConstants.UNDERSCORE + rewardsProgramType] }

    // key_[android/ios]
    value = value.runIfNullOrEmpty { map[key + platformCode] }

    // key_[memberLevel]
    value = value.runIfNullOrEmpty {
        if (memberLevelDescription?.isNotEmpty() == true) {
            map[key + "_$memberLevelDescription"]
        } else {
            null
        }
    }

    // key
    value = value.runIfNullOrEmpty { map[key] }

    return value.orEmpty()
}

object ConfigModelKeys {
    /**
     * Constants used in Config database table for KEYS in Lists/Maps
     */
    const val KEY_ONE_TIME_PASSWORD_SUPPORT = "oneTimePasswordSupport"
    const val KEY_SMS_TERMS_CONDITION_PAGE_URL = "smsTermsConditionPageUrl"
    const val KEY_MISSING_PAST_STAY_URL = "accountMissingStayRequestUrl"
    const val KEY_LOYALTY_PROGRAM_TERMS_CONDITIONS_URL = "accountLoyaltyProgramTermsConditionsUrl"
    const val KEY_LOYALTY_EARN_REDEEM_TERMS_CONDITIONS_URL = "redeemPageTermsAndConditionsUrl"
    const val KEY_FIND_RESERVATION_URL = "findReservationUrl"
    const val KEY_VISTANA_DIRECT_NUMBER = "vistanaDirect"
    const val KEY_WHAT_TO_EXPECT_URL = "whatToExpectUrl"
    const val KEY_RITZ_WHAT_TO_EXPECT_URL = "ritzWhatToExpectUrl"
    const val KEY_PET_POLICY_URL = "petPolicyMarriottURL"

    /**
     * Constants Booking Home web linkouts
     */
    const val KEY_LINK_BRAND_HOMES_VILLAS_URL = "brandHomesVillas"

    /**
     * Constants Hotel Details Reviews web linkouts
     */
    const val KEY_LINK_HOTEL_REVIEWS_LITE_URL = "hotelReviewsLiteUrl"

    /**
     * Constants Join Screen web linkouts
     */
    const val KEY_LINK_VIEW_TERMS_COLLECTION_USER_PERSONAL_DATA_URL =
            "legalTermsCollectionUserPersonalDataUrl"
    const val KEY_LINK_VIEW_TERMS_PROVISIONS_PERSONAL_DATA_URL =
            "legalTermsProvisionsPersonalDataUrl"
    const val KEY_LINK_VIEW_TERMS_PERSONAL_DATA_USE_MARKETING_URL =
            "legalTermsPersonalDataUseMarketingUrl"
    const val KEY_LINK_VIEW_TERMS_PROVISION_DATA_USE_MARKETING_URL =
            "legalTermsProvisionDataUseMarketingUrl"
    const val KEY_LINK_VIEW_TERMS_CROSS_BORDER_PROVISION_DATA_USE_MARKETING_URL =
            "legalTermsConsentCrossBorderuseMarketing"
    const val KEY_LINK_VIEW_TERMS_CONSENT_PERSONALIZED_SERVICE_URL =
            "legalTermsConsentCollectionPersonalizedServicesUrl"
    const val KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_PERSONAL_DATA_PERSONALIZED_SERVICE_URL =
            "legalTermsConsentProvisionPersonalDataPersonalizedServicesUrl"
    const val KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_CROSS_BORDER_PERSONAL_DATA_PERSONALIZED_SERVICE_URL =
            "legalTermsProvisionsCrossBorderPersonalDataForPersonalizedServices"
    const val KEY_LINK_VIEW_TERMS_MARKETING_CHANNEL_URL = "legalTermsConsentMarketingChannelUrl"
    const val KEY_LINK_JOIN_TERMS_OF_USE_URL = "termsConditionPageTermsOfUseUrl"
    const val KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL = "termsConditionPageTermsUrl_ko"
    const val KEY_LINK_JOIN_TERMS_AND_CONDITION_URL = "termsConditionPageTermsUrl"
    const val KEY_LINK_MARRIOTT_GROUP_URL = "marriottGroupURL"
    const val KEY_LINK_ABOUT_PRIVACY_CONTACT_US_URL = "aboutPrivacyContactUsUrl"
    const val KEY_ABOUT_PRIVACY_URL = "aboutPrivacyUrl"
    const val KEY_REGION_CHINA_PRIVACY_EXCLUDE_CN_URL = "regionChinaPrivacyExcludeCNUrl"
    const val KEY_LINK_CALIFORNIA_PRIVACY_POLICY_URL = "californiaPrivacyActStmtUrl"
    const val KEY_LINK_ICP_INQUIRY_WEB_PAGE_URL = "icpSystemUrl_zh"
    const val KEY_LINK_CONTACT_US_URL = "contactUsUrl"

    //Japan consent keys
    const val KEY_LINK_JOIN_JP_TERMS_CONDITION_MODAL_URL = "smsTermsConditionModalPageUrl"
    const val KEY_LINK_JOIN_JP_TERMS_CONDITION_URL = "termsConditionPageTermsUrl"
    const val KEY_LINK_JOIN_JP_PRIVACY_MODAL_URL = "privacyModalUrl"
    const val KEY_LINK_JOIN_JP_PRIVACY_MARRIOTT_GROUP_MODAL_URL = "aboutPrivacyMarriottGroupUrl"
    const val KEY_LINK_JOIN_JP_PPC_URL = "ppcPersonalInfoUrl"

    /**
     * Constants for Settings Page and Terms and Conditions Page
     */
    const val KEY_TERMS_CONDITIONS_PAGE_TERMS_URL = "termsConditionPageTermsUrl"
    const val KEY_TERMS_CONDITIONS_PAGE_TERMS_OF_USE_URL = "termsConditionPageTermsOfUseUrl"
    const val KEY_DO_NOT_SELL_PERSONAL_INFORMATION = "californiaPrivacyPolicyUrl"
    const val KEY_CONTACT_MEMBER_SUPPORT_URL = "contactMemberSupportUrl"
    const val KEY_YOUR_PRIVACY_RIGHTS = "yourPrivacyRightsUrl"
    const val KEY_COLLECTION_PERSONAL_INFORMATION_URL_ZH = "legalCollectedPersonalInformationUrl_zh"
    const val KEY_INFORMATION_SHARED_WITH_THIRD_PARTIES_URL_ZH = "legalThirdPartyInformationUrl_zh"

    /**
     * Constants for Member Benefits
     */
    const val KEY_LINK_MEMBER_BENEFITS_REWARDS_URL = "memberBenefitsRewardsUrl"
    const val KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL = "memberBenefitsSilverEliteUrl"
    const val KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL = "memberBenefitsGoldEliteUrl"
    const val KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL = "memberBenefitsPlatinumEliteUrl"
    const val KEY_LINK_MEMBER_BENEFITS_PLATINUM_PREMIER_ELITE_URL =
            "memberBenefitsPlatinumPremierEliteUrl"
    const val KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_AMBASSADOR_URL =
            "memberBenefitsPlatinumEliteAmbassadorUrl"
    const val KEY_LINK_MEMBER_BENEFITS_LIFETIME_STATUS_URL = "memberBenefitsLifetimeStatusUrl"
    const val KEY_LINK_REDEEM_POINTS_SHOP_STYLE_URL = "redeemPointsShopStyleUrl"
    const val KEY_LINK_REDEEM_POINTS_FIND_YOUR_MOMENT_URL = "redeemPointsFindYourMomentUrl"

    /**
     * Constants for Ambassador, Titanium Elite support service
     */
    const val KEY_REWARDS_AMBASSADOR_TOLL_FREE_NUMBER = "rewardsMainTollFree_ambassador"
    const val KEY_REWARDS_AMBASSADOR_DIRECT_NUMBER = "rewardsMainDirect_ambassador"
    const val KEY_REWARDS_TITANIUM_TOLL_FREE_NUMBER = "rewardsMainTollFree_titanium"
    const val KEY_REWARDS_TITANIUM_DIRECT_NUMBER = "rewardsMainDirect_titanium"

    /**
     * Constant for Need Help Sign In screen for CN
     */
    const val REWARDS_LOGIN_HELP_CN = "rewardsLoginHelpCN"
    const val CURRENT_LOCALE = "currentLocale_"

    /**
     * Constants for Global Reservations Phone Numbers
     */
    const val KEY_GLOBAL_RESERVATIONS = "globalReservations"

    /**
     * Constants for Arrival CheckIn Benefit
     */
    @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
    const val KEY_MOBILE_ARRIVAL = "mobileArrival"

    @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
    const val KEY_DOMESTIC = "Domestic"

    @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
    const val KEY_INTERNATIONAL = "International"
    const val KEY_GOLD = "Gold"
    const val KEY_PLATINUM = "Platinum"
    const val KEY_RESORT = "Resort"
    const val KEY_NON_RESORT = "NonResort"

    @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
    const val KEY_DEFAULT = "Default"

    /**
     * Constants for Request to cancel and delete Page
     */
    const val KEY_CANCEL_ACCOUNT_URL = "cancelAccountUrl"
    const val KEY_DELETE_ACCOUNT_URL = "deleteAccountUrl"

    /**
     * Constants for Pets Policy Marriott URL
     */
    const val KEY_PET_POLICY_MARRIOTT_URL = "petPolicyMarriottURL"

    /**
     * Constants for Loyalty Program Customer Support URL
     */
    const val KEY_LOYALTY_PROGRAM_CUSTOMER_SUPPORT_MARRIOTT_URL = "loyaltyProgramCustomerSupportUrl"

    /**
     * Constants for Trip Insurance URL
     */
    const val KEY_TRIP_INSURANCE_MARRIOTT_URL = "tripInsuranceMarriottURL"

    /**
     * Constant for Digital Entry URL
     */
    const val KEY_DIGITAL_KEY_TERMS_AND_CONDITIONS_URL = "aboutDigitalEntryTermsOfUseUrl"

    /**
     * Constant for Nights Detail Bear With Us Messaging Learn More URL
     */
    const val KEY_NIGHTS_DETAIL_BEAR_WITH_US_MESSAGING_LEARN_MORE_URL =
            "nightsDetailBearWithUsMessagingLearnMoreUrl"

    /**
     * Constant for Account Hub Refresh Explore Rewards Learn More URL
     */
    const val KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL = "freeNightAwardsLearnMoreUrl"
    const val KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL = "nightlyUpgradeAwardsLearnMoreUrl"
    const val KEY_MARRIOTT_GIFT_CARD_BROWSING_URL = "marriottGiftCardBrowsingUrl"
    const val KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL = "annualChoiceBenefitLearnMoreUrl"

    /**
     * Constants for Earn Redeem Page
     */
    const val KEY_ACTIVITIES_URL = "marriottActivitiesUrl"
    const val KEY_EAT_AROUND_TOWN_URL = "eatAroundTownUrl"
    const val KEY_EARN_MILES_TO_POINTS = "earnMilesToPointsUrl"
    const val KEY_EARN_CRUISE_WITH_POINTS = "earnCruiseWithPointsUrl"
    const val KEY_EARN_VACATIONS_BY_POINTS = "earnVacationsByMarriottUrl"
    const val KEY_STARBUCKS_LEARN_MORE_URL = "starbucksLearnMoreUrl"
    const val KEY_STARBUCKS_LINK_ACCOUNT_URL = "starbucksLinkAccountUrl"
    const val KEY_STARBUCKS_EARN_OPEN_URL = "starbucksOpenEarnUrl"
    const val KEY_STARBUCKS_REDEEM_OPEN_URL = "starbucksOpenRedeemUrl"
    const val KEY_STARBUCKS_TERMS_AND_CONDITIONS_URL = "starbucksTermsAndConditionsUrl"
    const val KEY_UBER_LINK_ACCOUNT_URL = "uberLinkAccountUrl"
    const val KEY_UBER_OPEN_URL = "uberOpenUrl"
    const val KEY_EARN_WITHOUT_A_STAY_URL = "earnWithoutAStayUrl"
    const val KEY_REDEEM_POINTS_TO_MILES_URL = "redeemPointsToMilesUrl"
    const val KEY_REDEEM_CRUISE_WITH_POINTS = "redeemPageCruiseWithPointsUrl"
    const val KEY_REDEEM_TSA_PRE_CHECK = "redeemPageTsaPrecheckUrl"
    const val KEY_REDEEM_SHOP_WITH_POINTS_URL = "redeemPageShopWithPointsUrl"
    const val KEY_REDEEM_SHOP_WITH_POINTS_FOR_US_URL = "redeemPageShopWithPointsForUSUrl"
    const val KEY_REDEEM_SHOP_FOR_GIFT_CARD_URL = "redeemPageShopForGiftCardsUrl"
    const val KEY_REDEEM_MARRIOTT_PILLOW_URL = "redeemPageMarriottPillowUrl"
    const val KEY_REDEEM_CULINARY_EXPERIENCE_URL = "redeemPageCulinaryExperienceUrl"
    const val KEY_REDEEM_WATER_EXPERIENCE_URL = "redeemPageWaterExperienceUrl"
    const val KEY_REDEEM_WESTIN_WHITE_TEA_BODY_LOTION_URL = "redeemPageWestinWhiteTeaBodyLotionUrl"

    /**
     * Constants for QRV manage portals
     */
    const val KEY_QRV_PORTAL_CORPORATE_URL = "qrvCorporatePortalUrl"
    const val KEY_QRV_PORTAL_PARTICIPANT_URL = "qrvExplorePortalUrl"
}
