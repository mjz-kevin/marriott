package com.marriott.mrt.v10.features.trips.common.util.trip_utils

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.WelcomeGiftMessages
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelCode
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.TimeZone

class TripsContentProviderTest : MarriottBaseTest() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)

    private lateinit var tripDetails: TripDetailsModel
    private lateinit var userRewards: UserRewardsModel
    private lateinit var propertyInfo: PropertyInfoModel
    private lateinit var configModel: ConfigModel

    val tripsContentProvider = TripsContentProvider(
            contentResolver = contentResolver,
            dateResolver = dateResolver
    )

    companion object {
        private const val PROPERTY_CODE = "WASBD"
        private const val BRAND_CODE = BrandConstants.BRAND_MC
    }

    @Before
    override fun setup() {
        super.setup()

        propertyInfo = FakeModels.propertyInfoModel(
                brandCode = BRAND_CODE,
                propertyCode = PROPERTY_CODE,
                participatesInRewardsProgram = true
        )

        userRewards = FakeModels.userRewardsModel(currentLevelCode = LevelCode.PLATINUM)

        tripDetails = FakeModels.tripDetailsMock(isOTA = false)

        configModel = FakeModels.configModel(
                noWelcomeGiftBrands = listOf("AR", "AC", "BG", "BR"),
                noRewardsParticipationProperties = listOf("ASERA,STTRS,SFORF,RNORT"),
                noEliteGiftUpgradeProperties = listOf("ASERA,STTRS,SFORF,RNORT")
        )
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `Given getStayDateAndNights is called with valid startDate, endDate and lengthOFStay then correct string is returned`() {
        val startDate = "2025-02-26"
        val endDate = "2025-02-27"
        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_STAY_NIGHT_LABEL,
                    1,
                    1
            )
        } returns "(1 Night)"

        every {
            dateResolver.stayDateFormatter(startDate, endDate)
        } returns "Feb 26-27"

        val result = tripsContentProvider.getStayDateAndNights(
              startDate = startDate,
              endDate = endDate,
              lengthOfStay = 1
        )
        result isEqualTo "Feb 26-27 (1 Night)"
    }

    @Test
    fun `Given getStayDateAndNights is called with empty startDate, endDate and lengthOFStay then correct string is returned`() {
        val startDate = ""
        val endDate = ""
        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_STAY_NIGHT_LABEL,
                    0
            )
        } returns ""

        every {
            dateResolver.stayDateFormatter(startDate, endDate)
        } returns "Dec 31"

        val result = tripsContentProvider.getStayDateAndNights(
                startDate = startDate,
                endDate = endDate,
                lengthOfStay = 0
        )
        result isEqualTo "Dec 31 "
    }

    @Test
    fun `Given getRoomsGuestsAndPetsLabel is called with 1 Room, 1 Guest and No Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 1, 1)
        } returns "1 Room"
        every {
            contentResolver.getQuantityString(
                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest"
        val result = tripsContentProvider.getRoomsGuestsAndPetsLabel(
                1,
                1,
                false
        )
        result isEqualTo "1 Room, 1 Guest"
    }

    @Test
    fun `Given getReservationDetails is called with 1 Room, 1 Guest and No Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 1, 1)
        } returns "1 Room"
        every {
            contentResolver.getQuantityString(
                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest"
        val result = tripsContentProvider.getReservationDetails(
                1,
                1
        )
        result isEqualTo "1 Room, 1 Guest"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsLabel is called with 2 Rooms, 1 Guest and No Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 2, 2)
        } returns "2 Rooms"
        every {
            contentResolver.getQuantityString(
                    R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest Per Room"
        val result = tripsContentProvider.getRoomsGuestsAndPetsLabel(
                2,
                1,
                false
        )
        result isEqualTo "2 Rooms, 1 Guest Per Room"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsLabel is called with 2 Rooms, 1 Guest and with Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 2, 2)
        } returns "2 Rooms"

        every {
            contentResolver.getQuantityString(
                    R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest Per Room"

        every {
            contentResolver.getString(R.string.PETS_LABEL)
        } returns "Pet(s)"

        val result = tripsContentProvider.getRoomsGuestsAndPetsLabel(
                2,
                1,
                true
        )

        result isEqualTo "2 Rooms, 1 Guest Per Room, Pet(s)"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsLabel is called with 2 Rooms, 2 Guests and No Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 2, 2)
        } returns "2 Rooms"
        every {
            contentResolver.getQuantityString(
                    R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                    2,
                    2
            )
        } returns "2 Guests Per Room"
        val result = tripsContentProvider.getRoomsGuestsAndPetsLabel(
                2,
                2,
                false
        )
        result isEqualTo "2 Rooms, 2 Guests Per Room"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsLabel is called with 2 Rooms, 2 Guests and with Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 2, 2)
        } returns "2 Rooms"
        every {
            contentResolver.getQuantityString(
                    R.plurals.GUESTS_PER_ROOM_LONG_PLURAL,
                    2,
                    2
            )
        } returns "2 Guests Per Room"
        every {
            contentResolver.getString(R.string.PETS_LABEL)
        } returns "Pet(s)"

        val result = tripsContentProvider.getRoomsGuestsAndPetsLabel(
                2,
                2,
                true
        )
        result isEqualTo "2 Rooms, 2 Guests Per Room, Pet(s)"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsShortLabel is called with 1 Room, 1 Guest and no Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 1, 1)
        } returns "1 Room"
        every {
            contentResolver.getQuantityString(
                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest"

        val result = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                1,
                1,
                false
        )
        result isEqualTo "1 Room, 1 Guest"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsShortLabel is called with 1 Room, 1 Guest and with Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 1, 1)
        } returns "1 Room"
        every {
            contentResolver.getQuantityString(
                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                    1,
                    1
            )
        } returns "1 Guest"
        every {
            contentResolver.getString(R.string.PETS_LABEL)
        } returns "Pet(s)"

        val result = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                1,
                1,
                true
        )
        result isEqualTo "1 Room, 1 Guest, Pet(s)"
    }

    @Test
    fun `Given getRoomsGuestsAndPetsShortLabel is called with 2 Rooms, 2 Guests and no Pets then correct string is returned`() {
        every {
            contentResolver.getQuantityString(R.plurals.ROOM_PLURAL, 1, 1)
        } returns "2 Rooms"
        every {
            contentResolver.getQuantityString(
                    R.plurals.NUMBER_OF_GUESTS_PLURAL,
                    1,
                    1
            )
        } returns "2 Guests"

        val result = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                1,
                1,
                false
        )
        result isEqualTo "2 Rooms, 2 Guests"
    }

    @Test
    fun `Given getUnableToModifyReservationTextForNUA is called with NUAStatus is Approved then correct string is returned`() {
        every {
            contentResolver.getString(R.string.NUA_REQUESTED_CONFIRMED_NON_MODIFIABLE)
        } returns "This info can’t be modified because your Nightly Upgrade Award request has already been confirmed."

        val result = tripsContentProvider.getUnableToModifyReservationTextForNUA(
                NUATripStatus.APPROVED,
                TimeZone.getDefault(),
                "2025-06-26"
        )
        result isEqualTo "This info can’t be modified because your Nightly Upgrade Award request has already been confirmed."
    }

    @Test
    fun `Given getUnableToModifyReservationTextForNUA is called with NUAStatus is Pending then correct string is returned`() {
        mockkObject(TripUtils)
        every {
            TripUtils.isPastCutOffForNUA(any(), any())
        } returns true
        every {
            contentResolver.getString(R.string.NUA_REQUESTED_TEMPORARY_NON_MODIFIABLE)
        } returns "This reservation can't be modified because your Nightly Upgrade Award request is in progress."

        val result = tripsContentProvider.getUnableToModifyReservationTextForNUA(
                NUATripStatus.PENDING,
                TimeZone.getDefault(),
                "2025-06-26"
        )
        result isEqualTo "This reservation can't be modified because your Nightly Upgrade Award request is in progress."
    }

    @Test
    fun `Given getCancelReservationAlertBody is called with NUAStatus is Approved then correct string is returned`() {
        every {
            contentResolver.getString(R.string.NUA_CANCEL_FORFEIT)
        } returns "Upgrade Awards will be forfeited."

        val result = tripsContentProvider.getCancelReservationAlertBody(
                nuaTripStatus = NUATripStatus.APPROVED,
                startDateString = "2025-06-26",
                timeZone = TimeZone.getDefault(),
                multiRoom = false
        )
        result isEqualTo "Upgrade Awards will be forfeited."
    }

    @Test
    fun `Given getCancelReservationAlertBody is called with NUAStatus is Pending then correct string is returned`() {
        mockkObject(TripUtils)
        every {
            TripUtils.isPastCutOffForNUA(any(), any())
        } returns true
        every {
            contentResolver.getString(R.string.NUA_CANCEL_FORFEIT)
        } returns "Upgrade Awards will be forfeited."

        val result = tripsContentProvider.getCancelReservationAlertBody(
                nuaTripStatus = NUATripStatus.PENDING,
                startDateString = "2025-06-26",
                timeZone = TimeZone.getDefault(),
                multiRoom = false
        )
        result isEqualTo "Upgrade Awards will be forfeited."
    }

    @Test
    fun `Given getCancelReservationAlertBody is called with NUAStatus is Pending and is not past cut off then correct string is returned`() {
        mockkObject(TripUtils)
        every {
            TripUtils.isPastCutOffForNUA(any(), any())
        } returns false
        every {
            contentResolver.getString(R.string.NUA_CANCEL_BODY)
        } returns "Are you sure you want to cancel this upgrade request?"

        val result = tripsContentProvider.getCancelReservationAlertBody(
                nuaTripStatus = NUATripStatus.PENDING,
                startDateString = "2025-06-26",
                timeZone = TimeZone.getDefault(),
                multiRoom = false
        )
        result isEqualTo "Are you sure you want to cancel this upgrade request?"
    }

    @Test
    fun `Given getCancelReservationAlertBody is called for a multi-room reservation then correct string is returned`() {
        every {
            contentResolver.getString(R.string.CANCEL_MULTI_ROOM_TRIP_BODY)
        } returns "Are you sure you want to cancel all rooms in this reservation\\?"

        val result = tripsContentProvider.getCancelReservationAlertBody(
                nuaTripStatus = NUATripStatus.NO_NUA,
                startDateString = "2025-06-26",
                timeZone = TimeZone.getDefault(),
                multiRoom = true
        )
        result isEqualTo "Are you sure you want to cancel all rooms in this reservation\\?"
    }

    @Test
    fun `Given getCancelReservationAlertBody is called for a single room reservation with NO-NUA then correct string is returned`() {
        every {
            contentResolver.getString(R.string.CANCEL_TRIP_BODY)
        } returns "Are you sure you want to cancel this reservation\\?"

        val result = tripsContentProvider.getCancelReservationAlertBody(
                nuaTripStatus = NUATripStatus.NO_NUA,
                startDateString = "2025-06-26",
                timeZone = TimeZone.getDefault(),
                multiRoom = false
        )
        result isEqualTo "Are you sure you want to cancel this reservation\\?"
    }

    @Test
    fun `Given getCancelReservationAlertTitle is called NUA Approved then correct string is returned`() {
        every {
            contentResolver.getString(R.string.CANCEL_TRIP_BODY)
        } returns "Are you sure you want to cancel this reservation\\?"

        val result = tripsContentProvider.getCancelReservationAlertTitle(NUATripStatus.APPROVED)
        result isEqualTo "Are you sure you want to cancel this reservation\\?"
    }

    @Test
    fun `Given getCancelReservationAlertTitle is called for NO NUA Status then correct string is returned`() {
        every {
            contentResolver.getString(R.string.CANCEL_TRIP_TITLE)
        } returns "Cancel Your Reservation\\?"

        val result = tripsContentProvider.getCancelReservationAlertTitle(NUATripStatus.NO_NUA)
        result isEqualTo "Cancel Your Reservation\\?"
    }

    /**
     * Unit tests for [TripsContentProvider.getWelcomeGiftMessage]
     */
    @Test
    fun `Given welcome gift is not eligible, then welcome gift message is null`() {
        mockWelcomeGiftEligibilityCheck(isEligible = false)

        val result = tripsContentProvider.getWelcomeGiftMessage(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel,
                isWelcomeGiftMessageV2Enabled = true
        )
        result isEqualTo null
    }

    @Test
    fun `Given gold member is eligible for welcome gift of 250 points, then correct welcome gift message is returned`() {
        mockWelcomeGiftEligibilityCheck()
        every {
            contentResolver.getStringArray(R.array.config_locale_codes)
        } returns arrayOf("_en", "")

        userRewards = userRewards.copy(currentLevelCode = LevelCode.GOLD)
        propertyInfo = propertyInfo.copy(brandCode = BrandConstants.BRAND_AR, isResort = false)
        configModel = configModel.copy(
                welcomeGiftMessagesV2 = WelcomeGiftMessages(
                        welcomeGiftMessageKeys = mapOf("AR_Gold_NonResort" to "Benefits250"),
                        welcomeGiftMessageStrings = mapOf(
                                "Benefits250" to "Enjoy a welcome gift of 250 points."
                        )
                )
        )

        val result = tripsContentProvider.getWelcomeGiftMessage(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel,
                isWelcomeGiftMessageV2Enabled = true
        )
        result isEqualTo "Enjoy a welcome gift of 250 points."
    }

    @Test
    fun `Given platinum member is eligible for welcome gift of 500 points or a food and beverage offering, then correct welcome gift message is returned`() {
        mockWelcomeGiftEligibilityCheck()
        every {
            contentResolver.getStringArray(R.array.config_locale_codes)
        } returns arrayOf("_en", "")

        userRewards = userRewards.copy(currentLevelCode = LevelCode.PLATINUM)
        propertyInfo = propertyInfo.copy(brandCode = BrandConstants.BRAND_AR, isResort = false)
        configModel = configModel.copy(
                welcomeGiftMessagesV2 = WelcomeGiftMessages(
                        welcomeGiftMessageKeys = mapOf("AR_Platinum_NonResort" to "Benefits500FB"),
                        welcomeGiftMessageStrings = mapOf(
                                "Benefits500FB" to "Enjoy a welcome gift of 500 points or a food " +
                                        "and beverage offering. If you prefer the food and beverage" +
                                        " offering, let us know when you arrive."
                        )
                )
        )

        val result = tripsContentProvider.getWelcomeGiftMessage(
                tripDetails = tripDetails,
                userRewards = userRewards,
                propertyInfo = propertyInfo,
                configModel = configModel,
                isWelcomeGiftMessageV2Enabled = true
        )
        result isEqualTo "Enjoy a welcome gift of 500 points or a food and beverage offering. " +
                "If you prefer the food and beverage offering, let us know when you arrive."
    }

    @Test
    fun `Given trip date is in past, then validate trip count label is null`() {
        val pastDate = LocalDate.now().minusDays(1).toString()
        val result = tripsContentProvider.getTripsCountDownLabel(pastDate)
        result isEqualTo null
    }

    @Test
    fun `Given trip start date is today, then validate trip count label is Today`() {
        val today = LocalDate.now().toString()
        every {
            contentResolver.getString(R.string.GENERAL_TODAY_LABEL)
        } returns "Today"
        val result = tripsContentProvider.getTripsCountDownLabel(today)
        result isEqualTo "Today"
    }

    @Test
    fun `Given trip start date is 3 days from current date, then validate trip count label is In 3 days`() {
        val futureDate = LocalDate.now().plusDays(3).toString()
        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_COUNT_DOWN_LABEL_DAYS,
                    3,
                    3
            )
        } returns "In 3 days"
        val result = tripsContentProvider.getTripsCountDownLabel(futureDate)
        result isEqualTo "In 3 days"
    }

    @Test
    fun `Given trip start date is 1 week from current date, then validate trip count label is In 1 week`() {
        val futureDate = LocalDate.now().plusWeeks(1).toString()

        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_COUNT_DOWN_LABEL_WEEKS,
                    1,
                    1
            )
        } returns "In 1 week"
        val result = tripsContentProvider.getTripsCountDownLabel(futureDate)
        result isEqualTo "In 1 week"
    }

    @Test
    fun `Given trip start date is 2 weeks from current date, then validate trip count label is In 2 weeks`() {
        val futureDate = LocalDate.now().plusWeeks(2).toString()

        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_COUNT_DOWN_LABEL_WEEKS,
                    2,
                    2
            )
        } returns "In 2 weeks"
        val result = tripsContentProvider.getTripsCountDownLabel(futureDate)
        result isEqualTo "In 2 weeks"
    }

    @Test
    fun `Given trip start date is 1 month from current date, then validate trip count label is In 1 month`() {
        val futureDate = LocalDate.now().plusMonths(1).toString()

        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_COUNT_DOWN_LABEL_MONTHS,
                    1,
                    1
            )
        } returns "In 1 month"
        val result = tripsContentProvider.getTripsCountDownLabel(futureDate)
        result isEqualTo "In 1 month"
    }

    @Test
    fun `Given trip start date is 2 months from current date, then validate trip count label is In 2 months`() {
        val futureDate = LocalDate.now().plusMonths(2).toString()

        every {
            contentResolver.getQuantityString(
                    R.plurals.TRIPS_COUNT_DOWN_LABEL_MONTHS,
                    2,
                    2
            )
        } returns "In 2 months"
        val result = tripsContentProvider.getTripsCountDownLabel(futureDate)
        result isEqualTo "In 2 months"
    }

    /**
     * Mocks [TripUtils.isWelcomeGiftEligible] to return [isEligible].
     */
    private fun mockWelcomeGiftEligibilityCheck(isEligible: Boolean = true) {
        mockkObject(TripUtils)
        every {
            TripUtils.isWelcomeGiftEligible(any(), any(), any(), any())
        } returns isEligible
    }

}
