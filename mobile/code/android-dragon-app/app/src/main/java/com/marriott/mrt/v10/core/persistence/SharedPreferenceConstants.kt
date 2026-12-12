package com.marriott.mrt.v10.core.persistence

import com.marriott.mrt.v10.core.util.DeviceUtils

/**
 * Utility class to store any {@link SharedPreferences} constants needed for the entire app
 */
object SharedPreferenceConstants {

    private const val PREFS_ARG_PREFIX = "KEY_SHARED_PREFS_ARG_"

    object ApplicationStatePrefs {
        const val NAME = "ApplicationStatePrefs"

        object Keys {
            const val GENERATED_DEVICE_ID = "GENERATED_DEVICE_ID"
            const val APP_VERSION_OPENED_PREVIOUS = "APP_VERSION_OPENED_PREVIOUS"
            const val APP_VERSION_OPENED_LATEST = "APP_VERSION_OPENED_LATEST"
            const val FEATURE_FLAG_ARTIFACTORY_LAST_MODIFIED =
                    "FEATURE_FLAG_ARTIFACTORY_LAST_MODIFIED"
            fun versionedKeyArtifactoryLastModified(): String {
                return FEATURE_FLAG_ARTIFACTORY_LAST_MODIFIED + DeviceUtils.Versions.getSimpleVersionName()
            }
        }
    }

    object CelebrationConfettiPrefs {
        const val NAME = "CelebrationConfettiPrefs"

        object Keys {
            const val IS_JOINING = "IS_JOINING"
            const val IS_JOINING_FROM_TRIPS = "IS_JOINING_FROM_TRIPS"
            const val BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE =
                    "BIRTHDAY_CELEBRATION_SHOWN_YEAR_VALUE"

            @Deprecated("From v10.30+, use lifetimeLevelValue instead.")
            const val LIFETIME_LEVEL_VALUE = "LIFETIME_LEVEL_VALUE"

            @Deprecated("From v10.30+, use memberLevelCode instead.")
            const val MEMBER_LEVEL_CODE = "MEMBER_LEVEL_CODE"

            @Deprecated("From v10.46+, use nightsDetailMemberLevelCode instead.")
            const val NIGHTS_DETAIL_MEMBER_LEVEL_CODE = "NIGHTS_DETAIL_MEMBER_LEVEL_CODE"
            const val RENEWAL_YEAR = "RENEWAL_YEAR"

            val memberLevelCode = { customerId: String ->
                "$customerId:MEMBER_LEVEL_CODE"
            }
            val lifetimeLevelValue = { customerId: String ->
                "$customerId:LIFETIME_LEVEL_VALUE"
            }
            val nightsDetailMemberLevelCode = { customerId: String ->
                "$customerId:NIGHTS_DETAIL_MEMBER_LEVEL_CODE"
            }

            fun getMyAccountPreviousPoints(customerId: String) = "$customerId:PREVIOUS_POINTS"
        }
    }

    object BiometricPrefs {
        const val NAME = "BiometricPrefs"

        object Keys {
            const val ENABLE_BIOMETRIC = "ENABLE_FINGERPRINT"
            const val BIOMETRIC_REGISTERED = "FINGERPRINT_REGISTERED"
            const val ENABLE_KEYGUARD = "ENABLE_KEYGUARD"
            const val BIOMETRIC_HARDWARE_AVAILABLE = "FINGERPRINT_HARDWARE_AVAILABLE"
        }
    }

    object OnboardPrefs {
        const val NAME = "OnboardPrefs"

        object Keys {
            const val ON_BOARD_DISPLAYED = "ON_BOARD_DISPLAYED"
        }
    }

    object KoreanConsentPrefs {
        const val NAME = "KoreanConsentPrefs"

        object Keys {
            const val IS_ALL_TERMS_ACCEPTED = PREFS_ARG_PREFIX + "IS_ALL_TERMS_ACCEPTED"
        }
    }

    object StartUpConsentPrefs {
        const val NAME = "StartUpConsentPrefs"

        object Keys {
            const val START_UP_CONSENT_ACCEPTED = "START_UP_CONSENT_ACCEPTED_"
        }
    }

    object HomeSearchHubCoachPrefs {
        const val NAME = "HomeSearchHubCoachPrefs"

        object Keys {
            const val HOME_SEARCH_HUB_COACH_TIP_DISPLAYED = "HOME_SEARCH_HUB_COACH_TIP_DISPLAYED"
        }
    }

    object DailyPosterCheckStatusPrefs {
        const val NAME = "DailyPosterCheckStatusPrefs"

        object Keys {
            const val TODAY_POSTER_CHECKED_ALREADY = "TODAY_POSTER_CHECKED_ALREADY"
        }
    }

    object InAppNoticeBannerStatusPrefs {
        const val NAME = "InAppNoticeBannerStatusPrefs"

        object Keys {
            const val MEMBER_NOTICE_BANNER_CANCELED = "MEMBER_NOTICE_BANNER_CANCELED"
            const val GUEST_NOTICE_BANNER_CANCELED = "GUEST_NOTICE_BANNER_CANCELED"
        }
    }

    object NotificationPrefs {
        const val NAME = "NotificationPrefs"

        object Keys {

            const val IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY =
                    "IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY"

            /*Key POINT_EXPIRED_DATE for caching the point expired date used to check whether the
            expired reminder is displayed to user*/
            const val POINT_EXPIRED_DATE = "POINT_EXPIRED_DATE"

            /* Retrieves the stored value indicating whether the stay push status should be update */
            const val SHOULD_UPDATE_STAY_PUSH_STATUS = "SHOULD_UPDATE_STAY_PUSH_STATUS"
            fun getStoredStayPushSubscriptionStatus(customerId: String) =
                    "$customerId:is_stay_push_subscribed"

            fun getMarketingPushNotificationStatusKey(customerId: String) =
                    "$customerId:MARKETING_PUSH_NOTIFICATION_STATUS"

            /*Function isPointExpiredReminderShown for caching the point expired days used to check whether the
           expired reminder is display to user*/
            fun getPointExpiredDays(customerId: String) = "$customerId:pointExpiredDays"
        }
    }

    object RewardsNumberPrefs {
        const val NAME = "RewardsNumberPrefs"

        // DO NOT Modify these keys.Carryover from legacy app(9.x).
        object Keys {
            const val REWARDS_NUMBER = "REWARDS_NUMBER"
            const val EMAIL_OR_REWARDS_NUMBER = "EMAIL_OR_REWARDS_NUMBER"
        }
    }

    object AuthPrefs {
        const val NAME = "AuthPrefs"

        object Keys {
            const val ACCESS_TOKEN = PREFS_ARG_PREFIX + "ACCESS_TOKEN"
            const val REFRESH_TOKEN = PREFS_ARG_PREFIX + "REFRESH_TOKEN"
            const val EXPIRES_IN_TIMESTAMP = PREFS_ARG_PREFIX + "EXPIRES_IN_TIMESTAMP"
            const val CUSTOMER_ID = PREFS_ARG_PREFIX + "CUSTOMER_ID"
            const val REWARDS_NUMBER = PREFS_ARG_PREFIX + "REWARDS_NUMBER"
            const val SALESFORCE_TOKEN = PREFS_ARG_PREFIX + "SALESFORCE_TOKEN"
            const val PASSWORD = PREFS_ARG_PREFIX + "PASSWORD"
            const val SALESFORCE_TOKEN_EXPIRES_IN =
                    PREFS_ARG_PREFIX + "SALES_FORCE_TOKEN_EXPIRES_IN"
            const val IS_FIRST_SIGN_IN = PREFS_ARG_PREFIX + "IS_FIRST_SIGN_IN"
            const val TEMP_CUST_ID = "TEMP_CUSTOMER_ID"
        }
    }

    object DebugPrefs {
        const val NAME = "DebugPrefs"

        object Keys {
            const val DSAP_CLUSTER_CODE = "DSAP_CLUSTER_CODE"
            const val IS_IMAGE_SOURCE_INDICATOR_ENABLED = "IS_IMAGE_SOURCE_INDICATOR_ENABLED"
            const val IS_UXL_FORCE_SAFELISTING_ENABLED = "IS_UXL_FORCE_SAFELISTING_ENABLED"
            const val IS_ON_DEVICE_MONITORING_ENABLED = "IS_ON_DEVICE_MONITORING_ENABLED"
            const val IS_MODEL_CACHING_DISABLED = "IS_MODEL_CACHING_DISABLED"
            const val OPTIONAL_UXL_ENVIRONMENT_PATH = "OPTIONAL_UXL_ENVIRONMENT_PATH"
            const val ANALYTICS_BATCH_ENABLED = "ANALYTICS_BATCH_ENABLED"
            const val DEM_PREFIX = "DEM_PREFERENCE_"
            const val DEM_IP_OVERRIDE = "DEM_PREFERENCE_IP_OVERRIDE"
            const val LOAD_LOCAL_TARGET_DEFAULT_DATA = "LOAD_LOCAL_TARGET_DEFAULT_DATA"
            const val SEND_UXL_MGP_DTT_HEADER = "SEND_UXL_MGP_DTT_HEADER"
            const val IS_QT_MONITOR_ENABLED = "IS_QT_MONITOR_ENABLED"
            const val VIRTUAL_URL_OVERRIDE = "VIRTUAL_URL_OVERRIDE"
            const val VIRTUAL_URL_PORT = "VIRTUAL_URL_PORT"
            const val PARTIAL_VIRTUAL_ENABLED_OVERRIDE = "PARTIAL_VIRTUAL_ENABLED_OVERRIDE"
            const val PARTIAL_VIRTUAL_OVERRIDE = "PARTIAL_VIRTUAL_OVERRIDE"
            const val WEBSITE_OVERRIDES = "WEBSITE_OVERRIDES"
            const val CMS_HOST_OVERRIDE = "CMS_HOST_OVERRIDE"
            const val CMS_SLUG_OVERRIDE = "CMS_SLUG_OVERRIDE"
            fun getModelOverrides(modelClassName: String) = "$modelClassName:OVERRIDES"
        }
    }

    object FeatureHighlightsPrefs {
        const val NAME = "FeatureHighlightsStatePrefs"
        const val IS_BYPASS_INTERRUPT_SET = "IS_BYPASS_INTERRUPT_SET"

        object Keys {
            fun getKeyLastShownFeatureHighlightsAppVersion(
                    encryptedCustomerId: String?
            ) = "LAST_SHOWN_FEATURE_HIGHLIGHTS_APP_VERSION_${encryptedCustomerId?.trim()}"
        }
    }

    object CnPersonalizedRecommendationPrefs {
        const val NAME = "CnPersonalizedRecommendationPrefs"

        object Keys {
            fun getKeyIsCheckedPersonalizedRecommendation(
                    encryptedCustomerId: String?
            ) = "CN_PERSONALIZED_RECOMMENDATION_IS_CHECKED_${encryptedCustomerId?.trim()}"
        }
    }

    object PromotionNudgePrefs {
        const val NAME = "PromotionNudgePrefs"

        object Keys {
            fun getLastPromotionNudgeForUserInMills(
                    customerId: String?
            ) = "$customerId:LAST_SEEN_PROMOTION_NUDGE_IN_MILLIS"
        }
    }

    object ProfileRefreshNudgePrefs {
        const val NAME = "ProfileRefreshNudgePrefs"

        object Keys {
            fun getLastProfilePromotionNudgeForUserInMills(
                    customerId: String
            ) = "$customerId:LAST_SEEN_PROFILE_REFRESH_NUDGE_IN_MILLIS"

            fun getIntervalInDaysForShowingProfileRefreshNudgeKey(
                    customerId: String
            ) = "$customerId:PROFILE_REFRESH_NUDGE_INTERVAL_DAYS"
        }
    }

    object BookingPrefs {
        const val NAME = "BookingPrefs"

        object Keys {
            const val USER_PREFERRED_CURRENCY = "USER_PREFERRED_CURRENCY"
            const val USER_TRAVELER_DETAIL = "USER_TRAVELER_DETAIL"
            const val STUDIO_RES = "STUDIO_RES"
            fun getTaxesAndFeesKey(customerId: String) = "$customerId:FULL_PRICE_SETTING"
            fun getCustomBrandDisplayKey(
                    encryptedCustomerId: String?,
                    brandCode: String
            ) = "CUSTOM_BRAND_${encryptedCustomerId?.trim()}_${brandCode.uppercase()}"
        }
    }

    object AnnualEliteProgramPrefs {
        const val NAME = "AnnualEliteProgramPrefs"

        object Keys {
            const val LAST_SEEN_ANNUAL_ELITE_NUDGE_IN_MILLIS =
                    "LAST_SEEN_ANNUAL_ELITE_NUDGE_IN_MILLIS"
        }
    }

    object WelcomeToTheProgramPrefs {
        const val NAME = "WelcomeToTheProgramPrefs"

        object Keys {

            fun getWelcomeToTheProgramKey(customerId: String?) =
                    "$customerId:WELCOME_TO_THE_PROGRAM"

        }
    }

    object LoyaltyPrefs {
        const val NAME = "LoyaltyPrefs"

        object Keys {
            const val REGISTERED_PROMOTION = "REGISTERED_PROMOTION"
            const val ANIMATE_REWARDS_MEMBER_CARD = "ANIMATE_REWARDS_MEMBER_CARD"

            fun getEarnSummaryMemberLevelKey(
                    customerId: String?
            ) = "$customerId:EARN_SUMMARY_MEMBER_LEVEL_CODE"

            fun getEarnSummaryShouldShowStatusUpgradeKey(
                    customerId: String?
            ) = "$customerId:EARN_SUMMARY_SHOULD_SHOW_STATUS_UPGRADE"

            fun getEarnSummaryMostRecentTrip(
                    customerId: String?
            ) = "$customerId:EARN_SUMMARY_MOST_RECENT_TRIP"

            fun getQuickAccessNUARewardDepositKey(customerId: String) =
                    "$customerId:QUICK_ACCESS_NUA_REWARD_DEPOSIT"

            fun getQuickAccessFNARewardDepositKey(customerId: String) =
                    "$customerId:QUICK_ACCESS_FNA_REWARD_DEPOSIT"

            fun getGiftCardsCountDepositKey(customerId: String) =
                "$customerId:GIFT_CARDS_COUNT_DEPOSIT"
        }
    }

    object TripsStayPrefs {
        const val NAME = "TripsStayPrefs"

        object Keys {

            fun getTripUpdatesModalShownForUserKey(customerId: String) =
                    "$customerId:TRIP_UPDATES_MODAL_SHOWN"

            fun getBellIconCoachMarkShownForUserKey(
                    customerId: String
            ) = "$customerId:TRIP_UPDATES_BELL_ICON_COACH_MARK_SHOWN"

            fun getResHubCoachMarkShownForUserKey(
                    customerId: String
            ) = "$customerId:RESERVATION_HUB_COACH_MARK_SHOWN"
        }
    }

    object LaunchAdsPrefs {
        const val NAME = "LaunchAdsPrefs"

        object Keys {
            const val IMAGE_URL = "IMAGE_URL"
            const val CACHED_IMAGE_PATH = "CACHED_IMAGE_PATH"
        }
    }

    object DiscoveryPrefs {
        const val NAME = "DiscoveryPrefs"

        object Keys {
            fun getMerchReadPostDateKey(customerId: String) = "$customerId:MERCH_READ_POST_DATE"
        }
    }

    object GiftCardPrefs {
        const val NAME = "GiftCardPrefs"

        object Keys {
            fun getRedemptionDontShowAgainKey(customerId: String) = "$customerId:GIFT_CARD_REDEMPTION_DONT_SHOW_AGAIN"
        }
    }

}
