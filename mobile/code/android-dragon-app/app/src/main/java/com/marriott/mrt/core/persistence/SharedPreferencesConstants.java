package com.marriott.mrt.core.persistence;

import android.content.SharedPreferences;

/**
 * Utility class to store any {@link SharedPreferences} constants needed for the entire app
 *
 * @deprecated - 10.0 - Keeping this for MVP to support other dependencies that will be removed.
 * New Shared Preference constants should be defined in SharedPreferenceConstants.kt.
 */
@Deprecated
public class SharedPreferencesConstants {

    private static final String PREFS_ARG_PREFIX = "KEY_SHARED_PREFS_ARG_";

    public static class EncryptionPrefs {
        public static final String NAME = "EncryptionPrefs";

        public static class Keys {
            public static final String ENCRYPTION_KEY = PREFS_ARG_PREFIX + "ENCRYPTION_KEY";
            public static final String ENCRYPTION_IV = PREFS_ARG_PREFIX + "ENCRYPTION_IV";
        }
    }

    public static class AuthPrefs {
        public static final String NAME = "AuthPrefs";

        public static class Keys {
            public static final String ACCESS_TOKEN = PREFS_ARG_PREFIX + "ACCESS_TOKEN";
            public static final String LAST_KNOWN_ACCESS_TOKEN = PREFS_ARG_PREFIX + "LAST_KNOWN_ACCESS_TOKEN";
            public static final String REFRESH_TOKEN = PREFS_ARG_PREFIX + "REFRESH_TOKEN";
            public static final String EXPIRES_IN = PREFS_ARG_PREFIX + "EXPIRES_IN";
            public static final String CUSTOMER_ID = PREFS_ARG_PREFIX + "CUSTOMER_ID";
            public static final String SALESFORCE_TOKEN = PREFS_ARG_PREFIX + "SALESFORCE_TOKEN";
            public static final String PASSWORD = PREFS_ARG_PREFIX + "PASSWORD";
            public static final String SALESFORCE_TOKEN_EXPIRES_IN = PREFS_ARG_PREFIX + "SALES_FORCE_TOKEN_EXPIRES_IN";
            public static final String IS_FIRST_SIGN_IN = PREFS_ARG_PREFIX + "IS_FIRST_SIGN_IN";
        }
    }

    public static class ConfigPrefs {
        public static final String NAME = "ConfigPrefs";

        public static class Keys {
            public static final String CONFIG_RESPONSE = PREFS_ARG_PREFIX + "CONFIG_V2_RESPONSE";
            public static final String CONTENT_RESPONSE = PREFS_ARG_PREFIX + "CONTENT_RESPONSE";
            public static final String LATE_CHECKOUT_DISABLED_PROPERTIES_RESPONSE = PREFS_ARG_PREFIX + "LATE_CHECKOUT_DISABLED_PROPERTIES_RESPONSE";
            public static final String VIEWED_USER_NOTIFICATION_MESSAGE_VERSION = PREFS_ARG_PREFIX + "VIEWED_USER_NOTIFICATION_MESSAGE_VERSION";
            public static final String VIEWED_ANDROID_APP_UPDATE_VERSION = PREFS_ARG_PREFIX + "VIEWED_ANDROID_APP_UPDATE_VERSION";
            public static final String CONFIG_UPDATE_HANDLED = PREFS_ARG_PREFIX + "CONFIG_UPDATE_HANDLED";
            public static final String CONFIG_RESPONSE_LAST_MODIFIED = PREFS_ARG_PREFIX + "CONFIG_RESPONSE_LAST_MODIFIED";
            public static final String CONTENT_RESPONSE_LAST_MODIFIED = PREFS_ARG_PREFIX + "CONTENT_RESPONSE_LAST_MODIFIED";
        }
    }

    public static class MarriottStatePrefs {
        public static final String NAME = "MarriottStatePrefs";

        public static class Keys {
            public static final String JSON_OBJECT = PREFS_ARG_PREFIX + "JSON_OBJECT";
            public static final String JSON_COUNTRY_LIST = PREFS_ARG_PREFIX + "COUNTRY_LIST";
            public static final String STAY_PUSH_NOTIFICATION_ENABLED = PREFS_ARG_PREFIX + "STAY_PUSH_NOTIFICATION_ENABLED";
            public static final String OFFER_PUSH_NOTIFICATION_ENABLED = PREFS_ARG_PREFIX + "OFFER_PUSH_NOTIFICATION_ENABLED";
            public static final String MARRIOTT_NAVIGATION_BARS_ENABLED = PREFS_ARG_PREFIX + "MARRIOTT_NAVIGATION_BARS_ENABLED";
            public static final String MARRIOTT_NAVIGATION_PULSE_ENABLED = PREFS_ARG_PREFIX + "MARRIOTT_NAVIGATION_PULSE_ENABLED";
            public static final String MARRIOTT_APP_TUTORIAL_COMPLETED = PREFS_ARG_PREFIX + "MARRIOTT_TUTORIAL_COMPLETED";
            public static final String MARRIOTT_APP_MOBILE_KEY_TUTORIAL_COMPLETED = PREFS_ARG_PREFIX + "MARRIOTT_MOBILE_KEY_TUTORIAL_COMPLETED";
            public static final String MARRIOTT_APP_LOOK_UP_RESERVATION_TUTORIAL_COMPLETED = PREFS_ARG_PREFIX + "MARRIOTT_LOOK_UP_RESERVATION_TUTORIAL_COMPLETED";
            public static final String MARRIOTT_APP_MULTI_RATES_TUTORIAL_COMPLETED = PREFS_ARG_PREFIX + "MARRIOTT_APP_MULTI_RATES_TUTORIAL_COMPLETED";
            public static final String MARRIOTT_APP_PROPERTY_INFO_FILE_HASH = PREFS_ARG_PREFIX + "MARRIOTT_PROPERTY_INFO_FILE_HASH";
            public static final String MAINTENANCE_MODE_LAST_KNOWN = PREFS_ARG_PREFIX + "MAINTENANCE_MODE_LAST_KNOWN";
            //  Changed the value to opt_in_notification1 as part of a fix to show opt in to both existing and new users.
            public static final String OPT_IN_NOTIFICATION = "opt_in_notification1";
            public static final String OPT_IN_LOCATION = "opt_in_location";
            public static final String NOTIFICATION_FLAG = "notification_flag";
            public static final String BUILD_NUMBER = "build_number";
            public static final String VERSION_NUMBER = "version_number";
            public static final String PUSH_NOTIFICATION_TOKEN = PREFS_ARG_PREFIX+ "PUSH_NOTIFICATION_REGISTRATION_TOKEN";
        }
    }

    public static class MarriottDebugStatePrefs {
        public static final String NAME = "MarriottDebugStatePrefs";

        public static class Keys {
            public static final String JSON_OBJECT = PREFS_ARG_PREFIX + "JSON_OBJECT";
        }
    }

    public static class UserSavedPrefs {
        public static final String NAME = "UserSavedPrefs";

        public static class Keys {
            public static final String SAVED_LIST_OF_RATE_TYPES_TEXT = "SAVED_LIST_OF_RATE_TYPES_TEXT";
            public static final String SAVED_LIST_OF_RATE_TYPES_TAG = "SAVED_LIST_OF_RATE_TYPES_TAG";
            public static final String SAVED_LIST_OF_SELECTED_RATE_TYPE_TAG_LIST = "SAVED_LIST_OF_SELECTED_RATE_TYPE_TAG_LIST";
            public static final String SELECTED_RATE_CODES = "SELECTED_RATE_CODES";
            public static final String SAVED_LIST_OF_SELECTED_RATE_TYPE_NAME_LIST = "SAVED_LIST_OF_SELECTED_RATE_TYPE_NAME_LIST";
            public static final String SAVED_LIST_OF_SELECTED_BRANDS_SET = "SAVED_LIST_OF_SELECTED_BRANDS_SET";
            public static final String IATA_NUMBER = "IATA_NUMBER";
            public static final String IATA_NUMBER_EXPIRY_DATE_TIME = "IATA_NUMBER_EXPIRY_DATE_TIME";
            public static final String IS_MULTIPLE_SEARCH_PERFORMED = "IS_MULTIPLE_SEARCH_PERFORMED";
            public static final String SEARCH_LOCATION = "SEARCH_LOCATION";
            public static final String SEARCH_STAY_DATES = "SEARCH_STAY_DATES";
            public static final String SEARCH_GUESTS_COUNT = "SEARCH_GUESTS_COUNT";
            public static final String MOBILE_KEY_LEARN_MORE_TUTORIAL_COMPLETED = "MOBILE_KEY_LEARN_MORE_TUTORIAL_COMPLETED";
            public static final String REWARDS_PROGRAM_TUTORIAL_COMPLETED = "MARRIOTT_APP_REWARDS_PROGRAM_TUTORIAL_COMPLETED";
            public static final String ROOM_NUMBER_IS_VISIBLE = PREFS_ARG_PREFIX + "_room_number_visible";
            public static final String FULL_PRICE_TOGGLE_STATE = PREFS_ARG_PREFIX + "FULL_PRICE_TOGGLE_STATE";
        }
    }

    public static class SavedHotelPrefs {
        public static final String NAME = "SavedHotelPrefs";

        public static class Keys {
            public static final String SORTED_SAVED_HOTEL_IDS_JSON = "SORTED_SAVED_HOTEL_IDS_JSON";
        }
    }

    /**
     * The constants used for saving rewards number  
     */
    public class RewardsNumberPrefs {
        public static final String NAME = "RewardsNumberPrefs";

        public class Keys {
            public static final String REWARDS_NUMBER = "REWARDS_NUMBER";
            public static final String EMAIL_OR_REWARDS_NUMBER = "EMAIL_OR_REWARDS_NUMBER";
            public static final String ANIMATE_REWARDS_MEMBER_CARD = "ANIMATE_REWARDS_MEMBER_CARD";
            public static final String ANIMATE_REWARDS_LIFETIME_CARD = "ANIMATE_REWARDS_LIFETIME_CARD";
        }
    }

    /**
     * The constants used for saving rewards number  
     */
    public class BiometricPrefs {
        public static final String NAME = "FingerprintPrefs";

        public class Keys {
            public static final String ENABLE_BIOMETRIC = "ENABLE_FINGERPRINT";
            public static final String BIOMETRIC_REGISTERED = "FINGERPRINT_REGISTERED";
            public static final String ENABLE_KEYGUARD = "ENABLE_KEYGUARD";
            public static final String BIOMETRIC_HARDWARE_AVAILABLE = "FINGERPRINT_HARDWARE_AVAILABLE";
        }
    }

    public static class RecentSearchesPrefs {
        public static final String NAME = "RecentSearchesPrefs";

        public static class Keys {
            public static final String SAVED_RECENT_SEARCH_OBJECT_LIST = "SAVED_RECENT_SEARCH_OBJECT_LIST";
        }
    }

    public static class CrittercismPrefs {
        public static final String NAME = "CrittercismPrefs";

        public static class Keys {
            public static final String UNIQUE_ANALYTICS_ID = PREFS_ARG_PREFIX + "UNIQUE_ANALYTICS_ID";
        }
    }

    public static class ServiceRequestPrefs {
        public static final String NAME = "ServiceRequestPrefs";

        public static class Keys {
            /**
             * Quantities are used to store the version of the trips.service-request that the user
             * has last seen. When the user is on the screen where they can access the list of their
             * service requests, we need to display a symbol that there is some new information for
             * them to see.
             */
            public static final String SERVICE_REQUESTS_OPEN_STATUS_QUANTITY = "SERVICE_REQUESTS_OPEN_STATUS_QUANTITY";
            public static final String SERVICE_REQUESTS_CLOSED_STATUS_QUANTITY = "SERVICE_REQUESTS_CLOSED_STATUS_QUANTITY";
            public static final String SERVICE_REQUESTS_FAILED_STATUS_QUANTITY = "SERVICE_REQUESTS_FAILED_STATUS_QUANTITY";
            public static final String SERVICE_REQUESTS_SHARED_PREFERENCES_TRIPS_LIST = "SERVICE_REQUESTS_SHARED_PREFERENCES_TRIPS_LIST";
            public static final String SERVICE_REQUESTS_END_DATE_EXPIRATION = "SERVICE_REQUESTS_END_DATE_EXPIRATION";
            public static final String SERVICE_REQUESTS_IS_USER_SEEN_ALL_CHAT_MESSAGES = "SERVICE_REQUESTS_IS_USER_SEEN_ALL_CHAT_MESSAGES";
            public static final String SERVICE_REQUESTS_HAS_USER_SENT_CHAT_VIA_PROXIMITY = "SERVICE_REQUESTS_HAS_USER_SENT_CHAT_VIA_PROXIMITY";
        }
    }

    public static class InStayPrefs {
        public static final String NAME = "InStayPrefs";

        public static class Keys {
            /**
             * To keep track of whether we displayed the automatic check-in dialog for a
             * check-in-eligible reservation
             */
            public static final String IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_CONFIRMATION_NUMBER = "IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_CONFIRMATION_NUMBER";
            public static final String IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_START_DATE = "IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_START_DATE";
            public static final String IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_LIST = "IN_STAY_CHECK_IN_ELIGIBLE_RESERVATION_LIST";
        }
    }

    public static class GoogleSmartLockPrefs {
        public static final String NAME = "GoogleSmartLockPrefs";

        public static class Keys {
            public static final String ENABLE_LOGIN = "google_smartlock_enable_login";
        }
    }

    public static class MaintenanceTierManagerSharedPrefs {
        public static final String NAME = "MaintenanceTierManagerSharedPrefs";

        public static class Keys {
            public static final String LOYALTY_OUTAGE_CONSUMER_INFO = PREFS_ARG_PREFIX + "LOYALTY_OUTAGE_CONSUMER_INFO";
        }
    }

    public static class FeatureFlagManagerSharedPrefs {
        public static final String NAME = "FeatureManagerSharedPrefs";

        public static class Keys {
            public static final String ENABLE_LOGIN = "google_smartlock_enable_login";
        }
    }

    public static class FeatureFlagManagerDebugOptionSharedPrefs {
        public static final String NAME = "FeatureManagerDebugOptionSharedPrefs";
    }

    public static class AdobeSharedPrefs {
        public static final String NAME = "AdobeSharedPrefs";

        public static class Keys {
            public static final String KEY_ADOBE_NOTIFICATION_ENABLED = PREFS_ARG_PREFIX + "_notification_enabled";
            public static final String KEY_ADOBE_REGISTRATION_KEY = PREFS_ARG_PREFIX + "_registration_key";
        }
    }

    public static class MobileKeyPrefs {
        public static final String NAME = "MobileKeyPrefs";

        public static class Keys {
            public static final String MOBILE_KEY_DOWNLOADED = PREFS_ARG_PREFIX + "mobile_key_downloaded_";
            public static final String MOBILE_KEY_ISSUED_TIME = PREFS_ARG_PREFIX + "mobile_key_issued_time_";
            public static final String MOBILE_KEY_VENDOR_TYPE = PREFS_ARG_PREFIX + "mobile_key_vendor_type_";
            public static final String MOBILE_KEY_ROOM_NUMBER = PREFS_ARG_PREFIX + "mobile_key_room_number";
            public static final String MOBILE_KEY_ACTIVE_STAY_DOWNLOAD_ATTEMPT = PREFS_ARG_PREFIX + "mobile_key_active_stay_download_attempt_";
            public static final String MOBILE_KEY_ACTIVE_STAY_USED_ATTEMPT = PREFS_ARG_PREFIX + "mobile_key_active_stay_used_attempt_";
            public static final String MOBILE_KEY_IS_DOWNLOAD_ATTEMPTED = PREFS_ARG_PREFIX + "mobile_key_is_download_attempted_";
            public static final String MOBILE_KEY_DISPLAY_FEEDBACK_LINK = PREFS_ARG_PREFIX + "mobile_key_display_feedback_link_";
        }
    }

    public static class LocaleManagerSharedPrefs {
        public static final String NAME = "LocaleManagerSharedPrefs";
    }

}

