package com.marriott.mrt.v10.core.analytics

/**
 * Defines global constants for analytics.
 */
object MarriottAnalyticsConstants {
    // prefixes
    const val MHR = "mhr."
    const val REWARDS = "rewards."
    const val CAMPAIGN = "campaign."
    const val MOBILE = "mobile."

    object Common {
        object Key {
            // global data
            const val LOGIN_STATUS = MHR + "loginStatus"
            const val MEMBER_COUNTRY = MHR + "memberCountry"
            const val MEMBER_STATE = MHR + "memberState"
            const val MARRIOTT_WEBSITES = MHR + "marriottWebsites"
            const val REWARDS_CUSTOMER_ID = MHR + REWARDS + "customerID"
            const val REWARDS_ACCOUNT_NUMBER = MHR + REWARDS + "accountNumber"
            const val REWARDS_MEMBER_LEVEL = MHR + REWARDS + "memberLevel"
            const val PAGE_NAME = MHR + MOBILE + "pageName"
            const val SETTINGS_PREFERENCES = MHR + "settings.preferences"
            const val ACCOUNT_CREATED_DATE = MHR + REWARDS + "accountCreateDate"
            const val ACCOUNT_AGE = MHR + REWARDS + "accountAge"
            const val POINTS_BALANCE = MHR + REWARDS + "bonvoyPointsBalance"

            // optional data
            const val URI = MHR + "uri"
            const val LINK_CLICKS = MHR + "linkClicks"
            const val PRODUCTS = "&&products"
            const val PROD_VIEW = "s.prodView"
            const val TOGGLE_TYPE = MHR + "toggleType"
            const val TOGGLE_INTERACTION = MHR + "toggleInteraction"
            const val ERROR_DETAILS = MHR + "errorDetails"
            const val TOGGLE_FINAL_STATE = MHR + "toggleFinalState"
            const val ADOBE_CAMPAIGN_CAMPAIGN = MHR + CAMPAIGN + "nck"
            const val ADOBE_CAMPAIGN_CUSTOMER = MHR + CAMPAIGN + "ck"
            const val MBOX_MESSAGE_NAME = MHR + "mboxMsgName"
            const val MBOX_MESSAGE_LOAD = MHR + "mboxMsgLoad"
            const val MBOX_MESSAGE_CLICK = MHR + "mboxMsgClick"
            const val DYNAMIC_CONTENT = MHR + "dynamiccontent"
            const val MHR_MOBILE_KEY_USER_TYPE = MHR + "mobilekey.usertype"
            const val WISHLIST_LINK_CLICK = MHR + "link_click"
            const val WISHLIST_MESSAGE = MHR + "wishlist.message"
            const val TOAST_MESSAGE = "toast_message"
            const val GENERAL_SEGMENT = MHR + "generalsegment"
            const val DYNAMIC_LINEUP_NAME = MHR + "dynamiclineupname"
            const val LINK_CLICK = "link_click"
            const val PROPERTY_NAME = "propertyName"
            const val PROPERTY_CODE = "propertyCode"
            const val BRAND_CODE = "brandCode"
            const val STAY_STATUS = "stayStatus"

            //ajo data
            const val IDENTITY_NAMESPACE = "altcustid"
            const val AJO_LANGUAGE = "env_language"
            const val AJO_ALT_ID = "mr_id_alternate"
            const val AJO_AUTH_STATE = "mr_prof_authentication_state"
            const val AJO_PAGE_NAME = "name"
            const val AJO_PAGE_DETAILS = "webPageDetails"
            const val AJO_APP_DATA = "_marriott_intl"
            const val AJO_WEB_KEY = "web"
            const val AJO_EVENT_TYPE_KEY = "eventType"
            const val AJO_EVENT_TYPE_PAGE = "web.webpagedetails.pageViews"
            const val AJO_AUTHENTICATED = "authenticated"
            const val AJO_UNAUTHENTICATED = "un-authenticated"

            const val CONTEXT_DATA_EDGE = "EdgeBridge"
            const val COBRAND_SPOTLIGHT_EXPANSION = MHR + "cobrandspotlightexpansion"

            const val MODAL_VIEW = MHR + "modalView"
            const val MODAL_NAME = MHR + "modalName"
            const val LOCATION_ACCESS = MHR + "locationAccess"
            const val BOOK_WITH_POINTS = MHR + "bookWithPoints"

        }

        object Value {
            const val VAL_0 = "0"
            const val VAL_1 = "1"
            const val LOGIN_STATUS_AUTHENTICATED = "Authenticated"
            const val LOGIN_STATUS_UNAUTHENTICATED = "Unauthenticated"
            const val PLATFORM_ANDROID = "AND"
            const val PROGRAM_MARRIOTT = "MR"
            const val PAGE_NAME_ADOBE_CAMPAIGN = "/default.mi"
            const val PAGE_NAME_SHORTCUT = "Quick Action"
            const val ACTION_API_ERROR = "APIError"
            const val ACTION_BACK_BUTTON_CLICK = "BackButtonClick"
            const val ACTION_CANCEL_CLICK = "CancelClick"
            const val ENABLE = "Enable"
            const val DISABLE = "Disable"
            const val LONG_PRESS_MENU = "Long Press Menu"
            const val PRIMARY_GUEST = "Primary Guest"
            const val SHARED_KEY_GUEST = "Shared Key Guest"
            const val EXPLORE_OUR_BRANDS = "Explore Our Brands"
            const val FLEX_LINEUP_ANALYTIC_DEFAULT = "AndroidDefaultHomeLineup"
            const val PRE_ARRIVAL = "PreArrival"
            const val EDGE_BRIDGE_ENABLE = "EdgeBridgeEnable"
            const val EDGE_BRIDGE_DISABLE = "EdgeBridgeDisable"

            const val TRUE_STRING = "True"
            const val FALSE_STRING = "False"

            /** LOCATION **/
            const val LOC_HEADER = "Header"
            const val LOC_HERO_TOP = "heroTop"
            const val LOC_HERO_BOTTOM = "heroBottom"
            const val LOC_BODY = "Body"
            const val LOC_NAV = "NavBar"
            const val LOC_FOOTER = "Footer"
            const val LOC_3D_TOUCH = "3D Touch"
            const val LOC_TOGGLE = "Toggle"
            const val LOC_MODAL = "Modal"
            const val LOC_SYSTEM_MODAL = "System Modal"
            const val LOC_EXPIRATION_NUDGE = "Points Expiration Nudge"
            const val LOC_SEARCH_HUB = "SearchHub"
            /** LOCATION **/

            /** LINK_DESCRIPTION **/
            const val LINK_DESCRIPTION_BACK_BUTTON = "Back Button"
            const val LINK_DESCRIPTION_CANCEL = "Cancel"
            const val LINK_DESCRIPTION_APPLY = "Apply"
            /** LINK_DESCRIPTION **/

            fun uri(pageName: String, location: String, linkDescription: String): String =
                    "uri=$pageName:loc=$location:linkDescription=$linkDescription"

            fun errorDetailsApi(system: String?, action: String?, num: String?, name: String?): String =
                    "system=$system;" +
                            "action=${if (action.isNullOrEmpty() || action == ACTION_API_ERROR) "APIErrorAction" else action};" +
                            "num=$num;" +
                            "name=$name"

            fun mboxMsg(mboxName: String, msgValue: String, metaTags: String, category: String): String =
                    "mbox=$mboxName; msg=$msgValue; metaTags=$metaTags; category=$category;"

            fun mboxDynamicContent(lane: String, category: String, analyticsName: String, metaTags: String, position: String): String =
                    "$lane,type=$category,msg=$analyticsName,tag=$metaTags,pn=$position"

            fun settingsGlobalEvents(biometricEnabled: String, stayNotificationEnabled: String, offerPromoEnabled: String, userPhoneNumberAvailable: String): String =
                    "Biomet:$biometricEnabled|StayNotif:$stayNotificationEnabled|Promo:$offerPromoEnabled|Phone:$userPhoneNumberAvailable"

        }
    }
}
