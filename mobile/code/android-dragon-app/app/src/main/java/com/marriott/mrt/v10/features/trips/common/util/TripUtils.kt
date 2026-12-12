package com.marriott.mrt.v10.features.trips.common.util

import android.util.Base64
import androidx.core.net.toUri
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.ifNullOrEmpty
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.features.in_stay.in_stay.InStayUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.LateCheckoutDisabledPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGlobalReservationNumber
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.isMultiRoomReservation
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.isWithinDaysFromNow
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.extensions.isGroupReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import io.branch.referral.util.CurrencyType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Utility class for Trips.
 */
object TripUtils {
    private const val NUA_CUTOFF_HOUR = 14

    private const val IRIS_WEB_VIEW_URL_MARSHA_CODE = "MCODE"
    private const val IRIS_WEB_VIEW_URL_ARRIVAL_DATE = "ARRDATE"
    private const val IRIS_WEB_VIEW_URL_CHECK_OUT_DATE = "CODATE"
    private const val IRIS_WEB_VIEW_URL_RESERVATION_CONFIRMATION = "RCONF"
    private const val IRIS_WEB_VIEW_URL_LAST_NAME = "LNAME"
    private const val IRIS_WEB_VIEW_URL_GUEST_ALTERNATE_ID = "GSTID"
    private const val IRIS_WEB_VIEW_URL_BRAND_ID = "BRAND"
    private const val IRIS_WEB_VIEW_URL_LANGUAGE = "LANG"
    private const val IRIS_WEB_VIEW_URL_TRIP_ID = "TRIPID"
    private const val IRIS_WEB_VIEW_URL_ITEM_ID = "STAYID"
    private const val IRIS_WEB_VIEW_URL_DATE_TIME_FORMAT_T = "T"
    private const val IRIS_WEB_VIEW_URL_MEMBER_LEVEL = "MEMBERLEVEL"
    private const val IRIS_WEB_VIEW_URL_IN_HOUSE = "INHOUSE"
    private const val IRIS_WEB_VIEW_URL_ROOM_NUMBER = "ROOMNUM"

    // Dining Reservation Constants
    private const val DINING_RESERVATION_SOURCE_VALUE = "marriott-com-app"
    private const val DINING_RESERVATION_LANGUAGE_KEY = "lang"
    private const val DINING_RESERVATION_LANGUAGE_VALUE_EN_US = "en-US"
    private const val DINING_RESERVATION_SOURCE_KEY = "ot_source"

    private const val PROPERTY_MIGRATION_STATUS_FORMAT = "{\"propertyId\":\"%s\"}"

    private const val SHUTTLE_TRACKER_URL = "https://%s.ridemarriott.com/stopcarousel/default"
    private const val MARSHA_ITEM_ID_FORMAT = "%s_item"
    private const val MARSHA_TRIP_ID_LENGTH = 8
    private const val HOTEL_OPS_PREARRIVAL_THRESHOLD = 14 //DAYS
    private const val MOBILE_KEY_OSD_PREARRIVAL_THRESHOLD = 3 //DAYS

    //The special code denoting the source rate is MARSHA for the NUA.
    const val NUA_SPECIAL_CODE = "N2"

    // The number of milliseconds in a day, used for calculating the number of nights for a reservation
    private const val NANOS_PER_MILLIS = 1_000_000

    /**
     * Whether @param categoryCode coming under Request Additional
     */
    fun isRequestAdditionalService(categoryCode: String) = when (categoryCode) {
        ServiceRequestCategoryType.TOWELS_CATEGORY.code,
        ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY.code,
        ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY.code,
        ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY.code -> true

        else -> false
    }

    /**
     * Whether @param categoryCode coming under Request Services
     */
    fun isRequestService(categoryCode: String) = when (categoryCode) {
        ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY.code,
        ServiceRequestCategoryType.VALET_CATEGORY.code,
        ServiceRequestCategoryType.LUGGAGE_CATEGORY.code,
        ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY.code,
        ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY.code,
        ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY.code,
        ServiceRequestCategoryType.SHOE_SHINE_CATEGORY.code -> true

        else -> false
    }

    /**
     * Whether @param categoryCode coming under any Service Requests
     */
    fun isServiceRequest(
       categoryCode: String
    ) = isRequestAdditionalService(categoryCode) || isRequestService(categoryCode)

    /**
     * Extension to obtain the find reservation URL.
     *
     * This is a common link out for modify redemption and cancel multi-room reservation.
     */
    fun ConfigModel.findReservationUrl(contentResolver: MRTContentResolver): String =
        getFullMobileNativeAppLink(
            ConfigModelKeys.KEY_FIND_RESERVATION_URL,
            contentResolver = contentResolver
        )
            .ifNullOrEmpty {
                "$baseUrl/loyalty/findReservationList.mi"
            }

    /**
     * Returns URL to launch shuttle tracker.
     *
     * @param propertyCode the property code.
     */
    fun getShuttleTrackerUrl(propertyCode: String) = SHUTTLE_TRACKER_URL.format(propertyCode)

    /**
     * Builds and returns the mobile dining URL or null if there was an issue with the trip
     */
    fun createMobileDiningURL(
        tripDetails: TripDetailsModel?,
        currentLevelCode: String,
        customerId: String,
        lastName: String,
        brandCode: String,
        trip: Trip?,
    ): String? {
        if (trip == null || tripDetails == null) return null
        val queryMap = linkedMapOf(
            IRIS_WEB_VIEW_URL_MARSHA_CODE to trip.propertyCode,
            IRIS_WEB_VIEW_URL_ARRIVAL_DATE to trip.startDate + IRIS_WEB_VIEW_URL_DATE_TIME_FORMAT_T + tripDetails.estimatedTimeOfArrival,
            IRIS_WEB_VIEW_URL_CHECK_OUT_DATE to trip.endDate + IRIS_WEB_VIEW_URL_DATE_TIME_FORMAT_T + tripDetails.estimatedTimeOfDeparture,
            IRIS_WEB_VIEW_URL_RESERVATION_CONFIRMATION to trip.confirmationNumber,
            IRIS_WEB_VIEW_URL_LAST_NAME to lastName,
            IRIS_WEB_VIEW_URL_GUEST_ALTERNATE_ID to customerId.orNull(),
            IRIS_WEB_VIEW_URL_BRAND_ID to brandCode,
            IRIS_WEB_VIEW_URL_LANGUAGE to InterceptorUtils.getLanguageLocale(),
            IRIS_WEB_VIEW_URL_TRIP_ID to trip.confirmationNumber,
            IRIS_WEB_VIEW_URL_ITEM_ID to trip.itemId,
            IRIS_WEB_VIEW_URL_MEMBER_LEVEL to currentLevelCode,
            IRIS_WEB_VIEW_URL_IN_HOUSE to (tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_IN).toString(),
        )

        tripDetails.roomDetails.roomNumber.orNull()?.let { roomNumber ->
            queryMap[IRIS_WEB_VIEW_URL_ROOM_NUMBER] = roomNumber
        }

        val queryParameters = queryMap.entries.joinToString(
            separator = StringConstants.AMPERSAND,
            prefix = StringConstants.QUESTION_MARK
        )

        return "${AppConfig.MOBILE_DINING_IRIS_BASE_URL}${StringConstants.BACK_SLASH_STRING}$queryParameters"
    }

    /**
     * Whether the user is eligible for priority late checkout based on rewards level.
     * i.e level is platinum and higher
     */
    val UserRewardsModel.isPlatinumPlus: Boolean
        get() {
            val levelType = currentLevelType.uppercase(Locale.getDefault())
            val levelCode = currentLevelCode.uppercase(Locale.getDefault())
            return when (levelType) {
                RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER, //  "PFS"
                RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER, // "PFR"
                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER, // "PPC"
                RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER, // "PPR"
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER, // "PL7"
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER, // "PLR"
                RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER, // "PAC"
                RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER -> true // "PAR"
                else -> levelCode == Rewards.PLATINUM_MEMBER // "P"
            }
        }

    /**
     * Whether the user is eligible for late checkout based on rewards level.
     * - Silver and Gold members are eligible to request LCO at front desk.
     * - Platinum and above are eligible to request LCO earlier during check-in.
     *
     * This does not necessarily mean they can request LCO during mobile check-in.
     * @see isEligibleForPriorityLateCheckout
     */
    private val UserRewardsModel.isEligibleForLateCheckout: Boolean
        get() {
            return isSilverLevelMember || isGoldLevelMember || isPlatinumPlus
        }

    val UserRewardsModel.isGoldLevelMember: Boolean
        get() {
            val levelType = currentLevelType.uppercase(Locale.getDefault())
            val levelCode = currentLevelCode.uppercase(Locale.getDefault())
            val levelTypes = listOf(
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
            )
            return when (levelType) {
                in levelTypes -> true
                else -> levelCode == Rewards.GOLD_MEMBER
            }
        }

    val UserRewardsModel.isSilverLevelMember: Boolean
        get() {
            val levelType = currentLevelType.uppercase(Locale.getDefault())
            val levelCode = currentLevelCode.uppercase(Locale.getDefault())
            val levelTypes = listOf(
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER,
                RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER
            )
            return when (levelType) {
                in levelTypes -> true
                else -> levelCode == Rewards.SILVER_MEMBER
            }
        }

    /**
     * Whether this property is eligible for late checkout based on the following conditions:
     *  - Cannot be resort property, ie. [PropertyInfoModel.isResort]
     *  - Property must participate in reward program, ie. [PropertyInfoModel.participatesInRewardsProgram]
     *  - Property brand cannot be Bvlgari, Vacation Club, or Marriott Executive Apartments (ie. [PropertyInfoModel.brandCode])
     *  - Late checkout must not be disabled for this property
     */
    private fun PropertyInfoModel.isEligibleForLateCheckout(
        lateCheckoutDisabledProperties: List<LateCheckoutDisabledPropertyModel>
    ): Boolean {
        val isPropertyExcludedFromLateCheckout =
            lateCheckoutDisabledProperties.find { lateCheckoutDisabledPropertyModel ->
                lateCheckoutDisabledPropertyModel.propertyCode.equals(
                    propertyCode, ignoreCase = true
                )
            } != null

        val isPropertyEligibleForLateCheckout = !isPropertyExcludedFromLateCheckout &&
            participatesInRewardsProgram &&
            !isResort

        val doesBrandOfferLateCheckout = !brandCode.equals(
            BrandConstants.BRAND_BG, ignoreCase = true
        ) && // Bvlgari
            !brandCode.equals(BrandConstants.BRAND_ER, ignoreCase = true) && // Vacation Club
            !brandCode.equals(
                BrandConstants.BRAND_MV, ignoreCase = true
            ) // Marriott Executive Apartments

        return isPropertyEligibleForLateCheckout && doesBrandOfferLateCheckout
    }

    /** Determines if property is eligible for Mobile Key for OS version greater than 11
     * @param onityDisabledProperties the list of properties where MK is not eligible on devices 12
     */
    fun PropertyInfoModel.isPropertyExcludedForOnity(
        onityDisabledProperties: List<String>
    ): Boolean = propertyCode.isPropertyExcludedForOnity(onityDisabledProperties)

    fun String.isPropertyExcludedForOnity(
        onityDisabledProperties: List<String>
    ): Boolean = onityDisabledProperties.contains(this.uppercase())

    /**
     * Get the Global Reservation support number. If the Locale is chinese then we may have to
     * consider the member level as well
     */
    suspend fun getGlobalReservationSupportNumber(
        configRepository: ConfigRepository,
        userRepository: UserRepository,
        authManager: AuthManager,
        contentResolver: MRTContentResolver
    ): String {
        //For Chinese locale, we have different phone numbers for different member level
        val memberLevelDescription =
            if (authManager.customerIdOrEmpty.isNotEmpty() && LocaleUtils.isChineseLocale()) {
                val userRewardsModel =
                    userRepository.rewards.observeUser().filterTerminalValues()
                        .firstOrNull()
                userRewardsModel?.value()?.getMemberLevelDescription()?.lowercase()
            } else {
                null
            }

        return configRepository.config().first()
            .getGlobalReservationNumber(
                memberLevelDescription = memberLevelDescription,
                contentResolver = contentResolver
            )
    }

    /**
     * Check if mobile dining is available based on [TripDetailsModel] and time requirement
     */
    fun isMobileDiningAvailable(
        startDate: String,
        endDate: String,
        tripDetails: TripDetailsModel,
        propertyInfo: PropertyInfoModel?,
        dateResolver: MRTDateResolver
    ): Boolean =
        (
            tripDetails.isMobileDiningEnabled.getOrFalse() &&
                checkMobileDiningTimeRequirement(
                    startDate = startDate,
                    endDate = endDate,
                    propertyInfoModel = propertyInfo,
                    dateResolver = dateResolver
                )
            )

    /**
     * Determines if user is eligible for late checkout.
     *
     * Qualifications:
     * 1) The user is eligible for late checkout based on rewards level.
     * 2) Property not in late checkout exclusion
     * 3) Property is not OTA
     * 4) Property is not Vistana
     */
    fun isLateCheckoutEligible(
        userRewards: UserRewardsModel?,
        propertyInfo: PropertyInfoModel?,
        config: ConfigModel?,
        tripDetails: TripDetailsModel?
    ): Boolean =
        (
            userRewards?.isEligibleForLateCheckout.getOrFalse() &&
                isTripLateCheckOutEligible(tripDetails, propertyInfo, config)
            )

    /**
     * Determines if user is eligible for late checkout.
     *
     * Qualifications:
     * 1) The user is eligible for late checkout based on rewards level.
     * 2) Property not in late checkout exclusion
     * 3) Property is not OTA
     * 4) Property is not Vistana
     */
    fun isLateCheckoutEligible(
        resDetails: ReservationDetails?,
        userRewards: UserRewardsModel?,
        propertyInfo: PropertyInfoModel?,
        config: ConfigModel?
    ): Boolean =
            (
                    userRewards?.isEligibleForLateCheckout.getOrFalse() &&
                            isReservationLateCheckOutEligible(resDetails, propertyInfo, config)
                    )

    fun isPriorityLateCheckoutEligible(
        userRewards: UserRewardsModel?,
        propertyInfo: PropertyInfoModel?,
        config: ConfigModel?,
        tripDetails: TripDetailsModel?
    ): Boolean =
        (
            userRewards?.isPlatinumPlus.getOrFalse() &&
                isTripLateCheckOutEligible(tripDetails, propertyInfo, config)
            )

    /**
     * Determines if user is eligible for a complimentary upgrade at the provided property.
     *
     * Qualifications:
     * 1) Gold and Platinum members (Titanium and Ambassador are LevelTypes under Platinum)
     * 2) Reservation is not OTA
     * 3) Property participates in rewards program
     * 4) Property not in brand exclusion
     * 5) Property not in rewards participation exclusion
     * 6) Property not in complimentary upgrade exclusion
     */
    fun isComplimentaryUpgradeEligible(
        tripDetails: TripDetailsModel,
        userRewards: UserRewardsModel,
        propertyInfo: PropertyInfoModel,
        configModel: ConfigModel
    ): Boolean =
        (
            RewardLevelTypes.isEliteMember(userRewards.currentLevelCode) &&
                !tripDetails.isOTA &&
                // Property Participates in Rewards
                propertyInfo.participatesInRewardsProgram &&
                // No Complimentary Upgrade Brand Exclusion
                !configModel.noComplimentaryUpgradeBrands.contains(
                    propertyInfo.brandCode.orEmpty(), ignoreCase = true
                ) &&
                // No Rewards Property Exclusion
                !configModel.noRewardsParticipationProperties.contains(
                    propertyInfo.propertyCode, ignoreCase = true
                ) &&
                // No Complimentary Upgrade Property Exclusion
                !configModel.noComplimentaryUpgradeProperties.contains(
                    propertyInfo.propertyCode, ignoreCase = true
                )
            )

    /**
     * Determines if user is eligible for a welcome gift at the provided property.
     *
     * Qualifications:
     * 1) Gold and Platinum members (Titanium and Ambassador are LevelTypes under Platinum)
     * 2) Reservation is not OTA
     * 3) Property participates in rewards program
     * 4) Property not in brand exclusion
     * 5) Property not in rewards participation exclusion
     * 6) Property not in welcome gift exclusion
     */
    fun isWelcomeGiftEligible(
        tripDetails: TripDetailsModel,
        userRewards: UserRewardsModel,
        propertyInfo: PropertyInfoModel,
        configModel: ConfigModel
    ): Boolean =
        (
            RewardLevelTypes.isEliteMember(userRewards.currentLevelCode) &&
                !tripDetails.isOTA &&
                // Property Participates in Rewards
                propertyInfo.participatesInRewardsProgram &&
                // Brand Exclusion
                !configModel.noWelcomeGiftBrands.contains(
                    propertyInfo.brandCode.orEmpty(), ignoreCase = true
                ) &&
                // No Rewards Property Exclusion
                !configModel.noRewardsParticipationProperties.contains(
                    propertyInfo.propertyCode, ignoreCase = true
                ) &&
                // Welcome Gift Hotel Exclusion
                !configModel.noEliteGiftUpgradeProperties.contains(
                    propertyInfo.propertyCode, ignoreCase = true
                )
            )

    /**
     * Check if the Trip and Property is LCO eligible.
     */
    private fun isTripLateCheckOutEligible(
        tripDetails: TripDetailsModel?,
        propertyInfo: PropertyInfoModel?,
        config: ConfigModel?
    ): Boolean =
        (
            propertyInfo?.isEligibleForLateCheckout(
                config?.lateCheckoutDisabledProperties.orEmpty()
            ).getOrFalse() &&
                !tripDetails?.isOTA.getOrFalse() &&
                !tripDetails?.isVistana.getOrFalse()
            )

    /**
     * Check if the reservation and property is LCO eligible.
     */
    private fun isReservationLateCheckOutEligible(
            resDetails: ReservationDetails?,
            propertyInfo: PropertyInfoModel?,
            config: ConfigModel?
    ): Boolean =
            (
                    propertyInfo?.isEligibleForLateCheckout(
                            config?.lateCheckoutDisabledProperties.orEmpty()
                    ).getOrFalse() &&
                            !resDetails?.basicInfo?.isOTA.getOrFalse() &&
                            !resDetails?.basicInfo?.isVistana.getOrFalse()
                    )

    /**
     * Determines if 'Order Food' quick action is allowed for the current property time.
     *
     * The earliest time a guest may order food 12AM the day before the trip's start date.
     * The latest time a guest may order food is 11AM on the trip's end date.
     */
    private fun checkMobileDiningTimeRequirement(
        startDate: String,
        endDate: String,
        propertyInfoModel: PropertyInfoModel?,
        dateResolver: MRTDateResolver
    ): Boolean {
        val timeZone = propertyInfoModel?.timeZone ?: TimeZone.getDefault()

        // Create calendar set to 12AM the day before start date
        val lowerBoundCalendar = dateResolver.genericDateTimeParse(startDate, "00:00:00", timeZone)
            ?.toCalendar()
            ?.apply {
                // Set to one day before start date
                add(Calendar.DATE, -1)
            }

        // Create calendar set to 11AM on end date
        val upperBoundCalendar = dateResolver.genericDateTimeParse(
            endDate,
            "11:00:00",
            timeZone
        )?.toCalendar()

        return if (lowerBoundCalendar == null || upperBoundCalendar == null) {
            false
        } else {
            // Create calendar set to property's current time
            val propertyTime = Calendar.getInstance(timeZone)
            propertyTime.isDateBetween(lowerBoundCalendar, upperBoundCalendar)
        }
    }

    fun isEligibleForStayInformation(
            startDateString: String,
            endDateString: String,
            dateResolver: MRTDateResolver
    ): Boolean {
        val startDate = dateResolver.genericDateParse(startDateString)
        return startDate?.isWithinDaysFromNow(HOTEL_OPS_PREARRIVAL_THRESHOLD).getOrFalse() ||
                DateUtils.isActiveTrip(
                        startDate, dateResolver.genericDateParse(endDateString)
                )
    }

    fun isEligibleForMobileKeyInformation(
            startDateString: String,
            endDateString: String,
            dateResolver: MRTDateResolver
    ): Boolean {
        val startDate = dateResolver.genericDateParse(startDateString)
        return startDate?.isWithinDaysFromNow(MOBILE_KEY_OSD_PREARRIVAL_THRESHOLD).getOrFalse() ||
                DateUtils.isActiveTrip(
                        startDate, dateResolver.genericDateParse(endDateString)
                )
    }

    /**
     * Determines if the trip is in-stay. A trip is in-stay when the current time is between
     * the trip's start date and end date (inclusive).
     *
     * @param startDate the trip's start date.
     * @param endDate the trip's end date.
     * @param dateResolver the date resolver.
     * @return true, if device date is within start and end dates.
     */
    fun isInStay(
        startDate: String,
        endDate: String,
        dateResolver: MRTDateResolver
    ): Boolean {
        val currentDateWithoutTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }
        val arrivalDate = dateResolver.stringToCalendar(startDate) ?: return false
        val checkoutDate = dateResolver.stringToCalendar(endDate) ?: return false
        return currentDateWithoutTime.isDateBetween(arrivalDate, checkoutDate)
    }

    /**
     * Determines if the trip is in-stay excluding start date. A trip is in-stay when the current time is between
     * the trip's start date (exclusive) and end date (inclusive).
     *
     * @param startDate the trip's start date.
     * @param endDate the trip's end date.
     * @param dateResolver the date resolver.
     * @return true, if device date is within start and end dates.
     */
    fun isInStayExcludingStartDate(
        startDate: String,
        endDate: String,
        dateResolver: MRTDateResolver
    ): Boolean {
        val currentDateWithoutTime = DateUtils.getTodayCalendar()
        val arrivalDate = dateResolver.stringToCalendar(startDate)
        val checkoutDate = dateResolver.stringToCalendar(endDate)
        if (arrivalDate != null && checkoutDate != null) {
            arrivalDate.add(Calendar.DAY_OF_YEAR, 1)
            return currentDateWithoutTime.isDateBetween(arrivalDate, checkoutDate)
        }
        return false
    }

    /**
     * Returns whether it is past the cut off time to request an upgrade - 1 day before arrival at 2pm
     * Cutoff time is based on property time zone.
     *
     * @param - the property timezone of the reservation
     * @param - the start date string in ISO_LOCAL_DATE / API_DATE_FORMAT
     * @return boolean if the trip is past cutoff, default is true
     */
    fun isPastCutOffForNUA(propertyTimezone: TimeZone?, startDateString: String): Boolean {
        return propertyTimezone?.let {
            val startDate = try {
                LocalDate.parse(startDateString, DateTimeFormatter.ISO_LOCAL_DATE)
            } catch (e: DateTimeParseException) {
                return true
            }
            val zonedStartDate = startDate.atStartOfDay(propertyTimezone.toZoneId())
            val cutOffCalendar = GregorianCalendar.from(zonedStartDate).apply {
                set(Calendar.DAY_OF_MONTH, (startDate.dayOfMonth - 1))
                set(Calendar.HOUR_OF_DAY, NUA_CUTOFF_HOUR)
            }
            Calendar.getInstance(propertyTimezone).after(cutOffCalendar)
        } ?: true

    }

    /**
     * This is to support MARSHA reservations in DTT to be able to execute mutations
     * against MARSHA that requires MARSHA formatted itemId a base64 encoded string of
     * "{tripId}_item" This is a Kotlin implementation of an existing utility in
     * [InStayUtils]
     */
    fun generateMarshaItemId(tripId: String): String {
        val itemIdByteArray = Base64.encode(
            MARSHA_ITEM_ID_FORMAT.format(
                tripId
            ).encodeToByteArray(),
            Base64.DEFAULT
        )
        return String(itemIdByteArray, Charsets.UTF_8).trim()
    }

    /**
     * Determines if the given tripId is in MARSHA confirmation number format.
     * 1. Numeric
     * 2. 8 in length.
     */
    fun isMarshaTripIdFormat(tripId: String) =
        tripId.isNumeric() && tripId.length == MARSHA_TRIP_ID_LENGTH

    /**
     * Gets the UXL Migration Status from the existing Trip Details.
     * If not available, get the property code for that trip ID and
     * encode the property code as the migration status.
     */
    suspend fun getUxlMigrationStatus(
        tripId: String,
        existingTripDetails: TripDetailsModel?,
        tripsDao: TripsDao
    ): String? = existingTripDetails?.uxlMigrationStatus.takeIf {
        !it.isNullOrEmpty()
    } ?: run {
        getPropertyCodeMigrationStatus(
            tripId = tripId,
            tripsDao = tripsDao
        )
    }

    /**
     * Gets the UXL Migration Status by encoding the property code for the given trip ID.
     * If [propertyCode] is not provided, it will be retrieved from the active trips.
     */
    suspend fun getPropertyCodeMigrationStatus(
        tripId: String,
        propertyCode: String? = null,
        tripsDao: TripsDao
    ): String? {
        val propertyCode = propertyCode ?: tripsDao.getTrips(TripStatus.ACTIVE)
            ?.getTripById(tripId)
            ?.propertyCode
        return propertyCode?.let { propertyCodeToMigrationStatus(it) }
    }

    /**
     * Formats the [propertyCode] into the UXL Migration Status format and return the
     * result in Base64 encoding.
     *
     * @param propertyCode - the property code to encode
     * @return - a Base64 encoded representation of the property code in migration status format (DTT)
     */
    fun propertyCodeToMigrationStatus(propertyCode: String): String {
        val encodedPropertyByteArray = Base64.encode(
            PROPERTY_MIGRATION_STATUS_FORMAT.format(
                propertyCode
            ).encodeToByteArray(),
            Base64.DEFAULT
        )
        return String(encodedPropertyByteArray, Charsets.UTF_8).trim()
    }

    /**
     * Finds a credit card in the user's [paymentMethods] that matches the credit card
     * used on the reservation, or null otherwise
     *
     * @param paymentMethods payment methods on the user's account
     * @return
     */
    fun TripsCreditCardModel?.findInUserCreditCards(
        paymentMethods: PaymentMethodsModel?
    ): UserPaymentMethodModel? {
        return paymentMethods?.paymentMethods?.firstOrNull {
            it.last4DigitCardNumber == this?.lastFourDigits &&
                it.issuerType == this.creditCardTypeCode &&
                it.expMonth == this.expirationMonth &&
                it.expYear == this.expirationYear
        }
    }

    /**
     * Determines when to invoke the pre-arrival AJO trigger on stay details/guest experience pages.
     */
    fun shouldTriggerPreArrivalAJO(
        trip: Trip?,
        tripDetail: TripDetailsModel?,
        dateResolver: MRTDateResolver
    ): Boolean {
        val status = tripDetail?.status ?: return false
        val isFutureTrip = dateResolver.genericDateParse(
            trip?.startDate.orEmpty()
        )?.isInFuture() == true
        return isFutureTrip && status != Status.CHECK_IN_ELIGIBLE && status != Status.CHECK_IN_MODIFIABLE
    }

    /**
     * Returns number of Days left for check-in. Return 0 for past check-in dates
     */
    fun getDaysToCheckIn(dateResolver: MRTDateResolver, trip: Trip?): Int {
        return dateResolver.genericDateParse(
            trip?.startDate.orEmpty()
        )?.toCalendar()?.let { startCalendar ->
            return DateUtils.getTodayCalendar().calculateNumberOfNights(
                startCalendar
            ).coerceAtLeast(0)
        } ?: 0
    }

    /**
     * Whether [propertyInfo] is a Sonder property.
     */
    fun isBrandSonder(propertyInfo: PropertyInfoModel) =
            propertyInfo.brandCode == BrandConstants.BRAND_SN

    /**
     * Whether this Sonder reservation is considered an upcoming stay.
     * A Sonder reservation is considered an upcoming from post-booking through the day before the start date.
     *
     * @see Trip.startDate
     *
     * @param tripStartDate the startDate of the Sonder trip (yyyy-MM-dd)
     * @param propertyTimeZone the property time zone
     * @param dateResolver the date resolver which is needed to parse trip dates
     * @return true if trip's start date is in the future (ie. tomorrow or later), otherwise false.
     */
    fun isSonderUpcomingStay(
            tripStartDate: String,
            propertyTimeZone: TimeZone,
            dateResolver: MRTDateResolver
    ): Boolean {
        // Parse start date with respect to property time zone
        val startDate = dateResolver.stringToCalendar(
                dateString = tripStartDate,
                timeZone = propertyTimeZone
        )
        val now = Calendar.getInstance()
        return now.before(startDate)
    }

    /**
     * Whether this Sonder reservation is considered a current stay.
     *  - A current stay means today is between trip's start and end dates (inclusive).
     *  - This will handle scenarios where device and property are different time zones.
     *
     * @see Trip.startDate
     * @see Trip.endDate
     *
     * @param tripStartDate the startDate of the Sonder trip (yyyy-MM-dd)
     * @param tripEndDate the endDate of the Sonder trip (yyyy-MM-dd)
     * @param propertyTimeZone the property time zone
     * @param dateResolver the date resolver which is needed to parse trip dates
     * @return true if today is between trip start and end dates (inclusive), otherwise false.
     */
    fun isSonderCurrentStay(
            tripStartDate: String,
            tripEndDate: String,
            propertyTimeZone: TimeZone,
            dateResolver: MRTDateResolver
    ): Boolean {
        // Parse start date with respect to property time zone
        // By default the Calendar time will be midnight, ie. 00:00:00
        val startDate = dateResolver.stringToCalendar(
                dateString = tripStartDate,
                timeZone = propertyTimeZone
        )
        // Parse end date with respect to property time zone
        // By default the Calendar time will be midnight, ie. 00:00:00
        val endDateCutOff = dateResolver.stringToCalendar(
                dateString = tripEndDate,
                timeZone = propertyTimeZone
        )?.apply {
            // Add 1 day so our comparison is inclusive of endDate
            // e.g. if endDate is 2024-12-09 then endDateCutOff should be 2024-12-10 00:00:00
            add(Calendar.DAY_OF_YEAR, 1)
        }

        return if (startDate == null || endDateCutOff == null) {
            false
        } else {
            // Checks if today is between start and end dates (inclusive)
            val now = Calendar.getInstance()
            !now.before(startDate) && now.before(endDateCutOff)
        }
    }

    /**
     * This function is checking that we meet the scope for MVP launch of Room Upgrade (APP-100).
     * Room Upgrade is currently only eligible for:
     *
     * A) signed in users
     * B) US hotels
     * C) rates in USD
     * D) cash only
     * E) single room
     * F) modifiable reservations
     * G) before Arrival Date
     * H) No Pending, Approved, Denied NUA
     * I) isDTT is false in the uxl migration status header
     * J) non-group booking reservations
     *
     * @param dateResolver the date resolver which is needed to parse trip dates
     * @param startAndEndDates the start and end dates of the reservation, in the format Pair<startDate, endDate>
     *     (using pair because of detekt parameter limits)
     * @param nuaStatus the trip's current NUA status
     * @param propertyInfo property info model for the trip
     * @param tripDetail trip details model for the trip
     * @param isAuthenticated whether the user is signed in
     * @param isDTT whether this reservation is marked as DTT based on its uxlMigrationStatus header
     *
     * TODO: APP-22517 - this logic to be incrementally removed after thorough E2E testing of backend
     */
    @Suppress("CyclomaticComplexMethod")
    fun isEligibleForRoomUpgrade(
        dateResolver: MRTDateResolver,
        startAndEndDates: Pair<String, String>,
        nuaStatus: NUATripStatus?,
        propertyInfo: PropertyInfoModel?,
        tripDetail: TripDetailsModel?,
        isAuthenticated: Boolean,
        isDTT: Boolean,
    ): Boolean {
        val tripDetails = tripDetail ?: return false
        val startDate = startAndEndDates.first
        val endDate = startAndEndDates.second
        val noNUAPendingOrProcessed = nuaStatus != null &&
            nuaStatus != NUATripStatus.PENDING &&
            nuaStatus != NUATripStatus.APPROVED &&
            nuaStatus != NUATripStatus.DENIED
        val isHotelCurrencyUSD = CurrencyType.USD.name == propertyInfo?.currency
        val isUSHotel = Locale.US.country == propertyInfo?.countryCode
        val isBeforeArrivalDate =
            !areAnyEmpty(startDate, endDate) && !isInStay(startDate, endDate, dateResolver)
        val isCashOnly = !tripDetails.isRedemption
        val isSingleRoom = !tripDetails.isMultiRoomReservation()
        val isModifiable =
            tripDetails.isTripModifiable(startDate, endDate, dateResolver)
        val isGroupBooking = tripDetails.isGroupReservation()

        return isAuthenticated && isUSHotel && isHotelCurrencyUSD && !isDTT && !isGroupBooking && isCashOnly &&
            isSingleRoom && isModifiable && isBeforeArrivalDate && noNUAPendingOrProcessed
    }

    /**
     * Updates dining reservation URL according to openTable and seven rooms requirements.
     * Adding attribution like lang and source param ("marriott-com-app") to the reservation URL so third party dining
     * reservations can know a reservation originated from marriott's app.
     * If the URL is valid seven rooms url, appends source parameter as "marriott-com-app"
     * If the URL is valid 'OpenTable' url, appends lang parameter as "en-US" and ot_source parameter as "marriott-com-app"
     * @param reservationUrl - the dining reservation URL to be updated.
     * @return updated dining reservation URL adding required params to open table and seven rooms URLs.
     */
    fun getUpdatedDiningReservationUrl(
        reservationUrl: String?,
    ): String? {
        var updateReservationUrl = reservationUrl
        if (!reservationUrl.isNullOrEmpty()) {
            if (isValidSevenRoomsUrl(reservationUrl)) {
                updateReservationUrl = getUpdatedSevenRoomsURL(reservationUrl)
            } else if (isValidOpenTableUrl(reservationUrl)) {
                updateReservationUrl = getUpdatedOpenTableURL(reservationUrl)
            }
        }
        return updateReservationUrl
    }

    /**
     * Checks that a SevenRooms URL has a valid format (e.g. "http://www.sevenrooms.com/reservations/legends?venues=legends,kenzcafe,sarabgarden,robertos")
     */
    private fun isValidSevenRoomsUrl(reservationUrl: String): Boolean {
        val regex = Regex(
            "^https?://www\\.sevenrooms\\.com/reservations/[a-z0-9-]+(?:\\?venues=[a-z0-9-]+(?:,[a-z0-9-]+)*)?\$"
        )
        return regex.matches(reservationUrl)
    }

    /**
     * Checks that an OpenTable URL has a valid format (e.g. "http://www.opentable.com/restaurant/profile/1312048/reserve?restref=1312048")
     */
    private fun isValidOpenTableUrl(reservationUrl: String): Boolean {
        val regex = Regex(
            "^https?://www\\.opentable\\.com/restaurant/profile/(\\d+)/reserve\\?restref=\\1$"
        )
        return regex.matches(reservationUrl)
    }

    private fun getUpdatedSevenRoomsURL(reservationUrl: String): String {
        val uri = try {
            reservationUrl.toUri()
        } catch (e: Exception) {
            TLogger.e("TripUtils_SevenRoomsURL", e.message, e)
            return reservationUrl
        }
        return uri.buildUpon().appendPath(DINING_RESERVATION_SOURCE_VALUE).build().toString()
    }

    /**
     * Appends lang and ot_source parameters to OpenTable reservation URL.
     */
    private fun getUpdatedOpenTableURL(reservationUrl: String): String {
        val uri = try {
            reservationUrl.toUri()
        } catch (e: Exception) {
            TLogger.e("TripUtils_OpenTableURL", e.message, e)
            return reservationUrl
        }
        val builder = uri.buildUpon()
            .appendQueryParameter(
                DINING_RESERVATION_LANGUAGE_KEY,
                DINING_RESERVATION_LANGUAGE_VALUE_EN_US
            )
            .appendQueryParameter(
                DINING_RESERVATION_SOURCE_KEY,
                DINING_RESERVATION_SOURCE_VALUE
            )
        return builder.build().toString()
    }

    /**
     * Parse a time value to milliseconds from midnight.
     * Supports millis strings ("21600000"), US 12-hour ("9:00 PM"), and 24-hour ("06:00:00").
     */
    fun parseTimeToMillis(timeString: String): Long? {
        return try {
            val normalized = timeString.trim()

            val formatters = listOf(
                DateTimeFormatter.ofPattern("h:mm a", Locale.US),
                DateTimeFormatter.ofPattern("H:mm:ss", Locale.US),
                DateTimeFormatter.ISO_LOCAL_TIME
            )

            normalized.toLongOrNull()
                ?: formatters.firstNotNullOfOrNull { formatter ->
                    runCatching {
                        LocalTime.parse(normalized, formatter).toNanoOfDay() / NANOS_PER_MILLIS
                    }.getOrNull()
                }
        } catch (e: Exception) {
            CrashReporter.logError(
                title = "TripUtils parseTimeToMillis",
                message = e.message,
                throwable = e
            )
            null
        }
    }

    /**
     * Format milliseconds from midnight to a locale-specific time string.
     * @param timeMillis Milliseconds from midnight
     * @return Locale-appropriate time string (e.g., "9:00 PM" for US, "21:00" for 24hr locales)
     */
    fun formatTimeForLocale(timeMillis: Long): String {
        val time = LocalTime.ofNanoOfDay(timeMillis * NANOS_PER_MILLIS)
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(Locale.getDefault())
        return time.format(formatter)
    }
}
