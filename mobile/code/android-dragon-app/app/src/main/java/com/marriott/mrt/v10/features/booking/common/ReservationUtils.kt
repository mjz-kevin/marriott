package com.marriott.mrt.v10.features.booking.common

import android.net.Uri
import androidx.annotation.StringRes
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import kotlinx.coroutines.flow.first
import java.text.DecimalFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Util class for common reservation components
 * ex: sharable reservation details
 */
class ReservationUtils @Inject constructor(
        private val configRepository: ConfigRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver
) {
    companion object {
        private const val NEW_LINE_SINGLE = "\n"
    }

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    private val urlDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    /**
     * Builds the shareable reservation details text
     *
     * @param guestName the guest name
     * @param phoneNo the property contact number
     * @param address the property address
     * @param checkInTime the check in time for guest
     * @param checkOutTime the check out time for guest
     * @param bookingModel the booking Model which contains property details
     *
     * Sample output
     * --------------
     * Here's a reservation I wanted to share.
     *
     * GUEST
     * Vvv Vv
     *
     * DATES
     * Wednesday, November 29, 2020 to
     * Thursday, September 30, 2021
     * Check-in: 10:00 AM
     * Check-out: 12:00 PM
     *
     * HOTEL
     * AC Hotel
     * Washington DC Convention Center
     * 601 K Street NW, Washington, DC, USA
     * +1 (202) 921-6900
     *
     * https://www.marriott.com/WASAE
     *
     */
    fun buildReservationDetails(
            guestName: String,
            phoneNo: String,
            address: String,
            checkInTime: String,
            checkOutTime: String,
            bookingModel: BookingModel,
            propertyImageUrl: String,
            isBypassInterruptEnabled: Boolean,
            callback: (String, String, String, String) -> Unit,
            isSharingMessage: Boolean = true
    ) {
        val startDate = dateFormatter.formatMs(bookingModel.search.startDate)
        val endDate = dateFormatter.formatMs(bookingModel.search.endDate)

        val formattedReservationShareTitle = if (isSharingMessage) {
            contentResolver.getString(R.string.SHARE_HEADER_DETAILS_TRIPS)
        } else {
            contentResolver.getString(R.string.RESERVATION_SHARE_TEXT_TITLE)
        }

        val formattedGuestName = NEW_LINE_SINGLE.plus(
                contentResolver.getString(
                        R.string.RESERVATION_SHARE_TEXT_GUEST_TITLE
                ).uppercase(Locale.getDefault())
        )
                .plus(NEW_LINE_SINGLE).plus(guestName)
                .plus(NEW_LINE_SINGLE)

        val formattedPeriodOfStayInfo = NEW_LINE_SINGLE
                .plus(
                    contentResolver.getString(R.string.SEARCH_DATES_LABEL).uppercase(
                        Locale.getDefault()
                    )
                )
                .plus(NEW_LINE_SINGLE).plus(getFormattedPeriodOfStayInfo(startDate, endDate))
                .plus(NEW_LINE_SINGLE)

        val formattedCheckOutTime = getFormattedCheckingInOutTime(
                contentResolver.getString(
                        R.string.RESERVATION_SHARE_TEXT_DATES_CHECKOUT_TITLE
                ),
                checkOutTime
        )

        val formattedCheckInTime = getFormattedCheckingInOutTime(
                contentResolver.getString(
                        R.string.RESERVATION_SHARE_TEXT_DATES_CHECKIN_TITLE
                ),
                checkInTime
        )

        val formattedPropertyInfo = bookingModel.search.area.property?.let {
            getFormattedPropertyInfo(it.propertyName, address, phoneNo, isSharingMessage)
        }

        val propertyName = bookingModel.search.area.property?.propertyName.orEmpty()

        val message = if (isSharingMessage) {
            "$formattedReservationShareTitle$NEW_LINE_SINGLE$formattedPropertyInfo$formattedPeriodOfStayInfo"
        } else {
            "$formattedReservationShareTitle$NEW_LINE_SINGLE$formattedGuestName$formattedPeriodOfStayInfo$formattedCheckInTime$formattedCheckOutTime$formattedPropertyInfo"
        }

        ActionableSharingUtils.appendBranchIOUrlAndShareMessage(
                title = formattedReservationShareTitle,
                contentDescription = message,
                contentImageUrl = propertyImageUrl,
                propertyCode = bookingModel.search.area.property?.propertyCode.orEmpty(),
                isBypassInterruptEnabled = isBypassInterruptEnabled,
                onSharingCallback = callback,
                emailSubject = if (isSharingMessage) {
                    propertyName
                } else {
                    formattedReservationShareTitle
                }
        )
    }

    /**
     * Returns the stay dates in the specified [dateFormat].
     * This allows us to override the date range formatting logic to exclude years even when
     * the date range spans multiple years.
     */
    fun getStayDates(
            startDate: Long?,
            endDate: Long?,
            @StringRes dateFormat: Int = R.string.DATE_MONTH_SINGLE_DAY_SHORT
    ): String? {
        if (startDate == null || endDate == null) return null
        val startDateFormatted = dateResolver.dateToString(
                date = Date(startDate),
                formatResolver = dateFormat
        )
        val endDateFormatted = dateResolver.dateToString(
                date = Date(endDate),
                formatResolver = dateFormat
        )
        return contentResolver.getString(
                R.string.RECENT_STAY_DATE_FORMAT,
                startDateFormatted.orEmpty(),
                endDateFormatted.orEmpty(),
        )
    }

    private fun getFormattedCheckingInOutTime(label: String, time: String) =
            label.plus(StringConstants.SPACE_STRING).plus(time).plus(
                    StringConstants.NEW_LINE_SINGLE
            )

    /**
     * Formats the period of stay
     *
     * Sample output
     * --------------
     * Wednesday, November 29, 2020 to Thursday, September 30, 2021
     *
     * @param startDate reservation start date
     * @param endDate reservation end date
     * */
    private fun getFormattedPeriodOfStayInfo(startDate: String, endDate: String) =
            dateResolver.periodOfStayFormatter(startDate, endDate)

    /**
     * Formats the property details
     *
     * Sample output
     * --------------
     * HOTEL
     * AC Hotel
     * Washington DC Convention Center
     * 601 K Street NW, Washington, DC, USA
     * +1 (202) 921-6900
     *
     *
     * @param propertyName the property name
     * @param propertyAddress the property address
     * @param propertyPhoneNumber the property contact number
     * @param propertyMarshaCode the property marsha code
     * */
    private fun getFormattedPropertyInfo(
            propertyName: String,
            propertyAddress: String,
            propertyPhoneNumber: String,
            isSharingMessage: Boolean
    ): String {
        val formattedPropertyHeader = if (isSharingMessage.not()) {
            StringConstants.NEW_LINE_SINGLE.plus(
                    contentResolver.getString(
                            R.string.RESERVATION_SHARE_TEXT_HOTEL_DETAILS_TITLE
                    ).uppercase(Locale.getDefault())
            )
        } else {
            ""
        }
        val formattedPropertyName = StringConstants.NEW_LINE_SINGLE.plus(propertyName)
                .plus(StringConstants.NEW_LINE_SINGLE)
        val formattedPropertyAddress = propertyAddress.plus(StringConstants.NEW_LINE_SINGLE)
        val formattedPropertyPhoneNumber = propertyPhoneNumber.plus(StringConstants.NEW_LINE_SINGLE)

        return "$formattedPropertyHeader$formattedPropertyName$formattedPropertyAddress$formattedPropertyPhoneNumber"
    }

    /**
     * Generates a link to complete the booking in browser, filling in the user's selections for:
     *
     * @param propertyCode
     * @param brandCode: used to add necessary query params for Ritz specific properties
     * @param stayDates
     * @param numberOfRooms
     * @param numberOfGuests
     *
     * Used:
     *      (1) when a user is trying to booking with points with an insufficient
     *          amount of points for an upcoming (within 30 days) reservation
     *      (2) for booking points redemption with cash upgrade
     *
     * ex. http://www.marriott.com/reservation/availabilitySearch.mi?numberOfRooms=1
     *      &propertyCode=SFODT&numberOfGuests=1&groupCode=%26&isSearch=false
     *      &isRateCalendar=false&useRewardsPoints=true&toDate=12%2F07%2F2021
     *      &clusterCode=%26&fromDate=12%2F06%2F2021&stop_mobi=yes&incentiveType=false
     *      &isFlexibleDateSearchRateDisplay=false&incentiveType_Number=%26&corporateCode=mrw
     *      &flexibleDateLowestRateDate=%26&flexibleDateLowestRateMonth=%26
     */
    suspend fun generateLinkToBookingInBrowser(
            propertyCode: String? = null,
            brandCode: String? = null,
            stayDates: Pair<Long, Long>? = null,
            numberOfRooms: Int? = null,
            numberOfGuests: Int? = null
    ): String {
        val builder = Uri.parse(configRepository.config().first().baseUrl).buildUpon()
                .appendPath(StringConstants.RESERVATION)
                .appendPath(StringConstants.AVAILABILITY_SEARCH_MI)

        numberOfRooms?.let {
            builder.appendQueryParameter(StringConstants.NUMBER_OF_ROOMS, it.toString())
        }
        propertyCode?.let {
            builder.appendQueryParameter(StringConstants.PROPERTY_CODE, it.uppercase(Locale.ROOT))
        }
        numberOfGuests?.let {
            builder.appendQueryParameter(StringConstants.NUMBER_OF_GUESTS, it.toString())
        }

        builder.appendQueryParameter(StringConstants.GROUP_CODE, StringConstants.AMPERSAND)
                .appendQueryParameter(StringConstants.IS_SEARCH, false.toString())
                .appendQueryParameter(StringConstants.IS_RATE_CALENDAR, false.toString())
                .appendQueryParameter(StringConstants.USE_REWARDS_POINTS, true.toString())

        stayDates?.let {
            builder.appendQueryParameter(
                StringConstants.TO_DATE,
                                         urlDateFormatter.formatMs(it.second)
            )
                    .appendQueryParameter(StringConstants.CLUSTER_CODE, StringConstants.AMPERSAND)
                    .appendQueryParameter(
                        StringConstants.FROM_DATE,
                                          urlDateFormatter.formatMs(it.first)
                    )
        }

        if (MainApplication.instance.brandInfo.shouldShowRitzContent(brandCode)) {
            builder.appendQueryParameter(StringConstants.SCID, StringConstants.AMPERSAND)
                    .appendQueryParameter(StringConstants.CORPORATE_CODE, StringConstants.AMPERSAND)
                    .appendQueryParameter(StringConstants.PID, StringConstants.AMPERSAND)
        } else {
            builder.appendQueryParameter(StringConstants.STOP_MOBI, "yes")
                    .appendQueryParameter(StringConstants.INCENTIVE_TYPE, false.toString())
                    .appendQueryParameter(StringConstants.IS_FLEXIBLE_DATE_SEARCH, false.toString())
                    .appendQueryParameter(
                        StringConstants.INCENTIVE_TYPE_NUMBER,
                                          StringConstants.AMPERSAND
                    )
                    .appendQueryParameter(StringConstants.CORPORATE_CODE, CODE_POINTS)
                    .appendQueryParameter(
                        StringConstants.FLEXIBLE_DATE_LOWEST_RATE_DATE,
                                          StringConstants.AMPERSAND
                    )
                    .appendQueryParameter(
                        StringConstants.FLEXIBLE_DATE_LOWEST_RATE_MONTH,
                                          StringConstants.AMPERSAND
                    )
        }

        return builder.build().toString()
    }

    /**
     * Get grand total text for the summary of charges section on the reservation details page
     *
     * @param totalAmount amounts grand total
     * @param pointsTotal points grand total
     * @param isRedemption whether this reservation uses points or not
     *
     * @return total string value
     */
    fun getGrandTotalText(
        totalAmount: RatePrice,
        pointsTotal: RatePointsPrice?,
        isRedemption: Boolean
    ): String {
        val amountString = totalAmount.getFormattedDisplay(decimalFormatter)
        val onlyCash = !isRedemption && totalAmount.originValue > 0

        return if (onlyCash) {
            amountString
        } else {
            val pointsSuffix = contentResolver.getString(
                    R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE
            )
            val totalPoints = pointsTotal?.points.getOrDefault()
            val pointsString = totalPoints.getFormattedPointsDisplay(
                decimalFormatterBigNumber,
                pointsSuffix
            )
            listOfNotNull(
                    pointsString.takeIf { it.isNotEmpty() },
                    amountString.takeIf { totalAmount.originValue > 0 }
            ).joinToString("${NEW_LINE_SINGLE}+")
        }
    }

    /**
     * Method used to create the RoomReservationMetadata needed in the ReservationConfirmationModel,
     * and sorts its elements by ascending confirmation number
     *
     * Used to hold onto data specific to individual sleepingRooms in a reservation.
     * Used for both Single-Room Bookings (SRB) and Multi-Room Bookings (MRB).
     *
     * @param confirmationNumber he confirmation information returned by the API when booking a trip.
     * @param itemIds a list of room ids used for multi points room deduction requests
     *  for single room reservations this list is null / empty. RoomReservationMetadata will map on itemId
     * @param reservationRevisionNumber starts at 1 - on a specific room, used for modify
     */
    fun makeRoomReservationMetadata(
            confirmationNumber: String,
            itemIds: List<String>,
            migratedTripIdByTripId: Map<String, String>,
            reservationRevisionNumber: Int
    ): List<RoomReservationMetadata> {
        return itemIds.map { id ->
            RoomReservationMetadata(
                    itemId = id,
                    confirmationNumber = confirmationNumber,
                    migratedConfirmationNumber = migratedTripIdByTripId[confirmationNumber],
                    reservationRevisionNumber = reservationRevisionNumber
            )
        }.sortedBy { it.confirmationNumber }
    }

    /**
     * Method used to convert a DTT response status into an Api Error
     */
    fun toApiError(responseStatus: AndroidDttResponseStatus): ApiError =
            ApiError(
                    message = responseStatus.errors?.firstOrNull()?.message,
                    code = responseStatus.errors?.firstOrNull()?.code,
                    httpStatus = responseStatus.httpStatus
            )

    /**
     * Checks the MRT_EMAIL_CONFIRMATION_INDICATOR FF and if isRedemption booking
     * Has the following scenarios:
     * If is redemption and FF is false, then send false
     * If is redemption and FF is true, then send true
     * If NOT redemption and FF is true or false, then send true
     */
    suspend fun getEmailNotificationPreference(
            isRedemption: Boolean,
            featureFlagRepository: FeatureFlagRepository
    ): Boolean {
        val isSendEmailIndicatorOn = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_EMAIL_CONFIRMATION_INDICATOR
        )
        return isSendEmailIndicatorOn || !isRedemption
    }

    /**
     * Gets the email address of the user
     * Assign alt email address if not empty, otherwise assign main email address
     * @param booking - Booking Model
     */
    suspend fun getEmailAddress(
            booking: BookingModel,
            authManager: AuthManager,
            userRepository: UserRepository
    ): String? =
            booking.reservation.temporaryGuestInfo?.let { temporaryGuestInfo ->
                temporaryGuestInfo.alternateEmailAddress ?: temporaryGuestInfo.emailAddress
            } ?: if (authManager.isUserSignedIn()) {
                userRepository.userInfo.observeUser()
                        .filterTerminalValues().first()
                        .value()?.emails?.primaryOrFirst()?.emailAddress
            } else {
                null
            }
}
