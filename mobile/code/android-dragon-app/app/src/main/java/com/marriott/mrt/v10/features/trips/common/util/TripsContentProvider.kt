package com.marriott.mrt.v10.features.trips.common.util

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.joinWithNewLines
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.getWelcomeGiftMessage
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPastCutOffForNUA
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isWelcomeGiftEligible
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.isDomestic
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for Trips dealing with content resolver.
 */
@Singleton
class TripsContentProvider @Inject constructor(
        val contentResolver: MRTContentResolver,
        val dateResolver: MRTDateResolver
) {
    /**
     * Creates the reservation stay date and nights line item, e.g. "October 25-27, 2 Nights".
     * @param startDate the start date of the trip.
     * @param endDate the end date of the trip.
     * @param lengthOfStay the length of the reservation.
     */
    fun getStayDateAndNights(
            startDate: String,
            endDate: String,
            lengthOfStay: Int,
    ): String {
        val numOfNights = contentResolver.getQuantityString(
                R.plurals.TRIPS_STAY_NIGHT_LABEL,
                lengthOfStay,
                lengthOfStay
        )
        val stayDate = dateResolver.stayDateFormatter(startDate, endDate)
        return when {
            stayDate.isNotEmpty() -> "$stayDate $numOfNights"
            else -> numOfNights
        }
    }

    /**
     * Creates the reservation stay dates and nights line item for check in refresh e.g "Dec 1 - 3 • 2 Nights"
     * @param startDate the start date of the trip.
     * @param endDate the end date of the trip.
     * @param lengthOfStay the length of the reservation
     */
    fun getStayDateAndNightsBulleted(
            startDate: String,
            endDate: String,
            lengthOfStay: Int
    ): String {
        val numOfNights = contentResolver.getQuantityString(
                R.plurals.TRIPS_NIGHTS_PLURAL,
                lengthOfStay
        )
        val stayDate = dateResolver.stayDateFormatter(startDate, endDate)
        return when {
            stayDate.isNotEmpty() -> "$stayDate • $lengthOfStay $numOfNights"
            else -> numOfNights
        }
    }

    /**
     * Creates the reservation number of rooms and guests line item, e.g. "1 Room, 1 Guest".
     *
     * @param numberOfRooms the number of booked rooms
     * @param numberInParty the number of guests in party
     */
    fun getReservationDetails(
            numberOfRooms: Int,
            numberInParty: Int,
    ) = getRoomsGuestsAndPetsLabel(
            rooms = numberOfRooms,
            guests = numberInParty
    )

    /**
     * function to format the text for upcoming stay
     * @param title  header to show in message
     * @param propertyInfoModel property details info
     * @param startDate booking start date
     * @param endDate booking end date
     */
    fun buildShareReservationDetails(
            title: Int,
            guest: TripsPrimaryGuestInfo?,
            propertyInfoModel: PropertyInfoModel,
            startDate: String,
            endDate: String,
            isBypassInterruptEnabled: Boolean,
            onSharingCallback: (String, String, String, String) -> Unit
    ) {
        val formattedReservationShareTitle = contentResolver.getString(title)

        val guestTitle = contentResolver.getString(
                R.string.RESERVATION_SHARE_TEXT_GUEST_TITLE
        ).uppercase()
        val guestName =
                "${guest?.firstName.orEmpty().titleCase()} ${guest?.lastName.orEmpty().titleCase()}"
        val formattedGuestInfo = """$guestTitle
            |$guestName
            """.trimMargin()

        val searchDateLabel = contentResolver.getString(
                R.string.SEARCH_DATES_LABEL
        ).uppercase(Locale.getDefault())

        val formattedPeriodOfStayInfo = """$searchDateLabel
            |${dateResolver.periodOfStayFormatter(startDate, endDate)}
        """.trimMargin()

        val formattedPropertyInfo = getFormattedPropertyInfo(
                header = contentResolver.getString(
                        R.string.RESERVATION_SHARE_TEXT_HOTEL_DETAILS_TITLE
                ).uppercase(),
                propertyName = propertyInfoModel.propertyName,
                propertyAddress = propertyInfoModel.fullAddress(),
                propertyPhoneNumber = propertyInfoModel.phones.firstOrNull().orEmpty(),
        )

        val message = listOf(
                formattedReservationShareTitle,
                formattedGuestInfo,
                formattedPeriodOfStayInfo,
                formattedPropertyInfo
        ).joinWithNewLines(2)

        ActionableSharingUtils.appendBranchIOUrlAndShareMessage(
                title = formattedReservationShareTitle,
                contentDescription = message,
                contentImageUrl = propertyInfoModel.getPrimaryImage()?.imageUrl.orEmpty(),
                propertyCode = propertyInfoModel.propertyCode,
                isBypassInterruptEnabled = isBypassInterruptEnabled,
                onSharingCallback = onSharingCallback,
                emailSubject = propertyInfoModel.propertyName
        )
    }

    /**
     * Formats the room and guests details
     *
     * Sample output
     * --------------
     * 1 Room, 1 Guest
     * 1 Room, 1 Guest, Pet(s)
     * 1 Room, 2 Guests
     * 1 Room, 2 Guests, Pet(s)
     * 2 Rooms, 1 Guest Per Room
     * 2 Rooms, 1 Guest Per Room, Pet(s)
     * 2 Rooms, 2 Guests Per Room
     * 2 Rooms, 2 Guests Per Room, Pet(s)
     *
     * @param rooms number of rooms
     * @param guests number of guests
     * @param isPetsIncluded boolean for pets included
     * @param context app context to get string resources
     * */
    fun getRoomsGuestsAndPetsLabel(
            rooms: Int,
            guests: Int,
            isPetsIncluded: Boolean = false,
            context: Context?
    ): String =
            mutableListOf<String>().apply {
                context?.resources?.let {
                    add(it.getQuantityString(R.plurals.ROOM_PLURAL, rooms, rooms))

                    if (rooms > 1) {
                        add(
                                it.getQuantityString(
                                        R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                                        guests,
                                        guests
                                )
                        )
                    } else {
                        add(it.getQuantityString(R.plurals.NUMBER_OF_GUESTS_PLURAL, guests, guests))
                    }

                    if (isPetsIncluded) {
                        add(it.getString(R.string.PETS_LABEL))
                    }
                }
            }.joinToString()

    /**
     * Formats the room and guests details
     *
     * Sample output
     * --------------
     * 1 Room, 1 Guest
     * 1 Room, 1 Guest, Pet(s)
     * 1 Room, 2 Guests
     * 1 Room, 2 Guests, Pet(s)
     * 2 Rooms, 1 Guest Per Room
     * 2 Rooms, 1 Guest Per Room, Pet(s)
     * 2 Rooms, 2 Guests Per Room
     * 2 Rooms, 2 Guests Per Room, Pet(s)
     *
     * @param rooms number of rooms
     * @param guests number of guests
     * @param isPetsIncluded boolean for pets included
     * */
    fun getRoomsGuestsAndPetsLabel(
            rooms: Int,
            guests: Int,
            isPetsIncluded: Boolean = false,
    ) =
            mutableListOf<String>().apply {
                add(contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, rooms, rooms))

                if (rooms > 1) {
                    add(
                            contentResolver.getQuantityString(
                                    R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                                    guests,
                                    guests
                            )
                    )
                } else {
                    add(
                            contentResolver.getQuantityString(
                                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                                    guests,
                                    guests
                            )
                    )
                }

                if (isPetsIncluded) {
                    add(contentResolver.getString(R.string.PETS_LABEL))
                }
            }.joinToString()

    /**
     * Formats the room and guests details
     *
     * Sample output
     * --------------
     * 1 Room, 1 Guest
     * 1 Room, 1 Guest, Pet(s)
     * 1 Room, 2 Guests
     * 1 Room, 2 Guests, Pet(s)
     * 2 Rooms, 2 Guests
     * 2 Rooms, 2 Guests, Pet(s)
     *
     * @param rooms number of rooms
     * @param guests number of guests
     * @param isPetsIncluded boolean for pets included
     * */
    fun getRoomsGuestsAndPetsShortLabel(
            rooms: Int,
            guests: Int,
            isPetsIncluded: Boolean = false,
    ) =
            mutableListOf<String>().apply {
                add(contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, rooms, rooms))

                add(
                        contentResolver.getQuantityString(
                                R.plurals.NUMBER_OF_GUESTS_PLURAL,
                                guests,
                                guests
                        )
                )

                if (isPetsIncluded) {
                    add(contentResolver.getString(R.string.PETS_LABEL))
                }
            }.joinToString()

    /**
     * Formats the property details
     *
     * Sample output
     * --------------
     * AC Hotel
     * Washington DC Convention Center
     * 601 K Street NW, Washington, DC, USA
     * +1 (202) 921-6900
     *
     * https://www.marriott.com/WASAE
     *
     * @param propertyName the property name
     * @param propertyAddress the property address
     * @param propertyPhoneNumber the property contact number
     * */
    private fun getFormattedPropertyInfo(
            header: String,
            propertyName: String,
            propertyAddress: String,
            propertyPhoneNumber: String = ""
    ): String = listOf(
            header,
            propertyName,
            propertyAddress,
            propertyPhoneNumber
    ).joinWithNewLines()

    /**
     * Returns the Welcome Gift Message based on if the user's eligibility and status.
     *
     */
    fun getWelcomeGiftMessage(
            tripDetails: TripDetailsModel,
            userRewards: UserRewardsModel,
            propertyInfo: PropertyInfoModel,
            configModel: ConfigModel,
            isWelcomeGiftMessageV2Enabled: Boolean
    ): String? = if (isWelcomeGiftEligible(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel
        )
    ) {
        configModel.getWelcomeGiftMessage(
                brandId = propertyInfo.brandCode.getOrDefault().uppercase(),
                currentLevelCode = userRewards.currentLevelCode,
                isResort = propertyInfo.isResort,
                isDomestic = propertyInfo.isDomestic(),
                contentResolver = contentResolver,
                isWelcomeGiftMessageV2Enabled = isWelcomeGiftMessageV2Enabled
        )
    } else {
        null
    }

    /**
     * Returns appropriate text for unable to modify reservation based on NUA status and cutoff time
     * @param nuaStatus - nuaStatus for the trip
     * @param propertyTimezone - property timezone for the trip
     * @param startDateString - start date for the trip
     * @return appropriate error message if NUA is approved or pending and within cutoff time else
     * null -indicating the trip can be modified
     */
    fun getUnableToModifyReservationTextForNUA(
            nuaStatus: NUATripStatus,
            propertyTimezone: TimeZone?,
            startDateString: String
    ): String? {
        return when (nuaStatus) {
            /*************
            B4 or after 2pm you can't move forward if guaranteed
            After 2pm ask again later if pending or requested
            After 2pm and denied proceed i.e return null
             *************/
            NUATripStatus.APPROVED -> contentResolver.getString(
                    R.string.NUA_REQUESTED_CONFIRMED_NON_MODIFIABLE
            )

            NUATripStatus.PENDING -> {
                if (isPastCutOffForNUA(propertyTimezone, startDateString)) {
                    contentResolver.getString(R.string.NUA_REQUESTED_TEMPORARY_NON_MODIFIABLE)
                } else {
                    null
                }

            }

            else -> null
        }
    }

    /**
     * Returns the appropriate cancel body text based on NUA status
     *
     * @param nuaTripStatus the trip's current NUA status
     * @param startDateString the trip's start date
     * @param timeZone the time zone of the property
     * @param multiRoom whether the reservation is a multi room
     * @return the string to be used for the body of a cancellation dialog
     */
    fun getCancelReservationAlertBody(
            nuaTripStatus: NUATripStatus?,
            startDateString: String?,
            timeZone: TimeZone?,
            multiRoom: Boolean
    ): String {
        return when {
            nuaTripStatus == NUATripStatus.APPROVED -> contentResolver.getString(
                    R.string.NUA_CANCEL_FORFEIT
            )

            nuaTripStatus == NUATripStatus.PENDING && startDateString?.let {
                isPastCutOffForNUA(timeZone, it)
            } == true -> contentResolver.getString(R.string.NUA_CANCEL_FORFEIT)

            nuaTripStatus == NUATripStatus.PENDING -> contentResolver.getString(
                    R.string.NUA_CANCEL_BODY
            )

            multiRoom -> contentResolver.getString(R.string.CANCEL_MULTI_ROOM_TRIP_BODY)
            else -> contentResolver.getString(R.string.CANCEL_TRIP_BODY)
        }
    }

    /**
     * Returns the appropriate cancel title text based on NUA status
     *
     * @param nuaTripStatus the trip's current NUA status
     * @return the string to be used for the title of a cancellation dialog
     */
    fun getCancelReservationAlertTitle(
            nuaTripStatus: NUATripStatus?
    ): String {
        return if (nuaTripStatus == NUATripStatus.APPROVED || nuaTripStatus == NUATripStatus.PENDING) {
            contentResolver.getString(R.string.CANCEL_TRIP_BODY)
        } else {
            contentResolver.getString(R.string.CANCEL_TRIP_TITLE)
        }
    }

    /**
     * Formats the Guests and Nights details
     *
     * Sample output
     * --------------
     * 1 Guest, 1 Night
     * 2 Guests, 1 Night
     * 1 Guest, 2 Nights
     * 2 Guests, 2 Nights
     *
     * @param guests number of guests
     * @param lengthOfStay the trip's length of stay.
     * */
    fun getGuestsAndNightsLabel(
            guests: Int,
            lengthOfStay: Int
    ) =
            mutableListOf<String>().apply {
                add(
                        contentResolver.getQuantityString(
                                R.plurals.NUMBER_OF_GUESTS_PLURAL,
                                guests,
                                guests
                        )
                )
                add(
                        contentResolver.getQuantityString(
                                R.plurals.CAPITAL_NIGHTS_PLURAL,
                                lengthOfStay,
                                lengthOfStay
                        )
                )
            }.joinToString()

    /**
     * Returns the appropriate string for customize your stay CTA
     *
     * @param nonRoomProductsSelected the trip's selected non room products
     */
    fun mapNrpToBulletedString(
            nonRoomProductsSelected: List<NonRoomProduct>?
    ): String? =
            nonRoomProductsSelected?.mapNotNull {
                NonRoomProductTypeEnum.getByInventoryTypeCode(
                        it.inventoryTypeCode
                )?.titleResId?.let { contentResolver.getString(it) }
            }?.distinct()?.joinToString(" • ")

    /**
     * Returns the appropriate message for the modify reservation dialog.
     *
     * @param isGroupReservation - if the reservation is a group reservation
     * @param hasNonRoomProducts - if there is non room products attached to the reservation
     */
    fun modifyReservationDialogBody(
            isGroupReservation: Boolean,
            hasNonRoomProducts: Boolean
    ): String = if (isGroupReservation) {
        contentResolver.getString(R.string.CONTACT_PROPERTY_TO_MODIFY_RESERVATION)
    } else {
        val body = contentResolver.getString(R.string.MODIFY_RESERVATION_CONFIRMATION_DIALOG_BODY)
        if (hasNonRoomProducts) {
            "$body\n\n${contentResolver.getString(R.string.NRP_CUSTOMIZATIONS_DIALOG_TEXT)}"
        } else {
            body
        }
    }

    /**
     * Returns trips count down label to be displayed
     */
    fun getTripsCountDownLabel(tripStartDate: String): String? {
        val currentDate = LocalDate.now()
        val startDate = LocalDate.parse(tripStartDate)
        val daysDifference = ChronoUnit.DAYS.between(currentDate, startDate)
        val totalMonths = ChronoUnit.MONTHS.between(currentDate, startDate)
        val weeks = ChronoUnit.WEEKS.between(currentDate, startDate)

        return when {
            // Trip date is in the past
            daysDifference < 0 -> null

            totalMonths > 0 -> {
                val monthLabel = contentResolver.getQuantityString(
                        R.plurals.TRIPS_COUNT_DOWN_LABEL_MONTHS,
                        totalMonths.toInt(),
                        totalMonths.toInt()
                )
                monthLabel
            }

            weeks > 0 -> {
                val weeksLabel = contentResolver.getQuantityString(
                        R.plurals.TRIPS_COUNT_DOWN_LABEL_WEEKS,
                        weeks.toInt(),
                        weeks.toInt()
                )
                weeksLabel
            }

            daysDifference > 0 -> {
                val daysLabel = contentResolver.getQuantityString(
                        R.plurals.TRIPS_COUNT_DOWN_LABEL_DAYS,
                        daysDifference.toInt(),
                        daysDifference.toInt()
                )
                daysLabel
            }

            daysDifference.toInt() == 0 -> contentResolver.getString(R.string.GENERAL_TODAY_LABEL)

            else -> null
        }
    }

}
