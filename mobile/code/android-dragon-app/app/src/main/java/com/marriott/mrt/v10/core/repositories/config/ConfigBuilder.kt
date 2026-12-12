package com.marriott.mrt.v10.core.repositories.config

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.core.extensions.toBooleanIgnoreCase
import com.marriott.mrt.core.network.services.config.ConfigService
import com.marriott.mrt.core.network.services.config.dtt.DTTPropertiesResponse
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.network.services.config.response.LateCheckoutDisabledPropertiesResponse
import com.marriott.mrt.core.network.services.config.response.MobileConfigResponse
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.fetchRequestWithDefault
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnRedeemConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.config.EarningSummaryBrandShops
import com.marriott.mrt.v10.core.persistence.models.config.EnhancedUrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.LateCheckoutDisabledPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.NotificationModel
import com.marriott.mrt.v10.core.persistence.models.config.SoftUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.UrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.WelcomeGiftMessages
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_ON
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWENTY_FOUR_HOURS
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.MAX_SELECTABLE_RATES_DEFAULT
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder class responsible for fetching all config data and building ConfigModel.
 *
 * If any of the config APIs fail, the builder will use the cached config data for that API. If any
 * of the config APIs fail and we don't have cached config data, the builder will use the response
 * files that ship with the app.
 */
class ConfigBuilder @Inject constructor(
        private val debugRepository: DebugRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val keyFlagUtils: KeyFlagUtils,
        @Named(NetworkEndpointModule.DSAPCONFIG_ENDPOINT) val endpoint: RetrofitEndpoint
) {

    private companion object {
        //These are default values in case if its not fetched from config
        const val WISHLIST_MAX_ALLOWED_DEFAULT = 20
        const val MAX_PROPERTIES_ALLOWED_PER_WISHLIST_DEFAULT = 40
        const val DEFAULT_QR_CODE_POOL_SIZE = 5
        const val FRAUD_MITIGATION_UPPERBOUND = 180
        const val FRAUD_MITIGATION_NEW_ACCOUNT_DAYS = 90
        const val FRAUD_MITIGATION_MAX_PAYMENT_METHODS = 7
        const val FRAUD_MITIGATION_MAX_FUTURE_TRIPS = 30
        private const val PROFILE_REFRESH_INTERVAL_IN_DAYS_DEFAULT = 45
        private const val FNA_TOP_OFF_POINTS_DEFAULT = "25,000"
    }

    //this is default most loved properties list in case if its not fetched from remote config
    private val mostLovedProperties by lazy {
        listOf(
                "NYCMQ", "MCOWC", "LASCO", "HNLMC", "MCOGV", "MRKFL", "HNMMC", "FLLSB", "NYCLX",
                "MCOJW"
        )
    }

    suspend fun build(existingModel: ConfigModel?): Either<ConfigModel, ApiError> =
            withContext(Dispatchers.IO) {
                // If the feature flag is enabled, we will pass the last modified date to the server to get the latest data
                val configResponseAsync = configResponseAsync(
                        getLastModified(existingModel?.configLastModified),
                        existingModel
                ) //fetch config data
                val contentResponseAsync = contentResponseAsync(
                        getLastModified(existingModel?.contentLastModified),
                        existingModel
                ) //fetch content data
                val dttResponseAsync = dttPropertiesResponseAsync(
                        getLastModified(existingModel?.dttLastModified),
                        existingModel
                ) //fetch DTT properties
                // Wait for both the config + content + dtt properties data to be fetched
                val configResponse = configResponseAsync.await()
                val contentResponse = contentResponseAsync.await()
                val dttPropertiesResponse = dttResponseAsync.await()
                // get LateCheckoutDisabledProperties data
                val lateCheckoutDisabledPropertiesUrl = configResponse?.noLateCheckoutPropertiesUrl
                        ?: existingModel?.lateCheckoutDisabledPropertiesUrl
                val lateCheckoutDisabledPropertiesResponse =
                        fetchRequestWithDefault<LateCheckoutDisabledPropertiesResponse, LateCheckoutDisabledPropertiesResponse>(
                                executeNetworkRequest = {
                                    endpoint.service<ConfigService>()
                                            .getLateCheckoutDisabledProperties(
                                                    ifModifiedSince = getLastModified(
                                                            existingModel?.lateCheckoutDisabledPropertiesLastModified
                                                    ),
                                                    url = lateCheckoutDisabledPropertiesUrl
                                            )
                                },
                                defaultResponseRes = R.raw.late_checkout_disabled_properties_response,
                                shouldUseDefault = { existingModel == null }
                        )

                val configModel = buildConfigModel(
                        model = existingModel,
                        configRes = configResponse,
                        contentRes = contentResponse,
                        dttRes = dttPropertiesResponse,
                        lcoDisabledPropRes = lateCheckoutDisabledPropertiesResponse
                )
                Either.Success(debugRepository.applyExistingConfigModelOverrides(configModel))
            }

    private suspend fun getLastModified(lastModified: String?) =
            if (featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CONFIG_ENABLE_IF_MODIFIED_SINCE,
                        FLAG_ON
                )
            ) {
                lastModified
            } else {
                null
            }

    @Suppress("LongMethod")
    private fun buildConfigModel(
            model: ConfigModel?,
            configRes: MobileConfigResponse?,
            contentRes: ContentResponse?,
            dttRes: DTTPropertiesResponse?,
            lcoDisabledPropRes: LateCheckoutDisabledPropertiesResponse?
    ): ConfigModel = ConfigModel(
            configLastModified = configRes?.lastModified.getOrDefault(model?.configLastModified),
            contentLastModified = contentRes?.lastModified.getOrDefault(model?.contentLastModified),
            dttLastModified = dttRes?.lastModified.getOrDefault(model?.dttLastModified),
            lateCheckoutDisabledPropertiesLastModified = lcoDisabledPropRes?.getLastModified(model),
            enhancedUrgentUpdate = toEnhancedUrgentUpdate(configRes, model),
            urgentUpdate = toUrgentUpdate(configRes, model),
            softUpdate = toSoftUpdate(configRes, model),
            lastShownSoftUpdateVersion = model?.lastShownSoftUpdateVersion,
            notification = toNotification(configRes, model),
            lastShownNotificationVersion = model?.lastShownNotificationVersion,
            noRewardsParticipationProperties = toNoRewardsParticipationProperties(configRes, model),
            welcomeGiftMessages = toWelcomeGiftMessages(contentRes, model),
            welcomeGiftMessagesV2 = toWelcomeGiftMessagesV2(contentRes, model),
            adultOnlyProperties = toAdultOnlyProperties(configRes, model),
            brandForfeitingProperties = toBrandForfeitingProperties(configRes, model),
            hotelShuttleTrackerProperties = toHotelShuttleTrackerProperties(configRes, model),
            luxuryBrandCodes = toLuxuryBrandCodes(configRes, model),
            numberOfDaysInRedemptionWindow = toNumberOfDaysInRedemptionWindow(configRes, model),
            lateCheckoutDisabledPropertiesUrl = configRes?.getNoLateCheckoutPropertiesUrl(model),
            lateCheckoutDisabledProperties = toLCODisabledProperties(lcoDisabledPropRes, model),
            flexibleDatesCodes = toFlexibleDatesCode(configRes, model),
            qrCodePoolSize = toQrCodePoolSize(configRes, model),
            baseUrl = toBaseUrl(configRes, model),
            baseUrlZh = toBaseUrlZh(configRes, model),
            dynamicHostUrl = toDynamicHostUrl(configRes, model),
            memberCardDiningLinkUrl = toMemberCardDiningLinkUrl(contentRes, model),
            ccpaLinkUrl = toCcpaLinkUrl(contentRes, model),
            mNativeAppPhoneNumbers = toNativeAppPhoneNumbers(contentRes, model),
            mobileNativeAppLinks = toMobileNativeAppLinks(contentRes, model),
            mobilePasswordRulesHashMap = toMobilePasswordRules(contentRes, model),
            noComplimentaryUpgradeBrands = toNoComplimentaryUpgradeBrands(configRes, model),
            eliteNightCreditsLimitedBrands = toEliteNightCreditsLimitedBrands(configRes, model),
            noComplimentaryUpgradeProperties = toNoComplimentaryUpgradeProperties(configRes, model),
            noEliteGiftUpgradeProperties = toNoEliteGiftUpgradeProperties(configRes, model),
            noWelcomeGiftBrands = toNoWelcomeGiftBrands(configRes, model),
            summaryOfChargesUrl = toSummaryOfChargesUrl(contentRes, model),
            onityExclusionListForMobileKey = toOnityExclusionListForMobileKey(configRes, model),
            excludedPreferences = excludedPreferences(
                    configRes,
                    model
            ),
            currentTripsTabForceRefreshThreshold = toCurrentTripsTabFRThreshold(configRes, model),
            activeTripDetailsCardForceRefreshThreshold = toActiveTripCardFRThreshold(
                    configRes,
                    model
            ),
            stayDetailsForceRefreshThreshold = toStayDetailsForceRefreshThreshold(configRes, model),
            maxWishlistAllowed = toMaxWishListAllowed(configRes, model),
            maxPropertiesAllowedPerWishlist = toMaxPropertiesAllowedPerWishList(configRes, model),
            rewardsAccountRequiredLevelRevenue = toRewardsAccReqLevelRevenue(configRes, model),
            nightDetailsBearWithUsMessagingDate_mm_dd_yyyy = toNightsBearWithUsMessageDate(
                    configRes,
                    model
            ),
            nightsDetailBearWithUsMessagingTitle = toNightBearWithUsMessageTitle(configRes, model),
            nightsDetailBearWithUsMessagingSubTitle = toNightBearWithUsMessSubTitle(
                    configRes,
                    model
            ),
            hiddenUIBrandIdentifiers = toHiddenUIBrandIdentifiers(configRes, model),
            californiaPrivacyActStmtUrl = toCaliforniaPrivacyActStmtUrl(configRes, model),
            creditCardsUrl = toCreditCardsUrl(configRes, model),
            propertyDetailsExpiry = toPropertyExpiration(configRes, model),
            lookUpsExpiry = toLookUpsExpiration(configRes, model),
            fraudMitigationNewAccountDays = toFraudMitigationNewAccountDays(configRes, model),
            fraudMitigationAgeRangeLowerBound = toFraudMitAgeRangeLBound(configRes, model),
            fraudMitigationAgeRangeUpperBound = toFraudMitAgeRangeUBound(configRes, model),
            fraudMitigationMaxFutureTrips = toFraudMitigationMaxFutureTrips(configRes, model),
            fraudMitigationMaxPaymentMethods = toFraudMitigationMaxPaymentMethods(configRes, model),
            anaheimDisclaimerProperties = toAnaheimDisclaimerProperties(configRes, model),
            ignorePreloadDBPropertiesLAR = toIgnoreDBProperties(configRes, model),
            mostLovedProperties = toMostLovedProperties(configRes, model),
            dttProperties = toDttProperties(dttRes, model),
            allPropertiesUseDTT = toAllPropertiesUseDTT(dttRes, model),
            privacyCenterUrlVersion = toPrivacyCenterUrlVersion(configRes, model),
            defaultProfileRefreshNudgeAskDays = toDefaultProfileRefreshNudgeAskDays(
                    configRes,
                    model
            ),
            customBrands = toCustomBrands(configRes, model),
            earningSummaryBrandShops = toEarningSummaryBrandShops(contentRes, model),
            allInclusiveProperties = toAllInclusiveProperties(configRes, model),
            maxSelectableRatesForSearch = toMaxSelectableRateCodes(configRes, model),
            earnRedeemConfigModel = toEarnRedeemConfigModel(configRes, model),
            fnaTopOffPoints = toFNATopOffPoints(configRes, model),
            sensitiveDestinationWordList = toSensitiveDestinationWordList(configRes, model),
            cityQuickAccessFilterMap = toCityQuickAccessFilterMap(configRes, model),
            citySuggestionMappings = toCitySuggestionMappings(configRes, model),
            chinaAppIdentifier = toChinaAppIdentifier(configRes, model)
    )

    private fun LateCheckoutDisabledPropertiesResponse?.getLastModified(
            existingModel: ConfigModel?
    ): String? =
            this?.lastModified?.getOrDefault(
                    existingModel?.lateCheckoutDisabledPropertiesLastModified
            )

    private fun MobileConfigResponse?.getNoLateCheckoutPropertiesUrl(
            existingModel: ConfigModel?
    ): String =
            this?.noLateCheckoutPropertiesUrl.getOrDefault(
                    existingModel?.lateCheckoutDisabledPropertiesUrl
            )

    private fun toNoComplimentaryUpgradeBrands(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.keyNoComplimentaryUpgradeBrands?.split(",")
                ?.map { it.trim() }
                ?: existingModel?.noComplimentaryUpgradeBrands
                ?: emptyList()
    }

    private fun toNoWelcomeGiftBrands(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.keyNoWelcomeGiftBrands?.split(",")
                ?.map { it.trim() }
                ?: existingModel?.noWelcomeGiftBrands
                ?: emptyList()
    }

    private fun toNoEliteGiftUpgradeProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.keyNoEliteGiftUpgradeProperties?.split(",")
                ?.map { it.trim() }
                ?: existingModel?.noEliteGiftUpgradeProperties
                ?: emptyList()
    }

    private fun toNoComplimentaryUpgradeProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.keyNoComplimentaryUpgradeProperties?.split(",")
                ?.map { it.trim() }
                ?: existingModel?.noComplimentaryUpgradeProperties
                ?: emptyList()
    }

    private fun toEnhancedUrgentUpdate(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): EnhancedUrgentUpdateModel? = when {
        mobileConfigResponse?.enhancedUrgentUpdateVersion?.isNotEmpty() == true ||
                existingModel?.enhancedUrgentUpdate != null -> {
            EnhancedUrgentUpdateModel(
                    minAppVersion = mobileConfigResponse?.enhancedUrgentUpdateVersion
                            ?: existingModel?.enhancedUrgentUpdate?.minAppVersion
                            ?: "1.0", // should never happen
                    title = mobileConfigResponse?.enhancedUrgentUpdateTitle
                            ?: existingModel?.enhancedUrgentUpdate?.title,
                    message = mobileConfigResponse?.enhancedUrgentUpdateMessage
                            ?: existingModel?.enhancedUrgentUpdate?.message,
                    iconUrl = mobileConfigResponse?.enhancedUrgentUpdateIconUrl
                            ?: existingModel?.enhancedUrgentUpdate?.iconUrl,
                    learnMoreUrl = mobileConfigResponse?.enhancedUrgentUpdateLearnMoreUrl
                            ?: existingModel?.enhancedUrgentUpdate?.learnMoreUrl,
                    storeUrl = mobileConfigResponse?.enhancedUrgentUpdateStoreUrl
                            ?: existingModel?.enhancedUrgentUpdate?.storeUrl
            )
        }

        else -> null
    }

    private fun toUrgentUpdate(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): UrgentUpdateModel? = when {
        mobileConfigResponse?.urgentUpdateVerAndroid?.isNotEmpty() == true ||
                existingModel?.urgentUpdate != null -> {
            UrgentUpdateModel(
                    minAppVersion = mobileConfigResponse?.urgentUpdateVerAndroid
                            ?: existingModel?.urgentUpdate?.minAppVersion
                            ?: "1.0", // should never happen
                    message = mobileConfigResponse?.urgentUpgradeMsgAndroid
                            ?: existingModel?.urgentUpdate?.message
            )
        }

        else -> null
    }

    private fun toEliteNightCreditsLimitedBrands(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<EarnSummaryEncLimitedBrand> =
            mobileConfigResponse?.eliteNightCreditsLimitedBrands
                    ?: existingModel?.eliteNightCreditsLimitedBrands
                    ?: emptyList()

    private fun toEarnRedeemConfigModel(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): EarnRedeemConfigModel {
        // if mobileConfigResponse is not null and both earnRedeemConfig.earnPointsProgram
        // and earnRedeemConfig.redeemPointsProgram are not null and not empty,
        val earnPointsProgramModel = mobileConfigResponse?.earnRedeemConfigModel?.earnPointsProgramModel ?: existingModel?.earnRedeemConfigModel?.earnPointsProgramModel ?: emptyList()
        val redeemPointsProgramModel = mobileConfigResponse?.earnRedeemConfigModel?.redeemPointsProgramModel ?: existingModel?.earnRedeemConfigModel?.redeemPointsProgramModel ?: emptyList()

        // otherwise use empty lists for both earnPointsProgram and redeemPointsProgram
        return EarnRedeemConfigModel(earnPointsProgramModel, redeemPointsProgramModel)
    }

    private fun toPrivacyCenterUrlVersion(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String = when {
        mobileConfigResponse?.privacyCenterUrlVersion?.isNotEmpty() == true ||
                existingModel?.privacyCenterUrlVersion != null -> {
            mobileConfigResponse?.privacyCenterUrlVersion
                    ?: existingModel?.privacyCenterUrlVersion
                    ?: "1.0" // should never happen
        }

        else -> "1.0"
    }

    private fun toDefaultProfileRefreshNudgeAskDays(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int = mobileConfigResponse?.defaultProfileRefreshNudgeAskDays?.let {
        if (it.isNumeric()) {
            it.toInt()
        } else {
            null
        }
    } ?: existingModel?.defaultProfileRefreshNudgeAskDays
    ?: PROFILE_REFRESH_INTERVAL_IN_DAYS_DEFAULT

    private fun toSoftUpdate(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): SoftUpdateModel? = when {
        mobileConfigResponse?.latestVerAndroid?.isNotEmpty() == true ||
                existingModel?.softUpdate != null -> {
            SoftUpdateModel(
                    minAppVersion = mobileConfigResponse?.latestVerAndroid
                            ?: existingModel?.softUpdate?.minAppVersion
                            ?: "1.0", // should never happen
                    message = mobileConfigResponse?.upgradeMsgAndroid
                            ?: existingModel?.softUpdate?.message
            )
        }

        else -> null
    }

    private fun toNotification(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): NotificationModel? = when {
        mobileConfigResponse?.userNotificationMsgVerAndroid?.isNotEmpty() == true ||
                existingModel?.notification != null -> {
            NotificationModel(
                    messageVersion = mobileConfigResponse?.userNotificationMsgVerAndroid
                            ?: existingModel?.notification?.messageVersion
                            ?: "0", // should never happen
                    message = mobileConfigResponse?.userNotificationMsgAndroid
                            ?: existingModel?.notification?.message
            )
        }

        else -> null
    }

    private fun toNoRewardsParticipationProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.noRewardsParticipationProperties?.split(",")
                    ?.map { it.trim().uppercase() }
                    ?: existingModel?.noRewardsParticipationProperties
                    ?: emptyList()

    @Deprecated("Remove when MRT_WELCOME_GIFT_MESSAGES_V2 feature flag is removed.")
    private fun toWelcomeGiftMessages(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): Map<String, String> = when {
        contentResponse?.mobileNativeAppEliteBenefitCheckInHashMap != null -> {
            // ContentResponse accepts Any as the value type to prevent unexpected entries from
            // breaking response parsing - we filter out non-string values here
            contentResponse.mobileNativeAppEliteBenefitCheckInHashMap.mapValues {
                when (it.value) {
                    is String -> it.value
                    else -> ""
                } as String
            }
        }

        existingModel?.welcomeGiftMessages != null -> {
            existingModel.welcomeGiftMessages
        }

        else -> HashMap()
    }

    /**
     * Maps welcome gift messages v2 content from [ContentResponse] to [WelcomeGiftMessages] data model.
     */
    private fun toWelcomeGiftMessagesV2(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): WelcomeGiftMessages = when {
        contentResponse?.welcomeGiftMessagesResponse != null -> {
            WelcomeGiftMessages(
                    welcomeGiftMessageKeys = contentResponse.welcomeGiftMessagesResponse.welcomeGiftMessageKeys.orEmpty(),
                    welcomeGiftMessageStrings = contentResponse.welcomeGiftMessagesResponse.welcomeGiftMessageStrings.orEmpty()
            )
        }

        // If ContentResponse is empty then persist existing model data
        existingModel?.welcomeGiftMessagesV2 != null -> {
            existingModel.welcomeGiftMessagesV2
        }

        // Fallback on empty WelcomeGiftMessages
        else -> WelcomeGiftMessages(
                welcomeGiftMessageKeys = emptyMap(),
                welcomeGiftMessageStrings = emptyMap()
        )
    }

    private fun toAdultOnlyProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.adultOnlyProperties?.split(",")?.map { it.trim().uppercase() }
                    ?: existingModel?.adultOnlyProperties
                    ?: emptyList()

    private fun toAllInclusiveProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.allInclusiveProperties?.split(",")?.map { it.trim().uppercase() }
                    ?: existingModel?.allInclusiveProperties
                    ?: emptyList()

    private fun toBrandForfeitingProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.brandForfeitingProperties?.split(",")
                    ?.map { it.trim().uppercase() }
                    ?: existingModel?.brandForfeitingProperties
                    ?: emptyList()

    /**
     * The properties that support hotel shuttle tracker.
     *
     * @param mobileConfigResponse the config api result.
     * @param existingModel the existing config model, if available.
     * @return list of hotel shuttle tracker property codes.
     */
    private fun toHotelShuttleTrackerProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.hotelShuttleProperties?.split(",")
                ?.map { it.trim() }
                ?: existingModel?.hotelShuttleTrackerProperties
                ?: emptyList()
    }

    private fun toLuxuryBrandCodes(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.luxuryBrandIdentifiers?.split(",")?.map { it.trim().uppercase() }
                    ?: existingModel?.luxuryBrandCodes
                    ?: emptyList()

    private fun toNumberOfDaysInRedemptionWindow(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int =
            mobileConfigResponse?.numberOfDaysInRedemptionWindow?.toIntOrNull()
                    ?: existingModel?.numberOfDaysInRedemptionWindow
                    ?: 0

    private fun toLCODisabledProperties(
            lateCheckoutDisabledPropertiesResponse: LateCheckoutDisabledPropertiesResponse?,
            existingModel: ConfigModel?
    ): List<LateCheckoutDisabledPropertyModel> =
            lateCheckoutDisabledPropertiesResponse
                    ?.lateCheckoutDisabledProperties?.map {
                        LateCheckoutDisabledPropertyModel(
                                it.value.propertyCode.uppercase(),
                                it.value.pmsType
                        )
                    }
                    ?: existingModel?.lateCheckoutDisabledProperties
                    ?: emptyList()

    private fun toFlexibleDatesCode(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.flexibleDatesRateCodes?.split(",")?.map { it.trim() }.orEmpty()
                    .plus(
                            mobileConfigResponse?.flexibleDatesRedemptionCodes?.split(",")
                                    ?.map { it.trim() }
                                    ?: existingModel?.flexibleDatesCodes
                                    ?: emptyList()
                    )

    private fun toQrCodePoolSize(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int =
            mobileConfigResponse?.qrCodeOfflinePoolSize?.toIntOrNull()
                    ?: existingModel?.qrCodePoolSize
                    ?: DEFAULT_QR_CODE_POOL_SIZE // should never happen

    private fun toBaseUrl(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.baseUrl
                    ?: existingModel?.baseUrl
                    ?: "http://www.marriott.com" // should never happen

    private fun toBaseUrlZh(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.baseUrlZh
                    ?: existingModel?.baseUrlZh
                    ?: "http://www.marriott.com.cn" // should never happen

    private fun toDynamicHostUrl(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String? =
            mobileConfigResponse?.dynamicHostUrl?.trim()?.takeIf { it.isNotEmpty() }
                    ?: existingModel?.dynamicHostUrl?.trim()?.takeIf { it.isNotEmpty() }

    private fun toMemberCardDiningLinkUrl(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): String =
            contentResponse?.keyLinkMemberCardDiningLinkUrl
                    ?: existingModel?.memberCardDiningLinkUrl
                    ?: "https://www.marriott.com/hotels/medallia.mi" // should never happen

    private fun toCcpaLinkUrl(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): String =
            contentResponse?.ccpaPolicyUrl
                    ?: existingModel?.ccpaLinkUrl
                    ?: "/about/ccpa/do-not-sell.mi" // should never happen

    private fun toNativeAppPhoneNumbers(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): Map<String, String> =
            contentResponse?.mNativeAppPhoneNumbers
                    ?: existingModel?.mNativeAppPhoneNumbers
                    ?: emptyMap() // should never happen

    private fun toMobileNativeAppLinks(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): Map<String, String> = when {
        !contentResponse?.mobileNativeAppLinksHashMap.isNullOrEmpty() ||
                !existingModel?.mobileNativeAppLinks.isNullOrEmpty() -> {
            // ContentResponse accepts Any as the value type to prevent unexpected entries from
            // breaking response parsing - we filter out non-string values here
            contentResponse?.mobileNativeAppLinksHashMap?.filterValues { it is String }?.mapValues {
                it.value as String
            }
                    ?: existingModel?.mobileNativeAppLinks
                    ?: emptyMap()
        }

        else -> emptyMap()
    }

    private fun toMobilePasswordRules(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): Map<String, Rules> =
            contentResponse?.mobilePasswordRulesHashMap
                    ?: existingModel?.mobilePasswordRulesHashMap
                    ?: emptyMap()

    private fun toSummaryOfChargesUrl(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?
    ): String =
            contentResponse?.summaryOfChargesUrl
                    ?: existingModel?.summaryOfChargesUrl
                    ?: "/reservation/lookupReservation.mi" // should never happen

    private fun toOnityExclusionListForMobileKey(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.onityExclusionListForMobileKey?.split(",")
                ?.toList()
                ?: existingModel?.onityExclusionListForMobileKey
                ?: emptyList()
    }

    private fun excludedPreferences(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> {
        return mobileConfigResponse?.excludedPreferences?.split(",")
                ?.toList()
                ?: existingModel?.excludedPreferences
                ?: emptyList()
    }

    private fun toAnaheimDisclaimerProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> = mobileConfigResponse?.anaheimDisclaimerProperties?.split(",")?.toList()
            ?: existingModel?.anaheimDisclaimerProperties
            ?: emptyList()

    private fun toIgnoreDBProperties(
            configResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> = configResponse?.ignorePreloadDBPropertiesLAR?.split(",")?.toList()
            ?: existingModel?.ignorePreloadDBPropertiesLAR
            ?: emptyList()

    private fun toCustomBrands(
            configResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> = configResponse?.customBrands?.split(",")?.toList()
            ?: existingModel?.customBrands
            ?: emptyList()

    private fun toMaxWishListAllowed(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int =
            mobileConfigResponse?.maxWishlistAllowed?.toIntOrNull()
                    ?: existingModel?.maxWishlistAllowed
                    ?: WISHLIST_MAX_ALLOWED_DEFAULT

    private fun toMostLovedProperties(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.mostLovedProperties?.split(",")?.map { it.trim().uppercase() }
                    ?: existingModel?.mostLovedProperties
                    ?: mostLovedProperties

    private fun toDttProperties(
            response: DTTPropertiesResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            keyFlagUtils.getValue<String>(DTTPropertiesResponse.KEY_ANDROID, response?.dttJson)
                    ?.split(",")?.map { it.trim().uppercase() }
                    ?: existingModel?.dttProperties.orEmpty()

    private fun toAllPropertiesUseDTT(
            response: DTTPropertiesResponse?,
            existingModel: ConfigModel?
    ): Boolean =
            keyFlagUtils.getValue<String>(
                    DTTPropertiesResponse.KEY_ALL_PROPERTIES,
                    response?.dttJson
            )?.toBooleanIgnoreCase()
                    ?: existingModel?.allPropertiesUseDTT.getOrFalse()

    private fun toCurrentTripsTabFRThreshold(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Long =
            mobileConfigResponse?.currentTripsTabForceRefreshThreshold?.toLongOrNull()
                    ?: existingModel?.currentTripsTabForceRefreshThreshold
                    ?: 0

    private fun toActiveTripCardFRThreshold(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Long =
            mobileConfigResponse?.activeTripDetailsCardForceRefreshThreshold?.toLongOrNull()
                    ?: existingModel?.activeTripDetailsCardForceRefreshThreshold
                    ?: 0

    private fun toStayDetailsForceRefreshThreshold(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Long =
            mobileConfigResponse?.stayDetailsForceRefreshThreshold?.toLongOrNull()
                    ?: existingModel?.stayDetailsForceRefreshThreshold
                    ?: 0

    private fun toMaxSelectableRateCodes(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int =
            mobileConfigResponse?.maxSelectableRatesForSearch?.toIntOrNull()
                    ?: existingModel?.maxSelectableRatesForSearch
                    ?: MAX_SELECTABLE_RATES_DEFAULT

    private fun toMaxPropertiesAllowedPerWishList(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): Int =
            mobileConfigResponse?.maxPropertiesAllowedPerWishlist?.toIntOrNull()
                    ?: existingModel?.maxPropertiesAllowedPerWishlist
                    ?: MAX_PROPERTIES_ALLOWED_PER_WISHLIST_DEFAULT

    private fun toRewardsAccReqLevelRevenue(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.rewardsAccountRequiredLevelRevenue?.split(",")
                    ?.toList()
                    ?: existingModel?.rewardsAccountRequiredLevelRevenue
                    ?: emptyList()

    private fun toNightsBearWithUsMessageDate(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.nightDetailsBearWithUsMessagingDate
                    ?: existingModel?.nightDetailsBearWithUsMessagingDate_mm_dd_yyyy.orEmpty()

    private fun toNightBearWithUsMessageTitle(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.nightDetailsBearWithUsMessagingTitle
                    ?: existingModel?.nightsDetailBearWithUsMessagingTitle.orEmpty()

    private fun toNightBearWithUsMessSubTitle(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.nightDetailsBearWithUsMessagingSubTitle
                    ?: existingModel?.nightsDetailBearWithUsMessagingSubTitle.orEmpty()

    private fun toHiddenUIBrandIdentifiers(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): List<String> =
            mobileConfigResponse?.hiddenUIBrandIdentifiers?.split(",")
                    ?.map { it.trim().uppercase() }
                    ?: existingModel?.hiddenUIBrandIdentifiers
                    ?: emptyList()

    private fun toCaliforniaPrivacyActStmtUrl(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.keyLinkCaliforniaPrivacyActStmtUrl
                    ?: existingModel?.californiaPrivacyActStmtUrl
                    ?: "https://www.marriott.com/about/ccpa-cpa.mi" // should never happen

    private fun toCreditCardsUrl(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ): String =
            mobileConfigResponse?.keyLinkCreditCardsUrl
                    ?: existingModel?.creditCardsUrl
                    ?: "https://www.marriott.com/credit-cards.mi"

    private fun toPropertyExpiration(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ) = mobileConfigResponse?.propertyDetailsExpiry?.toLong()
            ?: existingModel?.propertyDetailsExpiry ?: CACHE_EXP_TWENTY_FOUR_HOURS

    private fun toLookUpsExpiration(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?
    ) = mobileConfigResponse?.lookUpsExpiry?.toLong()
            ?: existingModel?.lookUpsExpiry ?: CACHE_EXP_TWENTY_FOUR_HOURS

    private fun toFraudMitAgeRangeLBound(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?,
    ) = mobileConfigResponse?.fraudMitigationAgeRangeLowerBound?.toInt()
            ?: existingModel?.fraudMitigationAgeRangeLowerBound ?: 0

    private fun toFraudMitAgeRangeUBound(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?,
    ) = mobileConfigResponse?.fraudMitigationAgeRangeUpperBound?.toInt()
            ?: existingModel?.fraudMitigationAgeRangeUpperBound ?: FRAUD_MITIGATION_UPPERBOUND

    private fun toFraudMitigationNewAccountDays(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?,
    ) = mobileConfigResponse?.fraudMitigationNewAccountDays?.toInt()
            ?: existingModel?.fraudMitigationNewAccountDays ?: FRAUD_MITIGATION_NEW_ACCOUNT_DAYS

    private fun toFraudMitigationMaxPaymentMethods(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?,
    ) = mobileConfigResponse?.fraudMitigationMaxPaymentMethods?.toInt()
            ?: existingModel?.fraudMitigationMaxPaymentMethods
            ?: FRAUD_MITIGATION_MAX_PAYMENT_METHODS

    private fun toFraudMitigationMaxFutureTrips(
            mobileConfigResponse: MobileConfigResponse?,
            existingModel: ConfigModel?,
    ) = mobileConfigResponse?.fraudMitigationMaxFutureTrips?.toInt()
            ?: existingModel?.fraudMitigationMaxFutureTrips ?: FRAUD_MITIGATION_MAX_FUTURE_TRIPS

    private fun ConfigModel?.getLastModified(): String? = this?.let {
        if (it.modelLanguage.equals(Locale.getDefault().language, ignoreCase = true)) {
            it.configLastModified
        } else {
            null
        }
    }

    private fun CoroutineScope.configResponseAsync(
            lastModified: String?,
            existingModel: ConfigModel?
    ) =
            async {
                fetchRequestWithDefault<MobileConfigResponse, HashMap<String, Any>>(
                        executeNetworkRequest = {
                            // Fetch the config data from the server
                            val response = endpoint.service<ConfigService>().getConfig(lastModified)
                            // If the response is successful, return the response, otherwise return the default
                            if (response.isSuccessful) {
                                // If the response is successful, create the ConfigResponse
                                Response.success(
                                        MobileConfigResponse(response.body()),
                                        response.headers()
                                )
                            } else {
                                // If the response is not successful, return the error
                                Response.error(
                                        response.code(),
                                        response.errorBody()
                                                ?: "Some network error occurred".toResponseBody()
                                )
                            }
                        },
                        defaultResponseRes = R.raw.config_response,
                        shouldUseDefault = { existingModel == null },
                        buildDefault = { u: HashMap<String, Any>? -> MobileConfigResponse(u) }
                )
            }

    private fun CoroutineScope.contentResponseAsync(
            lastModified: String?,
            existingModel: ConfigModel?
    ) =
            async {
                fetchRequestWithDefault<ContentResponse, ContentResponse>(
                        executeNetworkRequest = {
                            endpoint.service<ConfigService>().getContent(lastModified)
                        },
                        defaultResponseRes = R.raw.content_response,
                        shouldUseDefault = { existingModel == null }
                )
            }

    private fun CoroutineScope.dttPropertiesResponseAsync(
            lastModified: String?,
            existingModel: ConfigModel?
    ) = async {
        fetchRequestWithDefault<DTTPropertiesResponse, HashMap<String, Any>>(
                executeNetworkRequest = {
                    // Fetch the config data from the server
                    val response = endpoint.service<ConfigService>().getDTTProperties(lastModified)
                    // If the response is successful, return the response, otherwise return the default
                    if (response.isSuccessful) {
                        // If the response is successful, create the ConfigResponse
                        Response.success(
                                DTTPropertiesResponse(response.body()),
                                response.headers()
                        )
                    } else {
                        // If the response is not successful, return the error
                        Response.error(
                                response.code(),
                                response.errorBody()
                                        ?: "Some network error occurred".toResponseBody()
                        )
                    }
                },
                defaultResponseRes = R.raw.dtt,
                shouldUseDefault = { existingModel == null },
                buildDefault = { u: HashMap<String, Any>? -> DTTPropertiesResponse(u) }
        )
    }

    private fun toEarningSummaryBrandShops(
            contentResponse: ContentResponse?,
            existingModel: ConfigModel?,
    ): List<EarningSummaryBrandShops> =
            contentResponse?.earningSummaryBrandShops
                    ?: existingModel?.earningSummaryBrandShops.orEmpty()

    private fun toFNATopOffPoints(
        mobileConfigResponse: MobileConfigResponse?,
        existingModel: ConfigModel?
    ): String = when {
        mobileConfigResponse?.fnaTopOffPoints?.isNotEmpty() == true ||
            existingModel?.fnaTopOffPoints != null -> {
            mobileConfigResponse?.fnaTopOffPoints
                ?: existingModel?.fnaTopOffPoints
                ?: FNA_TOP_OFF_POINTS_DEFAULT // should never happen
        }

        else -> FNA_TOP_OFF_POINTS_DEFAULT
    }

    private fun toSensitiveDestinationWordList(
        mobileConfigResponse: MobileConfigResponse?,
        existingModel: ConfigModel?
    ): List<String>? =
        mobileConfigResponse?.sensitiveDestinationWordList
            ?: existingModel?.sensitiveDestinationWordList

    private fun toCityQuickAccessFilterMap(
        mobileConfigResponse: MobileConfigResponse?,
        existingModel: ConfigModel?
    ): Map<String, List<String>>? =
        mobileConfigResponse?.cityQuickAccessFilterMap
            ?: existingModel?.cityQuickAccessFilterMap

    private fun toCitySuggestionMappings(
        mobileConfigResponse: MobileConfigResponse?,
        existingModel: ConfigModel?
    ) = mobileConfigResponse?.citySuggestionMappings
        ?: existingModel?.citySuggestionMappings

    private fun toChinaAppIdentifier(
        mobileConfigResponse: MobileConfigResponse?,
        existingModel: ConfigModel?
    ): String? =
        mobileConfigResponse?.chinaAppIdentifier
            ?: existingModel?.chinaAppIdentifier

}
