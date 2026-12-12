package com.marriott.mrt.v10.core.persistence.models.feature_flag

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.extensions.toBooleanIgnoreCase
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.DeviceUtils

const val FLAG_ON: String = true.toString()
const val FLAG_OFF: String = false.toString()
const val FLAG_RECIPE_A: String = "recipeA"
const val FLAG_RECIPE_B: String = "recipeB"
const val FLAG_RECIPE_C: String = "recipeC"
const val FLAG_RECIPE_D: String = "recipeD"

/**
 * Model that represents a feature flag used to control functionality in the app.
 *
 * @param flagName The remote name of this flag. This matches the [FeatureFlagEntry.flagName] value.
 * @param flagBoolean The optional Boolean representation of [flagValue] or null if flagValue isn't
 * true/false. If this is null, [flagValue] should be checked for A/B/C values.
 * @param flagValue The String value of the flag. If [flagBoolean] is null, this should be checked
 * for A/B/C feature flag values. This will either be populated from the [remoteSource], or it will
 * be set as the [FeatureFlagEntry.defaultValue] if the remoteSource is [FlagRemoteSource.None] or
 * [FlagRemoteSource.Dark].
 * @param localValue This will be set if the flag value has been overridden from the Debug Menu. If
 * no override has been set from the Debug Menu this will be null.
 * @param remoteSource Indicates which remote system, if any, has provided this flag's value.
 * @param remoteRawValue The raw String value received from the remote source for this flag. If no
 * remote source is available this will be null.
 */
@Entity
data class FeatureFlagModel(
    @PrimaryKey
    val flagName: String,
    val flagBoolean: Boolean?,
    val flagValue: String?,
    val localValue: String?,
    val remoteSource: FlagRemoteSource,
    val remoteRawValue: String?
) : BaseModel(currentModelVersion = 1) {

    /**
     * Should be used to determine if the flag is enabled or not. This gives priority to any local
     * override before checking the actual flag value.
     *
     * @param enabledValue The value that means this flag is enabled. This defaults to "true" for
     * simple true/false flags, but for A/B flags another value can be checked here to determine
     * which state is enabled for the user.
     */
    fun isFlagEnabled(enabledValue: String = FLAG_ON): Boolean {
        return localValue?.equals(enabledValue, true)
            ?: flagBoolean
            ?: MainApplication.instance.keyFlagUtils.getValueWithRules(flagValue)?.equals(
                enabledValue, true
            )
            ?: flagValue?.equals(enabledValue, true)
            ?: (
                FeatureFlagEntry.defaultValueByFlagName(flagName)
                    .equals(enabledValue, true)
                ) // should never get here
    }
}

data class FeatureFlagModelUpdate(val flagName: String, val localValue: String?)

enum class FlagRemoteSource { Artifactory, Target, None, Dark }

private val targetEnvironmentSuffix = if (BuildConfig.IS_PROD) "PROD" else "DEV"

/**
 * Defines all feature flags supported by the app and their default value until a network or local
 * value is set. The hideFlag value can optionally be set to true here to remove a feature flag from
 * the developer's override menu.
 *
 * @param flagName This is the name of the flag in Artifactory. Whenever possible, new flag names
 * should be the same between Android and iOS. These typically follow the format:
 * MRT{FeatureName}Feature
 *
 * @param defaultValue The value of the flag until a remote value is received.
 *
 * @param targetFlagName If Artifactory indicates that a flag's value should be fetched from Adobe
 * Target, this is the key that will be used to get the flag from Target. New flags (10.0+)
 * typically shouldn't provide a value here, by default this will use: {flagName}_Android_{DEV/PROD}.
 * For legacy flags, an override can be provided to specify the name of the existing flag in Adobe
 * Target that doesn't match the new format.
 *
 * @param hideFlag Optionally set this value to True for sensitive flags that shouldn't appear in
 * the developer's flag override menu.
 *
 * @param dark Optionally set this value to True to disable changes from remote. This means
 * that any build that has this boolean set to true will only use the default value and ignore
 * remote values being returned. A Tester can still override the default value in the debug menu.
 */
enum class FeatureFlagEntry(
    val flagName: String,
    val defaultValue: String,
    val targetFlagName: String = "${flagName}_Android_$targetEnvironmentSuffix",
    val hideFlag: Boolean = false,
    val dark: Boolean = false,
    val isDTT: Boolean = false,
) {
    //////////////////////////////////////////////////////////////////////////////////////////
    // PLATFORM
    //////////////////////////////////////////////////////////////////////////////////////////
    BRANCH_DEEP_LINK(
        flagName = "MRT_Android_Branch_Deeplink",
        defaultValue = FLAG_ON
    ),
    CERT_PINNING_DISABLED(
        flagName = "MRT_ANDROID_LOGGING_URL_OFF",
        defaultValue = (!(DeviceUtils.BonvoyBuildConfig.isProd() && !BuildConfig.DEBUG)).toString(), // cert pinning disabled for non-prod builds && prod debug builds
        hideFlag = true
    ),
    CONFIG_ENABLE_IF_MODIFIED_SINCE(
        flagName = "MRT_ANDROID_CONFIG_ENABLE_IF_MODIFIED_SINCE",
        defaultValue = FLAG_OFF
    ),

    MRT_DYNAMIC_HOST_FEATURE(
        flagName = "MRTDynamicHostFeature",
        defaultValue = FLAG_OFF,
    ),
    MRT_PROPERTY_MEDIA_DAC(
        flagName = "MRTPropertyMediaDac",
        defaultValue = FLAG_OFF
    ),
    MRT_DAC_ANCILLARY_IMAGE_SORT(
        flagName = "MRTDacAncillaryImageSort",
        defaultValue = FLAG_OFF
    ),
    MRT_MBOP_PROPERTY_MEDIA_DAC(
        flagName = "MRTMBOPPropertyMediaDac",
        defaultValue = FLAG_OFF
    ),
    MRT_NAV_TAB_ANALYTICS(
        flagName = "MRTNavTabAnalyticsFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_PROPERTY_ATTRACTIONS_GQL(
        flagName = "MRTPropertyAttractionsGQL",
        defaultValue = FLAG_OFF
    ),
    MRT_ANALYTICS_TO_EDGE(
        flagName = "MRTAnalyticsToEdge",
        defaultValue = FLAG_OFF
    ),
    MRT_TARGET_TO_EDGE(
        flagName = "MRTTargetToEdge",
        defaultValue = FLAG_OFF
    ),
    MRT_AKAMAI_BMP(
        flagName = "MRTAkamaiBMPEnabledFeature",
        defaultValue = FLAG_ON
    ),
    MRT_EXCHANGE_RATES_GQL(
        flagName = "MRTExchangeRatesGQL",
        defaultValue = FLAG_OFF
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END PLATFORM
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // TRIPS - STAY & ARRIVAL
    //////////////////////////////////////////////////////////////////////////////////////////
    /*
     * MRT_DTT_TRIPS_DOMAIN_ENABLED recipes determine DTT/BAU OrderByConfirmation routing.
     * Recipe A - BAU Only
     * Recipe B - If property is ACRS or included in the DTT.json, call DTT. Otherwise call BAU.
     * Recipe C - DTT Only
     * This logic is temporary to ensure smooth rollout of DTT Reservation Retrieval.
     */
    MRT_DTT_TRIPS_DOMAIN_ENABLED(
        flagName = "MRTEnableDTTTripsDomainFeature",
        defaultValue = FLAG_RECIPE_A,
        isDTT = true,
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END TRIPS
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // DOJO - TRIPS STAY
    //////////////////////////////////////////////////////////////////////////////////////////
    MRT_DTT_FETCH_TRIPS_BY_PAGE(
        // Workaround for DTT using page number instead of offset.
        flagName = "MRTEnableDTTFetchTripsByPageFeature",
        defaultValue = FLAG_OFF,
        dark = true,
        isDTT = true,
    ),
    MRT_GUEST_EXPERIENCE_COACH_MARKS(
        flagName = "MRTGuestExperienceCoachMarksFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_GUEST_EXPERIENCE_FADE_ANIMATION(
        flagName = "MRTGuestExperienceFadeAnimationFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_NEW_RESERVATION_DETAILS(
        flagName = "MRTNewReservationDetailsFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_TRIPS_ROOM_UPGRADE_FEATURE(
        flagName = "MRTTripsRoomUpgradeFeature",
        defaultValue = FLAG_OFF,
    ),
    MRT_MODIFY_TRIP_NUA_REFUND_FEATURE(
        flagName = "MRTModifyTripNuaRefundFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_TRIPS_CUSTOMIZE_YOUR_STAY(
        flagName = "MRTTripsCustomizeYourStay",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_ACTIVE_TRIPS_CARD_COUNT_DOWN(
        flagName = "MRTActiveTripsCardCountdown",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_TRIPS_NUA_DTT_FEATURE(
        flagName = "MRTDTTTripsNUAFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_TRIPS_DTT_PROPERTY_RESTAURANT_QUERY(
        flagName = "MRTTripsDTTPropertyRestaurantQuery",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),

    MRT_TRIPS_RES_DETAILS_RES_REPOSITORY_FEATURE(
        flagName = "MRTReservationDetailsResRepositoryFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_TRIP_UPDATES_RESERVATION_REPOSITORY_FEATURE(
        flagName = "MRTTripUpdatesReservationRepositoryFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_GUEST_EXPERIENCE_RESERVATION_REPOSITORY_FEATURE(
        flagName = "MRTGuestExperienceReservationRepositoryFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END DOJO
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // NOMAD - TRIPS ARRIVAL
    //////////////////////////////////////////////////////////////////////////////////////////
    MOBILE_KEY_FRAUD_SCENARIO_NEW_ACCOUNT(
        flagName = "MRT_Fraud_Scenario_New_Account",
        defaultValue = FLAG_OFF,
    ),
    MOBILE_KEY_FRAUD_SCENARIO_1(
        flagName = "MRT_Fraud_Scenario_1",
        defaultValue = FLAG_OFF,
    ),
    MOBILE_KEY_FRAUD_SCENARIO_2(
        flagName = "MRT_Fraud_Scenario_2",
        defaultValue = FLAG_OFF,
    ),
    MRT_DTT_MOBILE_KEY_ENABLED(
        flagName = "MRTDTTMobileKeyEnabledFeature",
        defaultValue = FLAG_OFF,
    ),
    MRT_DTT_SMK_ENABLED(
        flagName = "MRTDTTSharedMobileKeyEnabledFeature",
        defaultValue = FLAG_OFF,
    ),
    EDIT_MOBILE_KEY_OPT_IN(
        flagName = "MRTEditMobileKeyOptIn",
        defaultValue = FLAG_OFF
    ),
    MOBILE_KEY_SHARE_SENDER_FLOW(
        flagName = "MRTSharedKeyCreationEnabledFeature",
        defaultValue = FLAG_OFF
    ),
    MOBILE_KEY_SHARE_MANAGEMENT(
        flagName = "MRTSharedKeyManagementEnabledFeature",
        defaultValue = FLAG_OFF
    ),
    MOBILE_KEY_SHARE_RECIPIENT_FLOW(
        flagName = "MRTSharedKeyRecipientEnabledFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_UBER_RESERVE_ENABLED(
        flagName = "MRTUberReserveFeature",
        defaultValue = FLAG_OFF,
        dark = false
    ),
    MRT_TRIPS_SONDER_FEATURE(
        flagName = "MRTTripsSonderFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_HOTEL_DETAILS_SONDER_FEATURE(
        flagName = "MRTHotelDetailsSonderFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_CHECK_IN_REFRESH_FEATURE(
        flagName = "MRTCheckInRefreshFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_WELCOME_GIFT_MESSAGES_V2(
        flagName = "MRTWelcomeGiftMessagesV2Feature",
        defaultValue = FLAG_OFF
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END NOMAD
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // LOOK
    //////////////////////////////////////////////////////////////////////////////////////////
    MARSHA_CODE_SEARCH_FEATURE(
        flagName = "MRTSearchByMarshaCode",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    FLEXIBLE_LINEUP_FEATURE(
        flagName = "MRTFlexibleLineupFeature",
        defaultValue = FLAG_OFF
    ),
    CATEGORY_SEARCH_FEATURE(
        flagName = "MRTCategorySearchFeature",
        defaultValue = FLAG_ON
    ),
    CATEGORY_SEARCH_LANE_FEATURE(
        flagName = "MRTCategorySearchLaneFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    CATEGORY_SEARCH_MARSHA_CODES_FEATURE(
        flagName = "MRTCategorySearchMarshaCodesFeature",
        defaultValue = FLAG_ON
    ),
    CATEGORY_SEARCH_BRAND_CODES_FEATURE(
        flagName = "MRTCategorySearchBrandCodesFeature",
        defaultValue = FLAG_ON
    ),
    MBOP_LOCATION_DEEPLINK_FEATURE(
        flagName = "MRTMBOPLocationDeeplinkFeature",
        defaultValue = FLAG_ON
    ),
    BRAND_FILTERS_REDESIGN_FEATURE(
        flagName = "MRTBrandFiltersRedesignFeature",
        defaultValue = FLAG_ON
    ),
    SEARCH_RESULTS_POINT_SAVERS_FEATURE(
        flagName = "MRTSearchResultsPointSaversFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    RECOMMENDED_SORT_ORDER_FEATURE(
        flagName = "MRTRecommendedSortOrderFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    SEARCH_RESULTS_FALLBACK_FEATURE(
        flagName = "MRTSearchResultsFallbackFeature",
        defaultValue = FLAG_ON
    ),
    FORCE_SEARCH_RESULTS_FAILURE_FEATURE(
        flagName = "MRTForceLARFailureFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    SEARCH_RESULTS_DISTANCE_FILTER_FEATURE(
        flagName = "MRTSearchResultsDistanceFilterFeature",
        defaultValue = FLAG_ON
    ),
    SEARCH_RESULTS_POINTS_FILTER_FEATURE(
        flagName = "MRTSearchResultsPointsFilterFeature",
        defaultValue = FLAG_ON
    ),
    SEARCH_RESULTS_ALL_INCLUSIVE_FEATURE(
        flagName = "MRTSearchResultsAllInclusiveFilterFeature",
        defaultValue = FLAG_ON
    ),
    MRT_DTT_BY_GEO_LAR_FEATURE(
        flagName = "MRTDTTByGeolocationLARFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_BY_PROPERTIES_LAR_FEATURE(
        flagName = "MRTDTTByPropertyIdsLARFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_BY_LOCATION_LAR_FEATURE(
        flagName = "MRTDTTByLocationLARFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_FLEX_DATE_CALENDAR_FEATURE(
        flagName = "MRTDTTFlexDateCalendarFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_FLEX_DATE_FOOTER_FEATURE(
        flagName = "MRTDTTFlexDateFooterFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_FLEX_DATE_ROLL_OUT_FEATURE(
        flagName = "MRTDTTFlexDateRollOutFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),

    // This controls displaying the Pick Up Where You Left Off card tile on the Location Input Screen
    PICK_UP_WHERE_YOU_LEFT_OFF_SEARCH_FEATURE(
        flagName = "MRTPickUpWhereYouLeftOffSearchFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),

    // This controls displaying the Pick Up Where You Left Off card tile on the Book tab
    PICK_UP_WHERE_YOU_LEFT_OFF_BOOKING_FEATURE(
        flagName = "MRTPickUpWhereYouLeftOffBookingFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    SEARCH_BAR_ANIMATION_FEATURE(
        flagName = "MRTSearchBarAnimationFeature",
        defaultValue = FLAG_ON
    ),
    MRT_QRV_ASSOCIATE_RATE_FEATURE(
        flagName = "MRTQRVAssociateRateFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_QRV_CORPORATE_RATE_FEATURE(
        flagName = "MRTQRVCorporateRateFeature",
        defaultValue = FLAG_OFF
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END LOOK
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // UPSELL
    //////////////////////////////////////////////////////////////////////////////////////////
    CHASE_INSTANT_CREDIT_ENABLED(
        flagName = "MRT_ANDROID_CHASE_INSTANT_CREDIT_ENABLED",
        defaultValue = FLAG_OFF
    ),
    CHASE_OFFERS_ENABLED(
        flagName = "MRT_ANDROID_CHASE_OFFERS_ENABLED",
        defaultValue = FLAG_ON
    ),
    CO_BRAND_SERVICES_ENABLED(
        flagName = "MRT_ANDROID_CO_BRAND_SERVICES_ENABLED",
        defaultValue = FLAG_ON
    ),
    MRT_COBRAND_BENEFITS_SPOTLIGHT(
        flagName = "MRTCoBrandBenefitsSpotlightFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_DCA_PHASE_ONE(
        flagName = "MRTDCAPhase1Feature",
        defaultValue = FLAG_OFF
    ),
    MRT_SEND_ALL_COBRAND_OFFER_CODES(
        flagName = "MRTSendAllCobrandOfferCodes",
        defaultValue = FLAG_OFF
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END UPSELL
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // COMMERCE
    //////////////////////////////////////////////////////////////////////////////////////////
    ALLIANZ_TRIP_INSURANCE(
        flagName = "MRT_Android_Allianz_Trip_Insurance",
        defaultValue = FLAG_ON
    ),
    FREE_NIGHT_AWARDS(
        flagName = "MRTFreeNightAwardsFeature",
        defaultValue = FLAG_ON
    ),
    FULL_PRICE_DISPLAY(
        flagName = "MRT_ANDROID_FULL_PRICE_DISPLAY",
        defaultValue = FLAG_OFF
    ),
    LAR_USE_EAPI(
        flagName = "MRTLarUseEapiFeature",
        defaultValue = FLAG_ON
    ),
    MANDATORY_FEES(
        flagName = "MRTMandatoryFeesFeature",
        defaultValue = FLAG_OFF
    ),
    MANDATORY_FEES_US_ONLY(
        flagName = "MRTMandatoryFeesUSOnlyFeature",
        defaultValue = FLAG_ON
    ),
    MANDATORY_FEES_BITMASKING(
        flagName = "MRTMandatoryFeesBitmaskingFeature",
        defaultValue = FLAG_ON
    ),
    MANDATORY_FEES_TOOLTIP(
        flagName = "MRTMandatoryFeesTooltipFeature",
        defaultValue = FLAG_ON
    ),
    MBOP_ANYWHERE(
        flagName = "MRTMBOPAnywhereFeature",
        defaultValue = FLAG_ON
    ),
    MBOP_FEATURE(
        flagName = "MRTMBOPFeature",
        defaultValue = FLAG_ON
    ),
    MBOP_OFFER_BY_ID(
        flagName = "MRTMBOPOfferByIdUXLQuery",
        defaultValue = FLAG_OFF
    ),

    /**
     * Room List
     */
    MRT_DTT_PROPERTY_RESERVATION_SYSTEM_LOOKUP(
        flagName = "MRTDTTPropertyReservationSystemLookupFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_SHOPPABLE_ATTRIBUTES(
        flagName = "MRTDTTShoppableAttributes",
        defaultValue = FLAG_OFF,
        dark = true,
        isDTT = true,
    ),

    // Part of Fix for Multi Redemption Room Bookings
    MULTI_ROOM_REDEMPTION(
        flagName = "MRTMultiRoomRedemptionFix",
        defaultValue = FLAG_ON
    ),
    REUNIFY_FLAG(
        flagName = "MRTSendReunifyFlag",
        defaultValue = FLAG_ON
    ),
    USER_PAYMENTS_USE_EAPI(
        flagName = "MRTUserPaymentsUseEapiFeature",
        defaultValue = FLAG_ON,
        dark = true
    ),
    MARRIOTT_PLATFORM_BANNER_UI(
        flagName = "MRTBannersUIFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    ROOM_LIST_STANDARD_RATES_FILTER(
        flagName = "MRTRoomListStandardRatesFilterFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_ONE_PAGE_RLM(
        flagName = "MRTOnePageRLM",
        defaultValue = FLAG_OFF,
    ),
    ROOM_RATE_NON_ROOM_PRODUCTS(
        flagName = "MRTNonRoomProductFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    SEARCH_LOCATION_USE_EAPI(
        flagName = "MRTSearchLocationUseEapiFeature",
        defaultValue = FLAG_ON,
        dark = true
    ),
    MGP_YOUR_SEARCH_REDESIGN(
        flagName = "MRTMGPRedesignYourSearchFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MGP_SEARCH_MODALS_REDESIGN(
        flagName = "MRTMGPRedesignSearchModalsFeature",
        defaultValue = FLAG_ON,
        dark = true
    ),
    MGP_SEARCH_LOCATION_REDESIGN(
        flagName = "MRTMGPRedesignSearchLocationFeature",
        defaultValue = FLAG_ON
    ),
    SHOW_CN_CALENDAR_SPECIAL_DAY(
        flagName = "MRTShowCnCalendarSpecialDayFeature",
        defaultValue = FLAG_OFF,
    ),
    CHINA_FIRST_COPY_BOOKING(
        flagName = "MRT_Android_ChinaFirstCopyEnrollment_Booking",
        defaultValue = FLAG_OFF,
        targetFlagName = AppConfig.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_BOOKING
    ),
    MRT_EMAIL_CONFIRMATION_INDICATOR(
        flagName = "MRTEmailConfirmationIndicator",
        defaultValue = FLAG_OFF
    ),

    // Accertify -- FOR TESTING ONLY, should never be exposed for production release gold builds
    SKIP_ACCERTIFY(
        flagName = "MRTSkipAccertifyFeature",
        defaultValue = FLAG_OFF,
        dark = true,
        hideFlag = BuildConfig.IS_PROD && !BuildConfig.DEBUG
    ),
    SHOW_ON_PROPERTY_RESTAURANT_SHARE(
        flagName = "OnPropertyRestaurantShareFeature",
        defaultValue = FLAG_OFF
    ),
    DESTINATION_SEARCH_FEATURE(
        flagName = "MRTDestinationSearchFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_ROOM_UPGRADE_FEATURE(
        flagName = "MRTRoomUpgradeFeature",
        defaultValue = FLAG_ON
    ),
    MRT_DTT_CANCEL_RESERVATION_FEATURE(
        flagName = "MRTDTTCancelReservationFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_MODIFY_BOOKING_FEATURE(
        flagName = "MRTDTTModifyBookingFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_MODIFY_CONFIRM_CHANGES_REDESIGN(
        flagName = "MRTModifyConfirmChangesRedesign",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_STUDIO_RES_FEATURE(
        flagName = "MRTStudioResFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_DTT_GROUPS_RESLINK_FEATURE(
        flagName = "MRTDTTGroupsReslinkFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),

    MRT_DTT_GROUPS_RESLINK_SUPPRESS_NRP(
        flagName = "MRTDTTGroupsReslinkSuppressNRPs",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_CUSTOM_BRANDS_FEATURE(
        flagName = "MRTCustomBrandsFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_CUSTOM_BRANDS_SHOW_BOTTOM_SHEET_FEATURE(
        flagName = "MRTCustomBrandsShowBottomSheetFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_DTT_BOOKING_FEATURE(
        flagName = "MRTDTTBookingFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_BOOKING_ROLLOUT_FEATURE(
        flagName = "MRTDTTBookingRolloutFeature",
        defaultValue = FLAG_OFF,
        isDTT = true,
    ),
    MRT_DTT_PROPERTY_TYPE_BY_ID(
        flagName = "MRTDTTPropertyTypeById",
        defaultValue = FLAG_OFF,
        dark = true,
        isDTT = true,
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END COMMERCE
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // LOYALTY
    //////////////////////////////////////////////////////////////////////////////////////////
    MAGLEV(
        flagName = "MRT_ANDROID_MAGLEV_QR_CODE",
        defaultValue = FLAG_OFF
    ),
    CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE(
        flagName = "MRTCelebratoryMomentsBirthdayFeature",
        defaultValue = FLAG_ON
    ),
    CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE(
        flagName = "MRTCelebratoryMomentsNextLevelFeature",
        defaultValue = FLAG_ON
    ),
    CELEBRATORY_MOMENTS_LIFETIME_FEATURE(
        flagName = "MRTCelebratoryMomentsLifetimeFeature",
        defaultValue = FLAG_ON
    ),
    SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE(
        flagName = "MRTShowRewardsRenewNightsCopyFeature",
        defaultValue = FLAG_ON
    ),
    CHINA_FIRST_COPY_JOIN(
        flagName = "MRT_Android_ChinaFirstCopyEnrollment_Join",
        defaultValue = FLAG_OFF,
        targetFlagName = AppConfig.FEATURE_FLAG_MRT_ANDROID_CHINA_FIRST_COPY_JOIN
    ),
    CONTEXT_MENU_GLOBAL(
        flagName = "MRTContextMenuFeature",
        defaultValue = FLAG_ON
    ),
    MRT_RESIDENCE_OWNER_FEATURE(
        flagName = "MRTResidenceOwnerFeature",
        defaultValue = FLAG_ON
    ),
    MRT_GPC8_FEATURE(
        flagName = "MRTGPC8Feature",
        defaultValue = FLAG_OFF
    ),
    MRT_WISHLIST_FEATURE(
        flagName = "MRTWishListFeature",
        defaultValue = FLAG_ON
    ),
    MRT_WISHLIST_WILDCARD_SUPPORT_FEATURE(
        flagName = "MRTWishListWildCardSupportFeature",
        defaultValue = FLAG_ON
    ),
    MRT_WISHLIST_MAP_VIEW(
        flagName = "MRTWishlistMapView",
        defaultValue = FLAG_OFF
    ),

    // TODO Remove once we have new API for adding phone number with OTP
    MFA_SHOW_UPDATE_MOBILE_NUMBER_SCREEN(
        flagName = "MFAShowUpdateMobileNumberScreen",
        defaultValue = FLAG_OFF
    ),

    /**
     * When enabled: (1) MFA option labels use masked email/phone from CIAM responses (EAA/HRT),
     * and (2) selected CIAM GraphQL operations send HTTP header `enable_mfa_types: true` so CIAM
     * returns masked contacts: `androidHrtUpdateCustomerPassword`,
     * `androidHrtUpdateCustomerContactInformation`, `androidHrtUpdateCustomerAuthPreference`,
     * `androidEAASignInUserWithoutMFA`, `androidHrtGiftCardInfo`. When disabled (default): Android
     * applies frontend masking, and the app sends `enable_mfa_types: false` on those operations
     * (CUST-20295).
     */
    MRT_MFA_MASKING_SOURCE_CIAM(
        flagName = "MRTMfaMaskingSourceCiamFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_MOBILE_PHONE_AUTH_CHANGE_PASSWORD_VIE_EMAIL_FEATURE(
        flagName = "MRTMobilePhoneAuthChangePasswordViaEmailFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_AUTH_ENROLLMENT_FEATURE(
        flagName = "MRTMobilePhoneEnrollmentFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_AUTH_ACTIVATED_FEATURE(
        flagName = "MRTMobilePhoneActivatedFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_AUTH_PHONE_VERIFY_FEATURE(
        flagName = "MRTMobilePhoneVerifyFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE(
        flagName = "MRTMobilePhoneResetPasswordFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_AUTH_FEATURE(
        flagName = "MRTMobilePhoneAuthFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_MOBILE_PHONE_MANAGE_PROFILE_FEATURE(
        flagName = "MRTMobilePhoneManageProfileFeature",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MFA_GLOBAL_FEATURE(
        flagName = "MRTMultiFactorAuthenticationFeature",
        defaultValue = FLAG_ON
    ),
    MFA_USA_AND_CANADA_ONLY_FEATURE(
        flagName = "MRTMultiFactorUSandCanadaOnlyFeature",
        defaultValue = FLAG_ON
    ),
    MFA_SIGNIN_MODAL_NUDGE_FEATURE(
        flagName = "MRTMultiFactorSignInModalNudgeFeature",
        defaultValue = FLAG_OFF
    ),
    MFA_HIDE_SWITCH_FEATURE(
        flagName = "MRTHideEnhancedSecuritySwitchFeature",
        defaultValue = FLAG_ON
    ),
    MFA_MOBILE_KEY_PROMPT(
        flagName = "MRTEnhancedSecurityMKFeature",
        defaultValue = FLAG_ON
    ),
    MRT_AMBASSADOR_ELITE_FEATURE(
        flagName = "MRTAmbassadorFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_AMBASSADOR_CONCIERGE_FEATURE(
        flagName = "MRTAmbassadorConciergeFeature",
        defaultValue = FLAG_OFF
    ),
    BEAR_WITH_US_MESSAGING(
        flagName = "BearWithUsMessagingP1",
        defaultValue = FLAG_ON,
    ),
    MRT_NEW_ONE_CLICK_JOIN(
        flagName = "MRTNewOneClickJoinFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE(
        flagName = "MRTBypassInterruptDeeplinkFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_ANNUAL_PROCESSING_INTERRUPT(
        flagName = "MRTAnnualProcessingInterrupt",
        defaultValue = FLAG_OFF
    ),
    MRT_UNITED_SPEND_TRACKER(
        flagName = "MRTUnitedSpendTracker",
        defaultValue = FLAG_OFF
    ),
    MRT_HVMB_FEATURE(
        flagName = "MRTHvmbSeamlessAuth",
        defaultValue = FLAG_OFF
    ),
    MRT_SONDER_SEAMLESS_AUTH(
        flagName = "MRTSonderSeamlessAuth",
        defaultValue = FLAG_OFF
    ),
    MRT_MCOM_SEAMLESS_AUTH(
        flagName = "MRTMcomSeamlessAuth",
        defaultValue = FLAG_OFF
    ),
    MRT_WELCOME_VIDEO_ACCOUNT(
        flagName = "MRTWelcomeVideoAccount",
        defaultValue = FLAG_OFF
    ),
    MRT_HRT_403_HANDLING(
        flagName = "MRTHrt403HandlingFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_PROMOTION_TEMPLATES(
        flagName = "MRTPromotionTemplates",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_STRETCH_MESSAGE_FEATURE(
        flagName = "MRTStretchMessagingFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_SHOW_DUAL_NUDGE(
        flagName = "MRTShowDualNudge",
        defaultValue = FLAG_ON
    ),
    MRT_SHOW_MARKETING_NUDGE(
        flagName = "MRTShowMarketingNudge",
        defaultValue = FLAG_ON
    ),
    MRT_INCREASE_ACCOUNT_ACTIVITY_HISTORY_FEATURE(
        flagName = "MRTIncreaseAccountActivityHistoryFeature",
        defaultValue = FLAG_OFF
    ),
    MRT_PROFILE_REFRESH_NUDGE_FEATURE(
        flagName = "MRTProfileRefreshNudgeFeature",
        defaultValue = FLAG_ON,
        dark = true
    ),
    MRT_LOYALTY_EARNINGS_SUMMARY(
        flagName = "MRTLoyaltyEarningsSummary",
        defaultValue = FLAG_OFF
    ),
    MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW(
        flagName = "MRTEnableNUAFiveDayWindow",
        defaultValue = FLAG_OFF
    ),
    MRT_LOYALTY_EARN_PAGE(
        flagName = "MRTEarnPage",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_LOYALTY_REDEEM_PAGE(
        flagName = "MRTRedeemPage",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_LOYALTY_COMPASS(
        flagName = "MRTLoyaltyCompass",
        defaultValue = FLAG_OFF,
        dark = true
    ),
    MRT_LOYALTY_QUALIFIED_RATE_VALIDATION(
        flagName = "MRTLoyaltyQualifiedRateValidation",
        defaultValue = FLAG_OFF
    ),
    MRT_LOYALTY_CORPORATE_QUALIFIED_RATE_VALIDATION(
        flagName = "MRTLoyaltyCorporateQualifiedRateValidation",
        defaultValue = FLAG_OFF
    ),
    MRT_LOYALTY_GIFT_CARD_LOCK_FEATURE_ENABLED(
        flagName = "MRTLoyaltyGiftCardLockFeatureEnabled",
        defaultValue = FLAG_ON
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END LOYALTY
    //////////////////////////////////////////////////////////////////////////////////////////

    //////////////////////////////////////////////////////////////////////////////////////////
    // APAC
    //////////////////////////////////////////////////////////////////////////////////////////
    MRT_CN_BROWSE_MODE_FEATURE(
        flagName = "MRTCnBrowseModeFeature",
        defaultValue = FLAG_ON,
        dark = true
    ),
    MRT_CN_LAUNCH_ADS_FEATURE(
        flagName = "MRTCnLaunchAdsFeature",
        defaultValue = FLAG_ON
    ),
    MRT_CN_CLIENT_ID_ENABLED(
        flagName = "MRTCNClientIDEnabled",
        defaultValue = FLAG_OFF
    ),
    //////////////////////////////////////////////////////////////////////////////////////////
    // END APAC
    //////////////////////////////////////////////////////////////////////////////////////////

    MRT_CN_SEARCH_QUICK_ACCESS_FILTER_FEATURE(
        flagName = "MRTSearchQuickAccessFilter",
        defaultValue = FLAG_OFF
    ),

    MRT_DISCOVER_LOYALTY_SUB_TAB_CMS(
        flagName = "MRTDiscoverLoyaltySubTabCMS",
        defaultValue = FLAG_OFF
    ),

    // Except Mobile Key and Shared Key for now
    MRT_ENABLE_ALL_DTT_FEATURE(
        flagName = "MRTEnableAllDttFeature",
        defaultValue = FLAG_ON,
    ),

    MRT_LOYALTY_DIDI_FEATURE_ENABLED(
        flagName = "MRTLoyaltyDidiFeatureEnabled",
        defaultValue = FLAG_OFF,
    );

    /**
     * Get the [defaultValue] as a [Boolean]. If the value can't be treated as a Boolean, this will
     * default to false. If the defaultValue is some A/B String, this should not be used.
     */
    val defaultValueAsBoolean: Boolean = this.defaultValue.toBooleanIgnoreCase()

    companion object {
        fun defaultValueByFlagName(flagName: String): String =
            entries.find { it.flagName == flagName }?.defaultValue ?: FLAG_OFF
    }
}
