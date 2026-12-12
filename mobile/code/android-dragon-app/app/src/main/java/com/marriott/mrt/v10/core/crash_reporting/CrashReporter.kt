package com.marriott.mrt.v10.core.crash_reporting

import androidx.annotation.VisibleForTesting
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.round
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.endTransactionTimerProperty
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.logInfo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.startTrace
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.startTransaction
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.startTransactionTimerProperty
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.Companion.stopTrace
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_CODE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_DESCRIPTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_HTTP_STATUS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ERROR_SYSTEM
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_MESSAGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CANCELLED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_COMPLETED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import io.embrace.android.embracesdk.Embrace
import io.embrace.android.embracesdk.Severity
import io.embrace.android.embracesdk.spans.EmbraceSpan
import io.embrace.android.embracesdk.spans.ErrorCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

/**
 * Wrapper for the Crash analytics library.
 */
class CrashReporter {

    /**
     * Constants used for crash reporting. Define things like Transaction/Moment names,
     * Property keys, etc. here. Constants that are associated with each other (like Properties
     * that belong to a Moment) can be grouped under one object similar to [LaunchScreen].
     */
    object CrashReporterConstants {
        // transaction end event constants
        const val TRANSACTION_CANCELLED = "Cancelled"
        const val TRANSACTION_FAILED = "Failed"
        const val TRANSACTION_COMPLETED = "Completed"
        const val PROPERTY_STATUS_CODE = "StatusCode"
        const val PROPERTY_ERROR_MESSAGE = "ErrorMessage"

        const val PROPERTY_TIMER_USER_INFO = "UserInfo"
        const val PROPERTY_TIMER_USER_REWARDS = "UserRewards"
        const val PROPERTY_TIMER_PROGRAM_PARTNER = "ProgramPartner"
        const val PROPERTY_TIMER_OFFER_INFO = "OfferInfo"
        const val PROPERTY_TIMER_PHOTOS_INFO = "PhotosInfo"
        const val PROPERTY_TIMER_PROPERTY_INFO = "PropertyInfo"
        const val PROPERTY_TIMER_PROPERTY_MESSAGES = "PropertyMessages"
        const val PROPERTY_TIMER_COBRAND_CONTENT = "CoBrandContent"

        const val TIMER_SCREEN_LOAD = "Screen Full Load Time"
        const val PROPERTY_TIMER_PRIMARY_CONTENT_LOAD = "Primary Content Load Time"

        const val ERROR_DESCRIPTION = "errorDescription"
        const val ERROR_MESSAGE = "errorMessage"
        const val ERROR_CODE = "errorCode"
        const val ERROR_HTTP_STATUS = "httpStatus"
        const val ERROR_SYSTEM = "system"

        object LaunchScreen {
            const val TRANSACTION = "Launch Screen"
            const val PROPERTY_TIMER_KILL_SWITCH_CHECK = "KillSwitchCheck"
            const val PROPERTY_TIMER_BRANCH_IO_INIT = "BranchIOInit"
            const val PROPERTY_TIMER_DEEP_LINK_HANDLING = "DeepLinkHandling"
            const val APP_CONFIG = "AppConfig"
        }

        object JoinScreen {
            const val TRANSACTION = "Join Screen"
            const val PROPERTY_TIMER_JOIN_FETCH_DIALING_COUNTRY_CODES = "FetchCountryCodes"
            const val PROPERTY_TIMER_JOIN_SORTED_COUNTRY_LIST = "SortedCountryList"
            const val PROPERTY_TIMER_JOIN_NAME_TRANSLATION = "NameTranslation"
            const val PROPERTY_TIMER_ENROLL_CUSTOMER = "EnrollCustomer"
            const val PROPERTY_TIMER_OTP_PHONE_ENROLLMENT = "PhoneNumberEnrollmentOTP"
            const val PROPERTY_TIMER_SIGN_IN_POST_JOIN = "SignInPostJoin"
        }

        object LoginScreen {
            const val TRANSACTION = "Login Screen"

            //EAA Flow
            const val PROPERTY_TIMER_EAA_SIGN_IN = "EAASignIn"
        }

        object MFAOptInScreen {
            const val TRANSACTION = "MFAOptIn Screen"
            const val PROPERTY_TIMER_PING_FED_ASSESS_CUSTOMER_RISK_INFO =
                    "PingFedAssessCustRiskInfo"
            const val PROPERTY_TIMER_UPDATE_MOBILE_NUM = "MFAUpdateMobileNumber"
        }

        object OTPScreen {
            const val TRANSACTION = "OTP Screen"
            const val PROPERTY_TIMER_OTP_CHALLENGE = "OTPChallenge"
            const val PROPERTY_TIMER_OTP_VERIFY = "OTPVerify"
            const val PROPERTY_TIMER_OTP_CUST_AUTH_UPDATE = "CustAuthUpdate"
            const val TRANSACTION_FAILED_VERIFY_OTP = "OTPVerification Failed"
        }

        object Hvmb {
            const val HVMB_SEAMLESS_AUTH = "HVMB Seamless Auth"
            const val SUCCESS = ""
            const val ERROR = "getRedirectUri error"
            const val SESSION_ERROR = "getSession error"
        }

        object LaunchAdsScreen {
            const val TRANSACTION = "Launch Ads Screen"
        }

        object HomeScreen {
            const val TRANSACTION = "Home Screen"
            const val PROPERTY_TIMER_DEM_CONTENT = "DEMContent"
            const val PROPERTY_TIMER_CATEGORY_SEARCH_QUERY = "CategorySearchPropertiesQuery"
        }

        object AccountScreen {
            const val TRANSACTION = "Account Screen"
            const val PROPERTY_TIMER_DEM_ARC_CONTENT = "DEMArcContent"
            const val PROPERTY_TIMER_DEM_PROMOTION_CONTENT = "DEMPromotionContent"
            const val PROPERTY_TIMER_PROMOTION_CONTENT = "PromotionContent"
            const val PROPERTY_TIMER_QRCODE_CONTENT = "QRCodeContent"
        }

        object AccountHub {
            const val TRANSACTION = "Account Hub"
            const val PROPERTY_TIMER_DEM_ARC_CONTENT = "DEMArcContent"
            const val PROPERTY_TIMER_PROMOTION_CONTENT = "PromotionContent"
            const val PROPERTY_TIMER_QRCODE_CONTENT = "QRCodeContent"
        }

        object NativeCampaignScreen {
            const val TRANSACTION = "NCP Screen"
            const val PROPERTY_TIMER_DEM_CONTENT = "DEMContent"
            const val PROPERTY_TIMER_CATEGORY_SEARCH_QUERY = "CategorySearchPropertiesQuery"
        }

        object InspirationScreen {
            const val TRANSACTION = "INSPIRATION Screen"
        }

        object DiscoverBrandScreen {
            const val TRANSACTION = "Discover Brand Screen"
        }

        object MemberCardScreen {
            const val TRANSACTION = "MemberCard Screen"
        }

        object SearchResultsScreen {
            const val TRANSACTION = "Search Results Screen"
        }

        object SearchResultsScreenTimer {
            const val TRANSACTION_FULL_SEARCH_TIMER = "Search Results Timers"
            const val PROPERTY_TIMER_LAR_TIMER = "LAR Backend Load Time"
        }

        object HotelDetailsScreen {
            const val TRANSACTION = "Hotel Details Screen"
            const val TRANSACTION_LOADING = "Hotel Details Loading"
            const val PROPERTY_TIMER_OFFER_DETAILS_CONTENT = "Offers"
            const val PROPERTY_TIMER_AMENITIES_CONTENT = "Amenities & Explore"
            const val PROPERTY_TIMER_MESSAGE_CONTENT = "Messages"
            const val PROPERTY_TIMER_RATE_CONTENT = "Rate"
            const val PROPERTY_TIMER_HOUSE_KEEPING = "HouseKeepingInfo"
        }

        object FlexCalendarScreen {
            const val TRANSACTION = "Flex Calendar Screen"
        }

        object RateListScreen {
            const val TRANSACTION = "Rate List Screen"
        }

        object RoomListScreen {
            const val TRANSACTION = "Room List Screen"
            const val TRANSACTION_LOADING = "Room List Loading"
            const val TRANSACTION_ROOM_LIST_FAILURE = "FAILURE: Room List Request"
            const val TRANSACTION_ROOM_LIST_PROPERTY_INFO_FAILURE = "FAILURE: Get Property Info"
            const val PRODUCTS_LOAD_TIME = "Products Load Time"
        }

        object ReviewResScreen {
            const val TRANSACTION = "Review Reservation Screen"
            const val PROPERTY_TIMER_PRICING_SUMMARY =
                    "updateBalancesPricingSummaryAndRoomPreferences"
            const val PROPERTY_TIMER_CONSENTS_CONTENT = "ConsentsContent"
            const val PROPERTY_TIMER_GUESTS_INFO_CONTENT = "GuestInfoContent"
            const val PROPERTY_TIMER_STAY_INFO_CONTENT = "StayInfoContent"
            const val PROPERTY_TIMER_PAYMENT_INFO_CONTENT = "PaymentInfoContent"
            const val PROPERTY_TIMER_REWARDS_INFO_CONTENT = "RewardsInfoContent"
            const val PROPERTY_TIMER_ROOM_PREFERENCE_CONTENT = "RoomPreferenceContent"
        }

        object ReviewResScreenTimer {
            const val TRANSACTION_REVIEW_RES_TIMER = "Review Reservation Timers"
            const val PROPERTY_TIMER_GET_CART = "GetCart"
            const val PROPERTY_TIMER_PRODUCT_DETAILS = "ProductDetails"
            const val PROPERTY_TIMER_PAYMENTS = "UserPayments"
        }

        object BookingReservation {
            const val TRANSACTION_BOOKING = "BookingReservation"
            const val BOOKING_RESERVATION_API_TIMER = "Book Reservation API Timer"
        }

        object RoomUpgrade {
            const val TRANSACTION_FETCH = "Fetch Room Upgrade"
            const val TIMER_GET_ROOM_UPGRADES_API = "Get Room Upgrades API Timer"

            const val TRANSACTION_MODIFY = "Room Upgrade - Modify Booking"
            const val TIMER_GET_PRODUCT_DETAILS_API = "Get Product Details API Timer"
        }

        object FetchWishlistScreen {
            const val TRANSACTION = "Fetch Wishlist Screen"
            const val PROPERTY_FETCH_WISHLIST = "FetchWishlist"
        }

        object UpdateWishlistScreen {
            const val TRANSACTION = "Update Wishlist Screen"
            const val PROPERTY_UPDATE_WISHLIST = "UpdateWishlist"
        }

        object ChatScreen {
            const val TRANSACTION = "Chat Screen"
            const val PROPERTY_TIMER_CHAT_CREATE = "CreateChat"
        }

        object SNARequestScreen {
            const val TRANSACTION = "SNA Request Screen"
            const val PROPERTY_TIMER_SNA_REQUEST = "SNARequest"
        }

        object CheckOutScreen {
            const val TRANSACTION = "Check Out Screen"
            const val PROPERTY_TIMER_CHECK_OUT_REQUEST = "CheckOutRequest"
            const val PROPERTY_TIMER_TRIPS_CONTENT = "TripsContent"
            const val PROPERTY_TIMER_TRIP_DETAILS_CONTENT = "TripDetailsContent"
            const val PROPERTY_TIMER_PROPERTY_INFO_CONTENT = "PropertyInfoContent"
            const val PROPERTY_TIMER_CHECK_OUT_CONTENT = "CheckOutContent"
        }

        object EAA {
            const val KEY_PROPERTY = "EAA"
            const val VAL_ON = "on"
            const val VAL_OFF = "off"
            const val VAL_NONE = "none-on"
        }

        object FindReservationScreen {
            const val TRANSACTION = "Find Reservation Screen"
            const val PROPERTY_TIMER_EXISTING_RESERVATION_CONTENT = "ExistingReservationContent"
            const val PROPERTY_TIMER_GLOBAL_RESERVATION_SUPPORT_NUMBER_CONTENT =
                    "GlobalReservationSupportNumberContent"
        }

        object HighRiskTransaction {
            const val TRANSACTION = "High Risk Transaction"
            const val PROPERTY_TIMER_ELEVATED_TOKEN_PROMPT = "ElevatedTokenPrompt"
            const val PROPERTY_TIMER_RETRY_CALL = "RetryCall"
        }

        object EditMemberProfileScreen {
            const val TRANSACTION = "Edit Member Profile Screen"
        }

        object ChangePasswordScreen {
            const val TRANSACTION = "Change Password Screen"
        }

        object GuestExperienceScreen {
            const val TRANSACTION = "Guest Exp Screen"
            const val PROPERTY_TIMER_TRIP_DETAILS_REFRESH = "Trip Details Refresh"
            const val PROPERTY_TIMER_NUA_STATUS = "Get NUA Status"
            const val PROPERTY_TIMER_GET_USER_REWARDS = "Get User Rewards"
            const val PROPERTY_TIMER_MOBILE_KEY_TC = "Mobile Key T&C Accept"
            const val PROPERTY_TIMER_SHARED_DATA_MAIN = "Main VM Load Shared Data"

            const val TRACE_PARENT = "Guest Exp Trace"
            private const val STAY_INFO_TRANSACTION = "Stay Info"
            private const val DINING_ACTIVITIES_TRANSACTION = "Dining and Activities"
            private const val TRAVEL_INFO_TRANSACTION = "Travel Info"

            object StayInfoTrace {
                const val CHILD_TRACE_LOAD_SHARED_DATA = "$STAY_INFO_TRANSACTION - Load Shared Data"
                const val CHILD_TRACE_LOAD_DEM_MAX_DATA =
                        "$STAY_INFO_TRANSACTION - Load DEM Max Data"
                const val CHILD_TRACE_BUILD_ITEMS = "$STAY_INFO_TRANSACTION - Build Items"
                const val CHILD_TRACE_BUILD_MAX_ITEMS = "$STAY_INFO_TRANSACTION - Build Max Item"
            }

            object DiningActivitiesTrace {
                const val CHILD_TRACE_LOAD_SHARED_DATA =
                        "$DINING_ACTIVITIES_TRANSACTION - Load Shared Data"
                const val CHILD_TRACE_LOAD_PROPERTY_DATA =
                        "$DINING_ACTIVITIES_TRANSACTION - Load Property Data"
                const val CHILD_TRACE_BUILD_ITEMS = "$DINING_ACTIVITIES_TRANSACTION - Build Items"
            }

            object TravelInfoTrace {
                const val CHILD_TRACE_LOAD_SHARED_DATA =
                        "$TRAVEL_INFO_TRANSACTION - Load Shared Data"
                const val CHILD_TRACE_LOAD_PROPERTY_DATA =
                        "$TRAVEL_INFO_TRANSACTION - Load Property Data"
                const val CHILD_TRACE_LOAD_ROOM_UPGRADE_DATA =
                        "$TRAVEL_INFO_TRANSACTION - Load Room Upgrade Data"
                const val CHILD_TRACE_BUILD_ITEMS = "$TRAVEL_INFO_TRANSACTION - Build Items"
            }
        }

        object RoomUpgradeScreen {
            const val TRANSACTION = "Room Upgrade Screen"
            const val PROPERTY_TIMER_BUILD_ITEMS = "Build Items"
            const val PROPERTY_TIMER_LOAD_ROOM_UPGRADE_DATA = "Load Room Upgrade Data"
            const val PROPERTY_TIMER_LOAD_CURRENT_ROOM_DATA = "Load Current Room Data"
            const val PROPERTY_TIMER_LOAD_PROPERTY_DATA = "Load Property Data"
        }

        object ReservationDetailsScreen {
            const val TRANSACTION = "Reservation Details Screen"
            const val PROPERTY_TIMER_LOAD_TRIPS_DATA = "Load Trips Data"
            const val PROPERTY_TIMER_LOAD_TRIP_DETAILS_DATA = "Load Trip Details Data"
            const val PROPERTY_TIMER_LOAD_CUSTOMER_PAYMENT_DATA =
                    "Load Customer Payment Methods Data"
            const val PROPERTY_TIMER_LOAD_PROPERTY_DATA = "Load Property Data"
            const val PROPERTY_TIMER_LOAD_NUA_STATUS_DATA = "Load NUA Status Data"
            const val PROPERTY_TIMER_LOAD_ROOM_UPGRADE_DATA = "Load Room Upgrade Data"
            const val PROPERTY_TIMER_USER_INFO_DATA = "Load User Info Data"
            const val PROPERTY_TIMER_USER_REWARDS_INFO_DATA = "Load User Rewards Data"
            const val PROPERTY_TIMER_PROMOTIONS_DATA = "Load Promotions Data"
            const val TRANSACTION_ADD_ORDER_TO_PROFILE = "Reservation Details Add To Profile"
            const val TRANSACTION_CANCEL_FLOW = "Reservation Details Cancel Reservation"
        }

        object Akamai {
            const val KEY_PROPERTY = "Akamai"
            const val TRACE_AKAMAI_BMP_INIT = "AkamaiBMPInit"
            const val TRACE_AKAMAI_BMP_AWAIT = "AkamaiBMPAwait"
            const val KEY_LOG_PROPERTY_RESPONSE_CODE = "ResponseCode"
            const val KEY_LOG_PROPERTY_ENDPOINT = "Endpoint"
            const val KEY_LOG_PROPERTY_HEADER_BYTES = "HeaderBytes"
            const val ON = "On"
            const val OFF = "Off"
        }

        const val TRANSACTION_REFRESH_AUTHENTICATION_TOKEN = "Refresh Authentication Token"
        const val PROPERTY_TIMER_REFRESH_AUTHENTICATION_TOKEN = "RefreshAuthToken"
        const val TRANSACTION_CHECKOUT = "Check-Out"
        const val TRANSACTION_CHECKIN = "Check-In"
        const val TRANSACTION_CHAT_INIT = "Salesforce chat initial fetch"
        const val TRANSACTION_CHAT_POST_MESSAGE = "Salesforce chat post message"
        const val TRANSACTION_MBOX_LOADING = "MBox Loading"
        const val PROPERTY_MESSAGE = "Message"
        const val TRANSACTION_HOTEL_DETAILS = "Hotel Details"
        const val FLEX_CALENDAR = "Flex Calendar"
        const val SNACK_BAR_LABEL = "Snack Bar message : "

        // Mobile Key - Registration Views
        const val TRANSACTION_MOBILE_KEY_IN_STAY_REGISTRATION = "Mobile Key Registration - In Stay"
        const val TRANSACTION_MOBILE_KEY_CHECK_IN_REGISTRATION =
                "Mobile Key Registration - Check In"
        const val TRANSACTION_MOBILE_KEY_SHARED_KEY_REGISTRATION =
                "Mobile Key Registration - Shared Key"
        const val TRANSACTION_MOBILE_KEY_UNKNOWN_VIEW_REGISTRATION =
                "Mobile Key Registration - Unknown"
        const val TRANSACTION_MOBILE_KEY_REGISTRATION_FAILED = "Mobile Key Registration - Failed"

        // Mobile Key - Actions
        const val TRANSACTION_MOBILE_KEY_REGISTRATION = "Mobile Key - Registration"
        const val TRANSACTION_MOBILE_KEY_DOWNLOAD = "Mobile Key - Download"
        const val TRANSACTION_MOBILE_KEY_UNLOCK_DOOR = "Mobile Key - Unlock"
        const val TRANSACTION_MOBILE_KEY_PROVISION = "Mobile Key - Provision"
        const val TRANSACTION_MOBILE_KEY_BIND = "Mobile Key - Bind"
        const val TRANSACTION_MOBILE_KEY_BIND_FAILED = "Mobile Key - Bind Failed"

        // Shared Mobile Key - Sender
        const val TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY = "Shared Key Sender - Create Key"
        const val TRANSACTION_SHARED_KEY_SENDER_APPROVE = "Shared Key Sender - Approve Key"
        const val TRANSACTION_SHARED_KEY_SENDER_DENY = "Shared Key Sender - Deny Key"
        const val TRANSACTION_SHARED_KEY_SENDER_REMOVE = "Shared Key Sender - Remove Key"
        const val TRANSACTION_SHARED_KEY_SENDER_ACCESS_DEEPLINK =
                "Shared Key Sender - Access Deeplink"

        // Shared Mobile Key - Recipient
        const val TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT = "Shared Key Recipient - Accept Key"

        // Check-in MFA Opt-in
        const val TRANSACTION_CHECK_IN_MFA = "MFA - Check In"
        const val TRANSACTION_FAILED_SEND_OTP = "Failed Sending OTP"
        const val TRANSACTION_FAILED_UPDATE_AUTH_PREF = "Failed Updating Auth Pref"
        const val CHECK_IN_MFA_SKIPPED = "skipped"

        // Navigation
        const val RLM = "Room List Screen"
        const val HOTEL_DETAILS = TRANSACTION_HOTEL_DETAILS
        const val CALENDAR_EDIT = "Dates Edit Screen"
        const val GALLERY = "Photo Gallery"
        const val HOTEL_DIRECTION = "Hotel Directions"
        const val REVIEWS = "Hotel Reviews"
        const val AMENITIES = "Amenities"
        const val WHAT_TO_EXPECT = "What To Expect"
        const val TRANSIT = "Transit"
        const val ACCESSIBILITY = "Accessibility"
        const val ATTRACTIONS = "Attractions"
        const val DINING = "Dining"
        const val SPA = "Spa"
        const val FITNESS = "Fitness"
        const val HOUSEKEEPING = "Housekeeping"
        const val OFFER_DETAILS = "Offer Details"
        const val DIALER = "Dialer"
        const val CALENDAR = "Calendar"
        const val WEB_VIEW = "Web View"
        const val SHARE = "Share View"
        const val RES_CONFIRMATION = "Reservation Confirmation"
        const val SEARCH_RESULTS_FILTERS = "Search Results Filters"
        const val SEARCH_RESULTS_SORT = "Search Location"
        const val SEARCH_OPTIONS = "Search Options"
        const val FNA_INFO = "Free Night Awards Info"
        const val ROOMS_AND_GUEST = "Rooms And Guests"
        const val YOUR_SEARCH = "Your Search"

        // Wishlist
        const val WISHLIST_OCCUPANCY_EVENT = "Wishlist Metrics"
        const val WISHLIST_FREQ_X_Y = "WL-Freq-x_y"
        const val WISHLIST_MAX_PROPS = "WL-Max-Props"

        // Ambassador Elite Settings
        const val AMBASSADOR_ELITE_PREFERENCE_SERVICE_LOOKUP_EVENT =
                "Ambassador Service Preference Lookup Failed"
        const val AMBASSADOR_ELITE_PREFERENCE_EXPERIENCE_LOOKUP_EVENT =
                "Ambassador Experience Lookup Failed"
        const val AMBASSADOR_ELITE_PREFERENCE_CUSTOMER_PREFERENCE_EXPERIENCE_LOOKUP_EVENT =
                "Ambassador Customer Preference Experience Lookup Failed"
        const val AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_KEY = "Error Message"
        const val AMBASSADOR_ELITE_PREFERENCE_LOOKUP_ERROR_PROPERTY_DEFAULT_VALUE =
                "error encountered with no message"

        // UXL Prefill
        const val AMEX_FETCH_LOG_MESSAGE = "Fetch Amex Prefill URL"
        const val AMEX_ERROR_LOG_MESSAGE = "Amex Prefill Error"
        const val CHASE_FETCH_LOG_MESSAGE = "Fetch Chase Prefill URL"
        const val CHASE_ERROR_LOG_MESSAGE = "Chase Prefill Error"
        const val MISSING_SPID_LOG_TITLE = "Missing Offer SPID"
        const val MISSING_SPID_LOG_MESSAGE = "Unable to request Chase Prefill Url"
        const val SPID = "spid"
    }

    companion object {
        private val TAG by lazy { CrashReporter::class.java.simpleName }

        private const val KEY_LANGUAGE = "language"

        /**
         * Embrace only allows up to 10 properties maximum to be logged in any single
         * logInfo() or startTransaction() or endTransaction() call.
         *
         * Please see [PropertyUtils.MAX_PROPERTY_SIZE] within the Embrace SDK for more info.
         */
        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val MAX_NUMBER_PROPERTIES_LOGGABLE = 10

        /** Embrace EndEvent Options KEY for generating nested moments for the same Moment.
         * This key tells whether the Transaction is Success or Failure
         */
        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val PROPERTY_END_REASON = "EndReason"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val PROPERTY_IS_CHINA = "IsChina"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val PROPERTY_LANGUAGE_CODE = "LanguageCode"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        var embrace: Embrace? = null
        private val crashReporterTransactionsSet: HashSet<String> = HashSet()
        private val transactionTimersInProgress: MutableMap<String, MutableMap<String, Long>> =
                mutableMapOf()
        private val transactionTimersCompleted: MutableMap<String, MutableMap<String, String>> =
                mutableMapOf()
        private val startedTraces = mutableMapOf<String, EmbraceSpan>()

        /**
         * Initialize the Embrace configuration.
         */
        fun initialize() {
            embrace = Embrace.getInstance()
            if (embrace?.isStarted != true) {
                embrace?.start(MainApplication.getInstance())
            }
            setCrashReporterUser()
            setCrashReporterSession()
        }

        private fun setCrashReporterUser() {
            embrace?.setUserIdentifier(DeviceUtils.Application.getGeneratedDeviceId())
        }

        private fun setCrashReporterSession() {
            val language =
                    "${LocaleUtils.getDeviceLanguage()}-${LocaleUtils.getCurrentLocaleCountry()}"
            embrace?.addSessionProperty(KEY_LANGUAGE, language, false)
        }

        fun addSessionProperty(
                key: String,
                value: String,
                isPermanent: Boolean = false,
                replace: Boolean = true
        ) {
            //Only proceed if Embrace is initialized
            if (!isEmbraceInitialized()) {
                return
            }
            if (replace) {
                // if we want to replace an existing session property, try to remove it before adding
                // otherwise Embrace won't accept the new value
                removeSessionProperty(key)
            }
            embrace?.addSessionProperty(key, value, isPermanent)
        }

        fun removeSessionProperty(key: String) {
            if (isEmbraceInitialized()) {
                embrace?.removeSessionProperty(key)
            }
        }

        /**
         * Starts a new Embrace Moment.
         *
         * @param tag           The identifier for this type of Moment.
         *
         * @param properties    Map of filterable properties to track alongside this Moment.
         *                      Data here will be tracked in Embrace as a 1-to-1 with the Moment.
         *                      Should be used for data that will NOT change throughout the Moment.
         *                      (ex. the selected location on the booking search calendar screen)
         *                      If the number of properties exceeds [MAX_NUMBER_PROPERTIES_LOGGABLE]
         *                      then this function will call logInfo() for each chunk of properties
         *                      until all of them have been submitted accordingly.
         *
         * @param shouldRestart How to handle when this [startTransaction] is invoked and there is
         *                      already an ongoing transaction with the same tag.
         *                      When TRUE it will cancel the existing transaction and start a new one.
         *                      When FALSE nothing will happen, the existing transaction will continue unaffected.
         */
        fun startTransaction(
                tag: String,
                properties: Map<String, Any>? = null,
                shouldRestart: Boolean = true,
        ) {
            if (tag.isNotEmpty() && (
                        !crashReporterTransactionsSet.contains(
                                tag
                        ) || shouldRestart
                        )
            ) {
                TLogger.d(TAG, "Starting transaction '$tag'")
                val chunks = properties?.toList()?.chunked(MAX_NUMBER_PROPERTIES_LOGGABLE).orEmpty()

                crashReporterTransactionsSet.add(tag)

                startTrace(
                    traceName = tag,
                    parentTraceName = null,
                    attributes = properties,
                )

                // logInfo() for the 10+ properties
                logInfoChunks(tag, chunks)
            }
        }

        /**
         * Finishes the Embrace moment with [tag] and [endReason].
         *
         * @param tag           The identifier for this type of Moment.
         *
         * @param endReason     The high level summary for what happened during the Moment.
         *                      (ex. navigation destination)
         *
         * @param properties    Map of filterable properties to track alongside this Moment.
         *                      Data here will be tracked in Embrace as a 1-to-1 with the Moment.
         *                      Should be used for data that is determined at the end of the Moment.
         *                      If the number of properties exceeds [MAX_NUMBER_PROPERTIES_LOGGABLE]
         *                      then this function will call logInfo() for each chunk of properties
         *                      until all of them have been submitted accordingly.
         */
        fun endTransaction(
                tag: String,
                endReason: String? = null,
                properties: Map<String, Any>? = null
        ) {
            if (tag.isNotEmpty() && crashReporterTransactionsSet.contains(tag)) {
                TLogger.d(TAG, "Ending transaction '$tag'")
                val props: MutableMap<String, Any> = properties?.toMutableMap() ?: HashMap()
                props.addGlobalTransactionProperties(tag, endReason ?: TRANSACTION_COMPLETED)

                // logInfo() for the 10+ properties
                val chunks = props.toList().chunked(MAX_NUMBER_PROPERTIES_LOGGABLE)
                logInfoChunks(tag, chunks)

                crashReporterTransactionsSet.remove(tag)

                // if this transaction was tracked with a trace too, stop it
                addTraceAttribute(
                        traceName = tag,
                        attributeKey = PROPERTY_END_REASON,
                        attributeValue = endReason ?: TRANSACTION_COMPLETED
                )
                stopTrace(
                        traceName = tag,
                        errorCode = mapToErrorCode(endReason ?: TRANSACTION_COMPLETED),
                        properties = properties,
                )
            }
        }

        /**
         * Finishes the Embrace moment with [tag].
         * Should be used to finish transactions that can be considered Abandoned.
         * ex. User navigates back from ReviewReservation and does NOT proceed with booking reservation.
         *
         * @param tag           The identifier for this type of Moment.
         *
         * @param properties    Map of filterable properties to track alongside this Moment.
         *                      Data here will be tracked in Embrace as a 1-to-1 with the Moment.
         *                      Should be used for data that is determined at the end of the Moment.
         *                      If the number of properties exceeds [MAX_NUMBER_PROPERTIES_LOGGABLE]
         *                      then this function will call logInfo() for each chunk of properties
         *                      until all of them have been submitted accordingly.
         */
        fun cancelledTransaction(tag: String, properties: Map<String, Any>? = null) {
            endTransaction(tag, TRANSACTION_CANCELLED, properties)
        }

        /**
         * Finishes the Embrace moment with [tag] and [reason].
         *
         * @param tag           The identifier for this type of Moment.
         *
         * @param reason        The high level summary for what happened during the Moment.
         *                      (ex. which API failed preventing the user from proceeding through the flow)
         *
         * @param properties    Map of up to 10 filterable properties to track alongside this Moment.
         *                      Data here will be tracked in Embrace as a 1-to-1 with the Moment.
         *                      Should be used for data that is determined at the end of the Moment.
         *                      Note that there is a limit of MAX_NUMBER_PROPERTIES_LOGGABLE that can be
         *                      associated with a transaction. If there are more properties being passed in
         *                      then those will be logged separately via logInfo() -- note those will
         *                      lose the capability to be filtered in the Embrace moment dashboard.
         */
        fun failTransaction(
                tag: String,
                reason: String? = null,
                properties: Map<String, Any>? = null
        ) {
            endTransaction(tag, reason ?: TRANSACTION_FAILED, properties)
        }

        /**
         * Start a timer for some action within a Moment/Transaction for the specific [transactionTag].
         * Call [endTransactionTimerProperty] when the action being timed is done to record the time
         * as a property that will belong with the finished Moment/Transaction.
         *
         * @param transactionTag The Moment/Transaction this timed action is associated with
         * @param timePropertyKey The Property this timed action is associated with. This is how the
         * time value will appear in Embrace.
         * @param breadcrumbMessage Option breadcrumb message to leave as the timed action is
         * started. This will default to 'Start [timePropertyKey], but can be customized or set to
         * null if no Breadcrumb should be left.
         */
        fun startTransactionTimerProperty(
                transactionTag: String,
                timePropertyKey: String,
                breadcrumbMessage: String? = "Start $timePropertyKey",
                trackWithTrace: Boolean = false
        ) {
            if (crashReporterTransactionsSet.contains(transactionTag)) {
                val inProgressMap =
                        transactionTimersInProgress.getOrDefault(transactionTag, mutableMapOf())
                inProgressMap[timePropertyKey] = DeviceUtils.Application.currentSystemTimeInMillis()
                transactionTimersInProgress[transactionTag] = inProgressMap
                TLogger.d(TAG, "Starting timer property '$timePropertyKey' for '$transactionTag'")

                if (breadcrumbMessage != null) {
                    embrace?.addBreadcrumb(breadcrumbMessage)
                }

                if (trackWithTrace) {
                    startTrace(timePropertyKey, transactionTag)
                }
            } else {
                TLogger.d(
                        TAG,
                        "$transactionTag is not in TransactionSet. Make Sure StartTransaction is called before StartTimerProperty"
                )
            }
        }

        /**
         * Finish a timer property started earlier using [startTransactionTimerProperty]. This will
         * calculate the elapsed time and add it as a property to the Moment/Transaction with the
         * specified [transactionTag].
         *
         * @param transactionTag The Moment/Transaction this timed action is associated with
         * @param timePropertyKey The Property this timed action is associated with. This is how the
         * time value will appear in Embrace.
         * @param breadcrumbMessage Option breadcrumb message to leave as the timed action is
         * completed. This will default to 'End [timePropertyKey], but can be customized or set to
         * null if no Breadcrumb should be left.
         */
        fun endTransactionTimerProperty(
                transactionTag: String,
                timePropertyKey: String,
                breadcrumbMessage: String? = "End $timePropertyKey"
        ) {
            if (crashReporterTransactionsSet.contains(transactionTag)) {
                transactionTimersInProgress[transactionTag]?.remove(timePropertyKey)
                        ?.let { startTime ->
                            val completedMap = transactionTimersCompleted.getOrDefault(
                                    transactionTag, mutableMapOf()
                            )
                            val formattedTime =
                                    timerSecondsFormatter(
                                            DeviceUtils.Application.currentSystemTimeInMillis() - startTime
                                    )
                            completedMap[timePropertyKey] = formattedTime
                            transactionTimersCompleted[transactionTag] = completedMap
                            TLogger.d(
                                    TAG,
                                    "Ending timer property '$timePropertyKey' for '$transactionTag' ($formattedTime)"
                            )
                        } ?: run {
                    TLogger.d(
                            TAG,
                            "Timer property '$timePropertyKey' for '$transactionTag' was never started"
                    )
                }

                if (breadcrumbMessage != null) {
                    embrace?.addBreadcrumb(breadcrumbMessage)
                }

                // if this transaction was tracked with a trace too, stop it
                stopTrace(timePropertyKey, transactionTag)
            } else {
                TLogger.d(
                        TAG,
                        "$transactionTag is not in TransactionSet. Make Sure StartTransaction is called before EndTimerProperty"
                )
            }
        }

        /**
         * @param details max character limit of ~200
         */
        fun leaveBreadCrumb(currentClass: Class<*>, methodName: String, details: String) {
            if (methodName.isNotEmpty() && details.isNotEmpty()) {
                leaveBreadcrumbMessage(
                        currentClass.simpleName + " - " + methodName + ": " + details
                )
            } else if (methodName.isNotEmpty()) {
                leaveBreadcrumbMessage(currentClass.simpleName + " - " + methodName)
            }
        }

        /**
         * Leave a breadcrumb with just the provided message.
         *
         * @param message max character limit of ~200
         */
        fun leaveBreadcrumbMessage(message: String) {
            TLogger.d(TAG, "CrashReporter Breadcrumb: $message")
            embrace?.addBreadcrumb(message)
        }

        // add logs to analyze APP-57873
        fun leaveBreadcrumbMessageForPropertyList(className: String, methodName: String, idList: List<String>) {
            if (idList.isNotEmpty() && idList.firstOrNull { it.length > 5 } != null) {
                val message =
                    "AnalyzePropertyList className: $className | methodName: $methodName | info: $idList"
                leaveBreadcrumbMessage(message)
            }
        }

        /**
         * This method should be called to log failure breadcrumbs. If error is because of API failure,
         * [apiError] can be passed to capture the details
         * @param currentClass - Class name where error occurred
         * @param methodName - Method name where error occurred.
         * @param errorMessage - Error Message
         * @param apiError - API Error
         */
        fun logFailureBreadCrumb(
                currentClass: Class<*>,
                methodName: String,
                errorMessage: String,
                apiError: ApiError? = null
        ) {
            leaveBreadCrumb(
                    currentClass = currentClass,
                    methodName = methodName,
                    details = getErrorInfo(errorMessage, apiError).toString()
            )
        }

        /**
         * Log an error to the Embrace dashboard. Unlike breadcrumbs, errors are logged immediately
         * outside of the user's session and don't wait for the session to end. This should only be
         * used in critical error scenarios or to help track down specific bugs.
         *
         * Additional documentation:
         * https://embrace.io/docs/android/integration/log-message-api/
         *
         * @param title the main message that will be shown for this Embrace log. Embrace caps this
         * at 64 characters.
         * @param message an optional larger message that will be provided as a "Message" property
         * in Embrace. Embrace caps this at 256 characters.
         * @param properties optional properties/values to track with this log in Embrace
         *          will chunk out and submit multiple errors (with chunk #) if # of properties exceeds 10
         * @param throwable an optional [Throwable] related to this error.
         */
        fun logError(
                title: String,
                message: String? = null,
                properties: Map<String, Any>? = null,
                throwable: Throwable? = null
        ) {
            val propertyMap: MutableMap<String, Any> = properties?.toMutableMap()
                    ?: mutableMapOf()
            if (message != null) {
                propertyMap[PROPERTY_MESSAGE] = message
            }

            val chunks = propertyMap.toList().chunked(MAX_NUMBER_PROPERTIES_LOGGABLE)
            if (throwable == null) {
                embrace?.logMessage(title, Severity.ERROR, chunks.firstOrNull()?.toMap())
            } else {
                embrace?.logException(
                        throwable,
                        Severity.ERROR,
                        chunks.firstOrNull()?.toMap(),
                        title
                )
            }

            // for chunks containing attributes 11 and onwards, add the chunk # to the messages
            for (i in 1 until chunks.size) {
                embrace?.logMessage(
                        "$title [chunk $i]",
                        Severity.ERROR,
                        chunks.getOrNull(i)?.toMap()
                )
            }
        }

        /**
         * Log a warning to the Embrace dashboard. Unlike breadcrumbs, warnings are logged immediately
         * outside of the user's session and don't wait for the session to end. This should only be
         * used as-needed for scenarios where dropping a breadcrumb as part of a Moment/Transaction
         * doesn't make sense.
         *
         * Additional documentation:
         * https://embrace.io/docs/android/integration/log-message-api/
         *
         * @param title the main message that will be shown for this Embrace log. Embrace caps this
         * at 64 characters.
         * @param message an optional larger message that will be provided as a "Message" property
         * in Embrace. Embrace caps this at 256 characters.
         * @param properties optional properties/values to track with this log in Embrace
         *      will chunk out and submit multiple logs if exceeds maximum allowed in single call
         * @param tag When specified, will ONLY submit warning to Embrace while the moment with this
         * tag is running. Otherwise, calls to logWarning will be ignored.
         */
        fun logWarning(
                title: String,
                message: String? = null,
                properties: Map<String, Any>? = null,
                tag: String? = null,
                throwable: Throwable? = null
        ) {
            if (tag == null || crashReporterTransactionsSet.contains(tag)) {
                val propertyMap: MutableMap<String, Any> = properties?.toMutableMap()
                        ?: mutableMapOf()
                if (message != null) {
                    propertyMap[PROPERTY_MESSAGE] = message
                }

                val chunks = propertyMap.toList().chunked(MAX_NUMBER_PROPERTIES_LOGGABLE)
                if (throwable == null) {
                    embrace?.logMessage(title, Severity.WARNING, chunks.firstOrNull()?.toMap())
                } else {
                    embrace?.logException(
                        /* throwable = */ throwable,
                        /* severity = */ Severity.WARNING,
                        /* properties = */ chunks.firstOrNull()?.toMap(),
                        /* message = */ title,
                    )
                }

                // for chunks containing attributes 11 and onwards, add the chunk # to the messages
                for (i in 1 until chunks.size) {
                    if (throwable == null) {
                        embrace?.logMessage(
                            "$title [chunk $i]",
                            Severity.WARNING,
                            chunks.getOrNull(i)?.toMap()
                        )
                    } else {
                        embrace?.logException(
                            /* throwable = */ throwable,
                            /* severity = */ Severity.WARNING,
                            /* properties = */ chunks.firstOrNull()?.toMap(),
                            /* message = */ "$title [chunk $i]",
                        )
                    }
                }
            }
        }

        /**
         * Logs information to Embrace. May or may not be tied to a specific Moment.
         *
         * @param message       A brief message about this info.
         * @param properties    Map of properties to log out to Embrace.
         *                      These will NOT be filterable and are NOT tracked 1-to-1 with any moments, if relevant.
         *                      Great to expose "play-by-play" data changes.
         *                      If the number of properties exceeds [MAX_NUMBER_PROPERTIES_LOGGABLE]
         *                      then this function will call logInfo() for each chunk of properties
         *                      until all of them have been submitted accordingly.
         * @param tag           If desired the Embrace moment this [logInfo] call is associated with.
         *                      When specified, will ONLY submit info to Embrace while the moment is running.
         *                          Otherwise, calls to logInfo will be ignored.
         *                      When null, will log info to Embrace regardless.
         */
        fun logInfo(message: String, properties: Map<String, Any>? = null, tag: String? = null) {
            if (tag == null || crashReporterTransactionsSet.contains(tag)) {
                val chunks = properties?.toList()?.chunked(MAX_NUMBER_PROPERTIES_LOGGABLE)
                chunks?.let {
                    embrace?.logMessage(message, Severity.INFO, chunks.firstOrNull()?.toMap())

                    // for chunks containing attributes 11 and onwards, add the chunk # to the messages
                    logInfoChunks(message, chunks)
                } ?: run {
                    embrace?.logMessage(message, Severity.INFO, properties)
                }
            }
        }

        /**
         * @return error information which is useful in embrace transactions.
         * @param message - error Message
         * @param error - corresponding error
         */
        fun getErrorInfo(message: String? = null, error: ApiError? = null) =
                mutableMapOf<String, Any>().apply {
                    message?.let { this[ERROR_DESCRIPTION] = message }

                    error?.let {
                        this[ERROR_MESSAGE] = it.message.orEmpty()
                        this[ERROR_CODE] = it.code.orEmpty()
                        this[ERROR_HTTP_STATUS] = it.httpStatus.toString()
                        this[ERROR_SYSTEM] = it.system.orEmpty()
                    }
                }

        /**
         * Start an Embrace Trace. A Trace is made up of one or more "spans" which can track how
         * long something in the app took to complete. You must later call [stopTrace] to complete
         * this Trace or Embrace will automatically track it as an abandoned Trace. Embrace enforces
         * a limit of 500 traces per user session.
         *
         * @param traceName The name of this Trace. This is how it will appear in the Embrace
         * console. Embrace enforces a limit of 50 character for this name.
         * @param parentTraceName Optionally provide a parent if you want [traceName] tracked within
         * another Trace. If no parent is specified, [traceName] will be a parent. If
         * [parentTraceName] is specified but that parent is not already started, this Trace will be
         * ignored since all children must belong to an active parent. Embrace enforces a limit of
         * 50 character for this name.
         */
        fun startTrace(
            traceName: String,
            parentTraceName: String? = null,
            attributes: Map<String, Any>? = null,
        ) {
            TLogger.d(TAG, "Starting trace: ${getTraceKey(traceName, parentTraceName)}")

            val parentEmbraceSpan: EmbraceSpan? = if (parentTraceName.isNullOrEmpty()) {
                // no parent specified - this is not a child trace
                null
            } else {
                startedTraces[getTraceKey(parentTraceName, null)] ?: run {
                    // parent was never started or already finished - ignore and log this child trace
                    logWarning(
                            "Trace Ignored",
                            "Trace parent not found: ${getTraceKey(traceName, parentTraceName)}"
                    )
                    return@startTrace
                }
            }

            embrace?.createSpan(traceName, parentEmbraceSpan)?.let { embraceSpan ->
                embraceSpan.addAttributes(attributes)
                if (!embraceSpan.start()) {
                    logWarning(
                            "Trace Start Failed",
                            "Failed to start trace: ${getTraceKey(traceName, parentTraceName)}"
                    )
                }
                startedTraces[getTraceKey(traceName, parentTraceName)] = embraceSpan
            } ?: run {
                logWarning(
                        "Trace Creation Failed",
                        "Failed to create trace: ${getTraceKey(traceName, parentTraceName)}"
                )
            }
        }

        /**
         * Stop a previously started Embrace Trace. The time between when this and [startTrace] was
         * called will be tracked as the trace's duration in Embrace.
         *
         * @param traceName The name of this Trace. This is how it will appear in the Embrace console.
         * @param parentTraceName Optionally provide a parent if [traceName] was started as a child
         * of a parent trace.
         * @param errorCode Optionally provide an [ErrorCode] if you want to record this trace as
         * not successful. The default value of null will record the trace as a success.
         */
        fun stopTrace(
                traceName: String,
                parentTraceName: String? = null,
                errorCode: ErrorCode? = null,
                properties: Map<String, Any>? = null,
        ) {
            TLogger.d(
                    TAG,
                    "Stopping trace: ${getTraceKey(traceName, parentTraceName)} | $errorCode"
            )
            startedTraces.remove(getTraceKey(traceName, parentTraceName))?.let { embraceSpan ->
                embraceSpan.addAttributes(properties)
                embraceSpan.stop(errorCode)
            } ?: run {
                logWarning(
                        "Trace Failed",
                        "Trace failed to start: ${getTraceKey(traceName, parentTraceName)}"
                )
            }
        }

        /**
         * Add an Embrace Event to an active Trace that was already started using [startTrace] and
         * has not yet been stopped using [stopTrace]. A Trace can contain up to 10 Events. Events
         * appear in the Embrace console with a name, timestamp, and optionally a key/value map of
         * String attributes.
         *
         * @param traceName The name of the Trace this Event belongs to. This Trace must have
         * already been started using [startTrace] and not yet stopped using [stopTrace].
         * @param parentTraceName Optionally provide a parent Trace if [traceName] was started as
         * the child of another Trace.
         * @param eventName The name of this Event. This is how the Event will appear in the Embrace
         * console. Embrace enforces a limit of 100 characters on this name.
         * @param time Optionally provide a time in milliseconds for this Event. If no time override
         * is provided, the current system time will be used by Embrace.
         * @param attributes Optionally provide a Map of Attributes to associate with this Event.
         * These Strings will appear with the Event in the Embrace console. Embrace enforces a limit
         * of 10 Attributes in the Map.
         */
        fun addTraceEvent(
                traceName: String,
                parentTraceName: String? = null,
                eventName: String,
                time: Long? = null,
                attributes: Map<String, String>? = null
        ) {
            TLogger.d(
                    TAG,
                    "Add trace event: ${getTraceKey(traceName, parentTraceName)} | $eventName"
            )
            startedTraces[getTraceKey(traceName, parentTraceName)]?.addEvent(
                    eventName,
                    time,
                    attributes
            )
        }

        /**
         * Add an Embrace Attribute to an active Trace that was already started using [startTrace]
         * and has not yet been stopped using [stopTrace]. A trace can contain up to 50 Attributes.
         * Attributes appear in the Embrace console with the [attributeKey] and [attributeValue]
         * Strings. You should consider using Attributes over Events if you want to track a String
         * key/value pair and don't care about what time the Attribute was added.
         *
         * @param traceName The name of the Trace this Attribute belongs to. This Trace must have
         * already been started using [startTrace] and not yet stopped using [stopTrace].
         * @param parentTraceName Optionally provide a parent Trace if [traceName] was started as
         * the child of another Trace.
         * @param attributeKey The key for this Attribute. Embrace enforces a limit of 50 characters
         * on this.
         * @param attributeValue The value for this Attribute. Embrace enforces a limit of 200
         * characters on this.
         */
        fun addTraceAttribute(
                traceName: String,
                parentTraceName: String? = null,
                attributeKey: String,
                attributeValue: String
        ) {
            TLogger.d(
                    TAG,
                    "Add trace attribute: ${
                        getTraceKey(
                                traceName,
                                parentTraceName
                        )
                    } | $attributeKey = $attributeValue"
            )
            startedTraces[getTraceKey(traceName, parentTraceName)]?.addAttribute(
                    attributeKey,
                    attributeValue
            )
        }

        /**
         * Generate the key used to track Embrace Traces started using [startTrace].
         * @param traceName The name of the Trace
         * @param parentTraceName The parent of [traceName] or null if [traceName] is not a child Trace.
         * @return the key used to track Embrace Traces started using [startTrace].
         */
        private fun getTraceKey(traceName: String, parentTraceName: String?) =
                "$parentTraceName-$traceName"

        /**
         * Map transaction/moment end reasons to an Embrace [ErrorCode].
         */
        private fun mapToErrorCode(endReason: String): ErrorCode? = when (endReason) {
            TRANSACTION_COMPLETED -> null
            TRANSACTION_CANCELLED -> ErrorCode.USER_ABANDON
            TRANSACTION_FAILED -> ErrorCode.FAILURE
            else -> ErrorCode.UNKNOWN
        }

        /**
         * Logs info in chunks to work around the limitation of 10 properties in any single log() call.
         * Adds the chunk number to the [message] for clarity in the Embrace dashboard.
         * Skips over the first chunk, since that may be already submitted as part of the moment / other log calls.
         */
        private fun logInfoChunks(message: String, chunks: List<List<Pair<String, Any>>>) {
            for (i in 1 until chunks.size) {
                embrace?.logMessage(
                        "$message [chunk $i]",
                        Severity.INFO,
                        chunks.getOrNull(i)?.toMap()
                )
            }
        }

        /**
         * Format the provided [timeInMillis] into blocks of seconds. This makes the timer properties
         * tracked with Moments/Transactions more consistent and usable.
         */
        private fun timerSecondsFormatter(timeInMillis: Long): String {
            val timeInSeconds = (timeInMillis / 1000.00).round(1)
            return when {
                timeInSeconds < 1 -> "<1 sec"
                timeInSeconds >= 1 && timeInSeconds < 2 -> "1 secs"
                timeInSeconds >= 2 && timeInSeconds < 3 -> "2 secs"
                timeInSeconds >= 3 && timeInSeconds < 4 -> "3 secs"
                timeInSeconds >= 4 && timeInSeconds < 5 -> "4 secs"
                timeInSeconds >= 5 && timeInSeconds < 7 -> "5-7 secs"
                timeInSeconds >= 7 && timeInSeconds < 10 -> "7-10 secs"
                else -> "10+ secs"
            }
        }

        /**
         * Add the Properties that are tracked globally for all Transactions/Moments.
         *
         * @param transactionTag The tag/name for the transaction these Properties are associated with.
         * @param endReason The reason why this transaction ended. This is typically
         * [TRANSACTION_COMPLETED]. [TRANSACTION_CANCELLED], [TRANSACTION_FAILED], or a custom reason.
         */
        private fun MutableMap<String, Any>.addGlobalTransactionProperties(
                transactionTag: String,
                endReason: String
        ) {
            put(PROPERTY_END_REASON, endReason)
            put(PROPERTY_IS_CHINA, true)
            put(PROPERTY_LANGUAGE_CODE, LocaleUtils.getDeviceLanguage())
            putAll(transactionTimersCompleted.remove(transactionTag) ?: emptyMap())
        }

        /**
         * Starts and ends a timer for the given [transaction] within a Moment/Transaction
         * for the given [transactionTag].
         *
         * @param transactionTag the Moment/Transaction key
         * @param timerPropertyKey The timer key
         * @param transaction the function to execute before timer is ended for the Moment/Transaction
         *
         * @return the result from the execution of [transaction]
         */
        suspend fun <T> addTransactionTimerProperty(
                transactionTag: String,
                timerPropertyKey: String,
                trackWithTrace: Boolean = false,
                transaction: suspend () -> LoadingState<T>
        ): LoadingState<T> {
            startTransactionTimerProperty(
                    transactionTag,
                    timerPropertyKey,
                    trackWithTrace = trackWithTrace
            )
            val result = transaction()
            endTransactionTimerProperty(transactionTag, timerPropertyKey)
            return result
        }

        /**
         * Method checks if the embrace object is initialized.
         */
        private fun isEmbraceInitialized() = embrace?.isStarted == true

        /**
         * Adds attributes to the [EmbraceSpan].
         */
        private fun EmbraceSpan.addAttributes(attributes: Map<String, Any>?): EmbraceSpan {
            attributes?.forEach {
                this.addAttribute(it.key, it.value.toString())
            }
            return this
        }
    }

}

/**
 * This can be used when we're collecting a [LoadingState] [Flow] and want to track the duration
 * between the Loading and Success/Error states. If it's never in a [LoadingState.Loading] status
 * (if the data already exists and is valid) then the property won't be added.
 *
 * This does not track the time taken for any processing done inside of the collect. If that's
 * needed, the CrashReporter's [CrashReporter.startTransactionTimerProperty] and
 * [CrashReporter.endTransactionTimerProperty] can be used where needed.
 */
fun <T : Any> Flow<LoadingState<T>>.addTransactionTimerProperty(
        transactionTag: String,
        timerPropertyKey: String,
        trackWithTrace: Boolean = false
) = onEach {
    if (it.isLoading) {
        CrashReporter.startTransactionTimerProperty(
                transactionTag,
                timerPropertyKey,
                trackWithTrace = trackWithTrace
        )
    } else {
        CrashReporter.endTransactionTimerProperty(transactionTag, timerPropertyKey)
    }
}
