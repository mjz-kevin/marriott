package com.marriott.mrt.v10.core.deep_links

/**
 * Defines constants that support deep links for the app.
 *
 * The Marriott deep link schema is:
 * marriott://mobile?fid={screen}&{param}={someValue}
 *
 * The app also supports some http web deep links for things like property details and search results.
 *
 * Documentation for Android and iOS deep links can be found here:
 * https://confluence.marriott.com/display/DBU4/Deep+Link+Requirements#DeepLinkRequirements-MarriottDeepLinks
 */
object DeepLinkConstants {
    const val PREFIX_URL = "https://www.marriott.com"

    /**
     * Constants used for FID values.
     */
    object Screen {
        const val MY_ACCOUNT = "ya"
        const val ROOM_LIST = "rl"
        const val JOIN = "jmr"
        const val HOME_PAGE = "hp"
        const val MY_RESERVATIONS = "yr"
        const val FIND_HOTEL = "fh"
        const val FIND_HOTEL_YOUR_SEARCH = "fh2" //This is used for new your search its not sent by backend TODO remove this with APP-17821
        const val HOTEL_INFO = "hi"
        const val CHECK_IN = "ci"
        const val CHECK_IN_ELIGIBLE = "cie"
        const val CHECK_OUT = "co"
        const val CHAT = "ch"
        const val DINING_DETAILS = "dd"
        const val ROOM_NOTIFICATION = "rrn"
        const val RESERVATION_DETAILS = "rd"
        const val SERVICE_REQUEST = "sq"
        const val SEARCH_RESULT = "sr"

        // For SearchOptionFragment before , now target to home for search hub
        const val SEARCH_OPTIONS = "bop"
        const val SAVED_HOTEL = "sh"
        const val PROMOTIONS = "pr"
        const val MBOP_OFFER = "mbo"
        const val PROMOTION_DETAILS = "prdt"
        const val PROMOTION_REGISTER = "prrg"
        const val RESET_TOKEN = "resettoken"
        const val SHARED_MOBILE_KEY_READY = "skr"
        const val SHARED_MOBILE_KEY_SHOW_ID = "sks"
        const val MOBILE_KEY_SHARE: String = "mks" // This value is used for Share Mobile Key.
        const val WHAT_TO_EXPECT: String = "el"
        const val IN_STAY_SURVEY: String = "iss"
        const val WISH_LIST: String = "wll"
        const val ACCOUNT_ACTIVITY: String = "aa"
        const val TRIP_UPDATES: String = "tu"
        const val GROUPS_RESLINK: String = "reslink"
        const val DEBUG_CREATE_WEBSITE_OVERRIDE: String = "cwo"
        const val COBRAND_WEB_VIEW = "cwv"
        const val EARNING_SUMMARY = "es"
        const val EARN_PAGE = "ep"
        const val REDEEM_PAGE = "rp"

        const val NATIVE_CAMPAIGN_PAGE = "ncp"
        const val WEB = "web"

        /**
         * [fid] values (matched case-insensitively) that are handled by the new deep link flow
         * (e.g. [DeepLinkDispatcher]) instead of navigation-graph deep links. Splash normalization
         * keeps the original URI for these links. Add a fid here in the same change that removes
         * its XML `<deepLink>` entries.
         */
        private val NEW_DEEP_LINK_FLOW_FIDS: Set<String> = setOf(
            WEB,
        )

        fun isNewDeepLinkFlowFid(fid: String?): Boolean =
            fid != null && NEW_DEEP_LINK_FLOW_FIDS.any { it.equals(fid, ignoreCase = true) }

        fun isBooking(fid: String?): Boolean =
                listOf(
                        ROOM_LIST,
                        FIND_HOTEL,
                        FIND_HOTEL_YOUR_SEARCH,
                        HOTEL_INFO,
                        SEARCH_RESULT,
                        SEARCH_OPTIONS,
                        MBOP_OFFER,
                        GROUPS_RESLINK
                ).contains(fid?.lowercase())

        fun isSignIn(fid: String?): Boolean = listOf(JOIN, RESET_TOKEN).contains(fid?.lowercase())

        fun isWishList(fid: String?): Boolean = fid.equals(WISH_LIST)
    }

    /**
     * Constants used for param values.
     */
    object Param {
        const val FUNCTION_ID = "fid" // screen param
        const val ACTION_ID = "actionid"
        const val IATA_ID = "pid"
        const val MARSHA_CODE = "m"
        const val CHECK_IN_DATE = "ci"
        const val CHECK_OUT_DATE = "co"
        const val ROOMS = "rooms"
        const val GUESTS = "guests"
        const val SPECIAL_RATE = "sr"
        const val BRAND = "mb"
        const val STATE_CODE = "st"
        const val COUNTRY_CODE = "cn"
        const val AIRPORT_CODE = "ac"
        const val RESET_TOKEN = "resettoken"
        const val CONFIRMATION_NUMBER = "confirmationno"
        const val NOTIFICATION_TYPE = "notificationtype"
        const val SR_ID = "srid"
        const val SEARCH_RESULT = "sr"
        const val LINK_TYPE = "link_type"
        const val CITY = "ct"
        const val STATE = "st"
        const val COUNTRY = "cn"
        const val SCID = "scid"
        const val WELCOME_MSG_PROGRAM = "PROXWLC"
        const val PROMOTION_ID = "prid"
        const val MBOP_OFFER_ID = "oid"
        const val SOURCE_ID = "sourceid"
        const val CAMPAIGN_KEY = "campaignkey"
        const val CUSTOMER_KEY = "customerkey"
        const val DELIVERY_ID = "deliveryid"
        const val BROAD_LOG_ID = "broadlogid"
        const val TURL = "turl" // This value determines if the push is transactional or marketing.
        const val SHARE_TOKEN = "sharetoken" // Token for a Shared Mobile Key part of notification Flow.
        const val IS_FROM_PUSH = "isfrompush" // This value is added by the push Workers so the app can determine when a screen is loaded from a push
        const val SHARED_KEY_TOKEN = "sharedkeytoken" // Token for a Shared Mobile Key
        const val INTEREST_AND_HOBBIES = "ihp"
        const val FOOD_AND_BEVERAGES = "fbp"
        const val DINING_ID = "di"
        const val BYPASS_INTERRUPTS = "bypassinterrupts"
        const val FLEX_DATES = "flexdates"
        const val CATEGORY_SEARCH = "altsearch"
        const val DEBUG_CREATE_WEB_OVERRIDE_URL = "createWebOverrideUrl"
        const val SURVEY_ID = "surveyid"
        const val ANALYTICS_ACTION_NAME = "analyticsactionname"
        const val RESLINK_EVENT_ID = "id"
        const val RESLINK_EVENT_TYPE = "key"
        const val URL = "url"
        const val TITLE = "title"
    }

    /**
     * Expected values for deep link params.
     */
    object Value {
        const val LINK_TYPE_SHORTCUT = "shortcut"
        const val SCHEME_MARRIOTT = "marriott"
        const val SCHEME_MARRIOTT_CN = "marriottcn"
        const val SCHEME_MARRIOTT_DEBUG = "marriottDebug"
        const val DEEP_LINK_AUTHORITY = "mobile"
        const val SCHEME_MARRIOTT_FULL = "$SCHEME_MARRIOTT://$DEEP_LINK_AUTHORITY"
        const val SCHEME_MARRIOTT_CN_FULL = "$SCHEME_MARRIOTT_CN://$DEEP_LINK_AUTHORITY"
        const val SCHEME_MARRIOTT_DEBUG_FULL = "$SCHEME_MARRIOTT_DEBUG://$DEEP_LINK_AUTHORITY"
        const val SCHEME_HTTP = "http"
        const val SCHEME_HTTPS = "https"
        const val PATH_PREFIX_HOTELS_TRAVEL = "/hotels/travel"
        const val PATH_PREFIX_HOTEL_SEARCH = "/hotel-search"
        const val PATH_HOTEL = "hotels"
        const val PATH_TRAVEL = "travel"
        const val PATH_TRAVEL_SLASH = "travel/"
        const val PATH_PREFIX_RESET_PASSWORD = "/loyalty/myAccount/newPasswordForm.mi"
        const val ADOBE_CAMPAIGN = "adobe"
        const val ADOBE_GRIFFON_PARAM_NAME = "adb_validation_sessionid"
        const val BYPASS_INTERRUPT_YES = "Y"
        const val BYPASS_INTERRUPT_NO = "N"
    }

    object ThirdPartyAppSchemes {
        const val SCHEME_WEIXIN = "weixin"

        // weixin also has deeplink for pay or scanning
        const val SCHEME_WEIXIN_BUSINESS = "$SCHEME_WEIXIN://dl/business/"
    }

    /**
     * Constants associated with the Branch.io implementation.
     */
    object BranchIO {
        /**
         * Will have a value of "TRUE" if the app is launched using a non-branch deep link.
         */
        const val JSON_NAME_NON_BRANCH_LINK = "+non_branch_link"

        /**
         * Will have a value of "TRUE" if the app is launched from clicking a branch deep link.
         */
        const val JSON_NAME_CLICKED_BRANCH_LINK = "+clicked_branch_link"

        /**
         * Will have a value of "TRUE" the first time branch is initialized. This can be used to
         * determine when the app is launched for the first time ever if we want to track something
         * like app installs through delayed branch deep links.
         */
        const val JSON_NAME_IS_FIRST_SESSION = "+is_first_session"

        /**
         * Used to pass Adobe ID to Branch.io to support integration between Adobe and Branch for
         * Marketing.
         */
        const val KEY_MARKETING_CLOUD_ID = "\$marketing_cloud_visitor_id"

        const val KEY_DEEPLINK_PATH = "\$deeplink_path"

        /**
         * Optional Intent extra that the Branch SDK checks for to determine if it should
         * re-initialize itself if it has already been initialized during this app session. This is
         * useful if the app needs to handle a new branch deep link while the app is already open.
         * For example, if the user clicks on a push notification with a branch deep link while the
         * app is in the foreground.
         */
        const val KEY_FORCE_NEW_SESSION = "branch_force_new_session"

        /**
         * This key is used to send user's alternate customer id to Branch
         */
        const val KEY_ALTERNATE_CUSTOMER_ID = "alt_cust_id"
    }
}
