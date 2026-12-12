package com.marriott.mrt.v10.features.trips.common.util.trip_utils

import com.marriott.mrt.R
import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.LateCheckoutDisabledPropertyModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsCreditCardModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findInUserCreditCards
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.branch.referral.util.CurrencyType
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.TimeZone

class TripUtilsTest : MarriottBaseTest() {

    companion object {
        private const val DEFAULT_PROPERTY_CODE = "BOJJI"
        private const val PROPERTY_CODE = "BOSLO"
    }

    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val gmtTimeZone: TimeZone = TimeZone.getTimeZone("GMT")
    private val startDateMockKey = "StartDate"
    private val endDateMockKey = "EndDate"

    @Before
    override fun setup() {
        super.setup()
        mockkObject(TripUtils)
        mockkObject(DeviceUtils)
        mockkObject(DateUtils)
        every {
            dateResolver.getDateFormatter(
                    R.string.API_DEFAULT_FORMAT
            )
        } returns SimpleDateFormat("yyyy-MM-dd")
        registerDefaultValue(HousekeepingSelection::class, HousekeepingSelection.NONE)
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `Given isRequestAdditionalService is called with categoryCode then validate categoryCode is TOWELS_CATEGORY`() {
        val categoryCode = "1.TOW"
        val result = TripUtils.isRequestAdditionalService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestAdditionalService is called with categoryCode then validate categoryCode is BATH_AMENITIES_CATEGORY`() {
        val categoryCode = "1.BAA"
        val result = TripUtils.isRequestAdditionalService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestAdditionalService is called with categoryCode then validate categoryCode is BEDDING_AND_PILLOW_CATEGORY`() {
        val categoryCode = "1.BAP"
        val result = TripUtils.isRequestAdditionalService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestAdditionalService is called with categoryCode then validate categoryCode is ROOM_AMENITIES_CATEGORY`() {
        val categoryCode = "1.ROA"
        val result = TripUtils.isRequestAdditionalService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestAdditionalService is called with invalid categoryCode then validate categoryCode is false`() {
        val categoryCode = "test"
        val result = TripUtils.isRequestAdditionalService(categoryCode)
        result isEqualTo false
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is HOUSEKEEPING_CATEGORY`() {
        val categoryCode = "1.HOU"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is VALET_CATEGORY`() {
        val categoryCode = "1.VAL"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is LUGGAGE_CATEGORY`() {
        val categoryCode = "1.LUA"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is WAKEUP_CALL_CATEGORY`() {
        val categoryCode = "1.WUC"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is CRIB_DELIVERY_CATEGORY`() {
        val categoryCode = "1.CRB"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is LAUNDRY_DRY_CLEANING_CATEGORY`() {
        val categoryCode = "1.LDC"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with categoryCode then validate categoryCode is SHOE_SHINE_CATEGORY`() {
        val categoryCode = "1.SHS"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given isRequestService is called with invalid categoryCode then validate categoryCode is false`() {
        val categoryCode = "test"
        val result = TripUtils.isRequestService(categoryCode)
        result isEqualTo false
    }

    @Test
    fun `Given isServiceRequest is called with categoryCode then validate any Service Requested`() {
        val categoryCode = "1.SHS"
        TripUtils.isRequestService(categoryCode)
        val result = TripUtils.isServiceRequest(categoryCode)
        result isEqualTo true
    }

    @Test
    fun `Given createMobileDiningURL is called then check createMobileDining URL is not null`() {
        registerDefaultValue(
                Status::class,
                Status.NONE
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        val result = TripUtils.createMobileDiningURL(
                tripDetails = defaultData<TripDetailsModel>().copy(
                        roomDetails = defaultData<TripsRoomDetailsModel>().copy(
                                roomNumber = "123"
                        )
                ),
                currentLevelCode = "",
                customerId = "",
                lastName = "",
                brandCode = "",
                trip = FakeModels.tripModel()

        )
        result isNotEqualTo null
    }

    @Test
    fun `Given createMobileDiningURL is called then check createMobileDining URL is null`() {
        val result = TripUtils.createMobileDiningURL(
                tripDetails = null,
                currentLevelCode = "",
                customerId = "",
                lastName = "",
                brandCode = "",
                trip = null

        )
        result isEqualTo null
    }

    @Test
    fun `Given isPropertyExcludedForOnity is called then check PropertyExcludedForOnity`() {
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)
        val result = PROPERTY_CODE.isPropertyExcludedForOnity(onityExclusionList)
        result isEqualTo false
    }

    @Test
    fun `Given isMobileDiningAvailable is called then validated it returned true`() {
        val lowerBoundCalendar = Calendar.getInstance().apply {
            add(Calendar.DATE, -1)
        }
        val upperBoundCalendar = Calendar.getInstance().apply {
            add(Calendar.HOUR, 11)
            add(Calendar.MINUTE, 0)
            add(Calendar.SECOND, 0)
        }

        every {
            dateResolver.genericDateTimeParse(any(), any(), any())?.toCalendar()
        } returns lowerBoundCalendar
        every {
            dateResolver.genericDateTimeParse(any(), "11:00:00", any())?.toCalendar()
        } returns upperBoundCalendar
        val result = TripUtils.isMobileDiningAvailable(
                startDate = "",
                endDate = "",
                tripDetails = FakeModels.tripDetailsMock(
                        isMobileDiningEnabled = true
                ),
                propertyInfo = defaultData<PropertyInfoModel>().copy(
                        timeZone = gmtTimeZone
                ),
                dateResolver = dateResolver
        )
        result isEqualTo true
    }

    @Test
    fun `Given isMobileDiningAvailable is called then validated it returned false`() {
        val result = TripUtils.isMobileDiningAvailable(
                startDate = "",
                endDate = "",
                tripDetails = FakeModels.tripDetailsMock(
                        isMobileDiningEnabled = false
                ),
                propertyInfo = defaultData<PropertyInfoModel>().copy(
                        timeZone = gmtTimeZone
                ),
                dateResolver = dateResolver
        )
        result isEqualTo false
    }

    @Test
    fun `Given isLateCheckoutEligible is called then validated it returned true`() {
        val result = TripUtils.isLateCheckoutEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER
                ),
                config = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        )
                )
        )
        result isEqualTo true
    }

    @Test
    fun `Given isLateCheckoutEligible is called then validated it returned false`() {
        val result = TripUtils.isLateCheckoutEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "SN",
                        participatesInRewardsProgram = false,
                        isResort = true
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER
                ),
                config = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        )
                )
        )
        result isEqualTo false
    }

    @Test
    fun `Given isPriorityLateCheckoutEligible is called then validated it returned false`() {
        val result = TripUtils.isPriorityLateCheckoutEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "SN",
                        participatesInRewardsProgram = false,
                        isResort = true
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER
                ),
                config = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        )
                )
        )
        result isEqualTo false
    }

    @Test
    fun `Given isPriorityLateCheckoutEligible is called then validated it returned true`() {
        val result = TripUtils.isPriorityLateCheckoutEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER
                ),
                config = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        )
                )
        )
        result isEqualTo true
    }

    @Test
    fun `Given isComplimentaryUpgradeEligible is called then validated it returned true`() {
        val result = TripUtils.isComplimentaryUpgradeEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                        currentLevelCode = "G"
                ),
                configModel = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        ),
                        noComplimentaryUpgradeBrands = listOf("TT"),
                        noRewardsParticipationProperties = listOf("AA"),
                        noComplimentaryUpgradeProperties = listOf("AA")
                )
        )

        result isEqualTo true
    }

    @Test
    fun `Given isComplimentaryUpgradeEligible is called then validated it returned false`() {
        val result = TripUtils.isComplimentaryUpgradeEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                        currentLevelCode = "X"
                ),
                configModel = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB"
                                )
                        ),
                        noComplimentaryUpgradeBrands = listOf("A1"),
                        noRewardsParticipationProperties = listOf("AA"),
                        noComplimentaryUpgradeProperties = listOf("AA")
                )
        )

        result isEqualTo false
    }

    @Test
    fun `Given isWelcomeGiftEligible is called then validated it returned true`() {
        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                        currentLevelCode = "G"
                ),
                configModel = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        ),
                        noComplimentaryUpgradeBrands = listOf("TT"),
                        noRewardsParticipationProperties = listOf("AA"),
                        noComplimentaryUpgradeProperties = listOf("AA")
                )
        )

        result isEqualTo true
    }

    @Test
    fun `Given isWelcomeGiftEligible is called then validated it returned false`() {
        val result = TripUtils.isWelcomeGiftEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "A1",
                        participatesInRewardsProgram = true,
                        isResort = false
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelType = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                        currentLevelCode = "X"
                ),
                configModel = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB"
                                )
                        ),
                        noComplimentaryUpgradeBrands = listOf("A1"),
                        noRewardsParticipationProperties = listOf("AA"),
                        noComplimentaryUpgradeProperties = listOf("AA")
                )
        )

        result isEqualTo false
    }

    @Test
    fun `Given isInStay is called with valid current date period then validate it returns true`() {
        val calendar = Calendar.getInstance()
        val startDateCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, -2)
        }
        val endDateCal = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 2)
        }

        every { dateResolver.stringToCalendar(startDateMockKey) } returns startDateCalendar
        every { dateResolver.stringToCalendar(endDateMockKey) } returns endDateCal

        val result = TripUtils.isInStay(
                startDate = startDateMockKey,
                endDate = endDateMockKey,
                dateResolver = dateResolver
        )

        result isEqualTo true
    }

    @Test
    fun `Given isInStay is called with future dates then validate it returns false`() {
        val calendar = Calendar.getInstance()
        val startDateCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 5)
        }
        val endDateCal = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        every { dateResolver.stringToCalendar(startDateMockKey) } returns startDateCalendar
        every { dateResolver.stringToCalendar(endDateMockKey) } returns endDateCal
        val result = TripUtils.isInStay(
                startDate = startDateMockKey,
                endDate = endDateMockKey,
                dateResolver = dateResolver
        )

        result isEqualTo false
    }

    @Test
    fun `Given isInStayExcludingStartDate is called with valid current day period then validated it returns true`() {
        val calendar = Calendar.getInstance()
        val startDateCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, -2)
        }
        val endDateCal = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        every { dateResolver.stringToCalendar(startDateMockKey) } returns startDateCalendar
        every { dateResolver.stringToCalendar(endDateMockKey) } returns endDateCal

        val result = TripUtils.isInStayExcludingStartDate(
                startDate = startDateMockKey,
                endDate = endDateMockKey,
                dateResolver = dateResolver
        )

        result isEqualTo true
    }

    @Test
    fun `Given isInStayExcludingStartDate is called with future days then validate it returns false`() {
        val calendar = Calendar.getInstance()
        val startDateCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 5)
        }
        val endDateCal = calendar.apply {
            add(Calendar.DAY_OF_YEAR, 10)
        }
        every { dateResolver.stringToCalendar(startDateMockKey) } returns startDateCalendar
        every { dateResolver.stringToCalendar(endDateMockKey) } returns endDateCal
        val result = TripUtils.isInStayExcludingStartDate(
                startDate = startDateMockKey,
                endDate = endDateMockKey,
                dateResolver = dateResolver
        )

        result isEqualTo false
    }

    @Test
    fun `Given isPastCutOffForNUA is called then validated it returned true`() {
        val result = TripUtils.isPastCutOffForNUA(
                propertyTimezone = gmtTimeZone,
                startDateString = "2025-03-13"
        )

        result isEqualTo true
    }

    @Test
    fun `Given shouldTriggerPreArrivalAJO is called then validated it returned true`() {
        every { dateResolver.genericDateParse(startDateMockKey)?.isInFuture() } returns true
        val result = TripUtils.shouldTriggerPreArrivalAJO(
                trip = FakeModels.tripModel(
                        startDate = startDateMockKey
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        status = Status.BOOKED
                ),
                dateResolver = dateResolver
        )

        result isEqualTo true
    }

    @Test
    fun `Given shouldTriggerPreArrivalAJO is called then validated it returned false`() {
        val pastDateString = "2025-01-01"
        every { dateResolver.genericDateParse(pastDateString)?.isInFuture() } returns false
        val result = TripUtils.shouldTriggerPreArrivalAJO(
                trip = FakeModels.tripModel(
                        startDate = pastDateString
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        status = Status.CHECK_IN_ELIGIBLE
                ),
                dateResolver = dateResolver
        )

        result isEqualTo false
    }

    @Test
    fun `Given getDaysToCheckIn is called with startDate as previous day of checkin then validate it returns number of days to checkin is equal to 1`() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        every { dateResolver.genericDateParse(any())?.toCalendar() } returns calendar
        val result = TripUtils.getDaysToCheckIn(
                trip = FakeModels.tripModel(
                        startDate = startDateMockKey
                ),
                dateResolver = dateResolver
        )
        result isEqualTo 1
    }

    @Test
    fun `Given getDaysToCheckIn is called with past startDate then validate it returns number of days to checkin as 0`() {
        val calendar = Calendar.getInstance()
        val startDateCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, -3)
        }
        every { dateResolver.genericDateParse(any())?.toCalendar() } returns startDateCalendar
        val result = TripUtils.getDaysToCheckIn(
                trip = FakeModels.tripModel(
                        startDate = startDateMockKey
                ),
                dateResolver = dateResolver
        )
        result isEqualTo 0
    }

    @Test
    fun `Given isBrandSonder is called then validated it returned true`() {
        val result = TripUtils.isBrandSonder(
                propertyInfo = FakeModels.propertyInfoModel(
                        brandCode = "SN"
                )
        )
        result isEqualTo true
    }

    @Test
    fun `Given isBrandSonder is called then validated it returned false`() {
        val result = TripUtils.isBrandSonder(
                propertyInfo = FakeModels.propertyInfoModel(
                        brandCode = "AA"
                )
        )
        result isEqualTo false
    }

    @Test
    fun `Given isSonderUpcomingStay is called then validated it returned true`() {
        val futureDate = Calendar.getInstance()
        futureDate.add(Calendar.DAY_OF_YEAR, 1)
        every {
            dateResolver.stringToCalendar(
                    dateString = any(),
                    timeZone = gmtTimeZone
            )
        } returns futureDate

        val result = TripUtils.isSonderUpcomingStay(
                tripStartDate = SimpleDateFormat("yyyy-MM-dd").format(futureDate.time),
                propertyTimeZone = gmtTimeZone,
                dateResolver = dateResolver
        )
        result isEqualTo true
    }

    @Test
    fun `Given isSonderUpcomingStay is called then validated it returned false`() {
        val calendar = Calendar.getInstance()
        val startDatePastCalendar = calendar.apply {
            add(Calendar.DAY_OF_YEAR, -3)
        }

        every {
            dateResolver.stringToCalendar(
                    dateString = startDateMockKey,
                    timeZone = gmtTimeZone
            )
        } returns startDatePastCalendar
        val result = TripUtils.isSonderUpcomingStay(
                tripStartDate = startDateMockKey,
                propertyTimeZone = gmtTimeZone,
                dateResolver = dateResolver
        )
        result isEqualTo false
    }

    @Test
    fun `Given isEligibleForRoomUpgrade is called then validated it returned true`() {
        val futureStartDate = Calendar.getInstance()
        futureStartDate.add(Calendar.DAY_OF_YEAR, 2)

        val futureEndDate = Calendar.getInstance()
        futureEndDate.add(Calendar.DAY_OF_YEAR, 3)

        val startDateString = SimpleDateFormat("yyyy-MM-dd").format(futureStartDate.time)
        val endDateString = SimpleDateFormat("yyyy-MM-dd").format(futureEndDate.time)

        every { dateResolver.stringToCalendar(startDateString) } returns futureStartDate
        every { dateResolver.stringToCalendar(endDateString) } returns futureEndDate

        val result = TripUtils.isEligibleForRoomUpgrade(
                dateResolver = dateResolver,
                startAndEndDates = Pair(startDateString, endDateString),
                nuaStatus = NUATripStatus.ELIGIBLE,
                propertyInfo = FakeModels.propertyInfoModel(
                        currency = CurrencyType.USD.name,
                        countryCode = "US"
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        isRedemption = false,
                        numberOfRooms = 1,
                        isVistana = true
                ),
                isAuthenticated = true,
                isDTT = false
        )
        result isEqualTo true
    }

    @Test
    fun `Given reservation is in stay, isEligibleForRoomUpgrade returns false`() {
        val futureStartDate = Calendar.getInstance()
        futureStartDate.add(Calendar.DAY_OF_YEAR, -2)
        val futureEndDate = Calendar.getInstance()
        futureEndDate.add(Calendar.DAY_OF_YEAR, 3)
        val startDateString = SimpleDateFormat("yyyy-MM-dd").format(futureStartDate.time)
        val endDateString = SimpleDateFormat("yyyy-MM-dd").format(futureEndDate.time)

        every { dateResolver.stringToCalendar(startDateString) } returns futureStartDate
        every { dateResolver.stringToCalendar(endDateString) } returns futureEndDate

        val result = TripUtils.isEligibleForRoomUpgrade(
                dateResolver = dateResolver,
                startAndEndDates = Pair(startDateString, endDateString),
                nuaStatus = NUATripStatus.NO_NUA,
                propertyInfo = FakeModels.propertyInfoModel(
                        currency = CurrencyType.USD.name,
                        countryCode = "US"
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        isRedemption = false,
                        numberOfRooms = 1,
                        isVistana = true
                ),
                isAuthenticated = true,
                isDTT = false
        )
        result isEqualTo false
    }

    @Test
    fun `Given isEligibleForRoomUpgrade is called, when the booking is part of a group reservation, then we are ineligible for upgrade`() {
        val futureStartDate = Calendar.getInstance()
        futureStartDate.add(Calendar.DAY_OF_YEAR, 2)

        val futureEndDate = Calendar.getInstance()
        futureEndDate.add(Calendar.DAY_OF_YEAR, 3)

        val startDateString = SimpleDateFormat("yyyy-MM-dd").format(futureStartDate.time)
        val endDateString = SimpleDateFormat("yyyy-MM-dd").format(futureEndDate.time)

        every { dateResolver.stringToCalendar(startDateString) } returns futureStartDate
        every { dateResolver.stringToCalendar(endDateString) } returns futureEndDate

        val result = TripUtils.isEligibleForRoomUpgrade(
                dateResolver = dateResolver,
                startAndEndDates = Pair(startDateString, endDateString),
                nuaStatus = NUATripStatus.ELIGIBLE,
                propertyInfo = FakeModels.propertyInfoModel(
                        currency = CurrencyType.USD.name,
                        countryCode = "US"
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        isRedemption = false,
                        numberOfRooms = 1,
                        isVistana = true,
                        miniHotelCode = "GROUP_RESERVATION_CODE"
                ),
                isAuthenticated = true,
                isDTT = false,
        )
        result isEqualTo false
    }

    @Test
    fun `Given isEligibleForRoomUpgrade is called then validated it returned false`() {
        val result = TripUtils.isEligibleForRoomUpgrade(
                dateResolver = dateResolver,
                startAndEndDates = Pair("2025-03-13", "2025-03-14"),
                nuaStatus = NUATripStatus.PENDING,
                propertyInfo = FakeModels.propertyInfoModel(
                        currency = CurrencyType.USD.name,
                        countryCode = "US"
                ),
                tripDetail = FakeModels.tripDetailsMock(
                        isRedemption = true,
                        numberOfRooms = 1,
                        isVistana = true
                ),
                isAuthenticated = false,
                isDTT = true
        )
        result isEqualTo false
    }

    @Test
    fun `Given getShuttleTrackerUrl is called then validate URL is not empty`() {
        val propertyInfo = FakeModels.propertyInfoModel(
                propertyCode = "code"
        )

        val url = TripUtils.getShuttleTrackerUrl(propertyInfo.propertyCode)

        url isEqualTo "https://code.ridemarriott.com/stopcarousel/default"
    }

    @Test
    fun `Given isLateCheckoutEligible is called where levelCode is GOLD_MEMBER then validated it returned false`() {
        val result = TripUtils.isLateCheckoutEligible(
                tripDetails = FakeModels.tripDetailsMock(),
                propertyInfo = FakeModels.propertyInfoModel(
                        propertyCode = "AB",
                        brandCode = "SN",
                        participatesInRewardsProgram = false,
                        isResort = true
                ),
                userRewards = FakeModels.userRewardsModel(
                        currentLevelCode = Rewards.GOLD_MEMBER
                ),
                config = FakeModels.configModel(
                        lateCheckoutDisabledProperties = listOf(
                                defaultData<LateCheckoutDisabledPropertyModel>().copy(
                                        propertyCode = "AB2"
                                )
                        )
                )
        )
        result isEqualTo false
    }

    @Test
    fun `Given findInUserCreditCards is called then validated it returned correct userPaymentMethodModel values`() {
        val tripCreditModel = defaultData<TripsCreditCardModel>().copy(
                lastFourDigits = "1234",
                expirationYear = 2025,
                expirationMonth = 12,
                creditCardTypeCode = "code"
        )
        val userPaymentMethodModel = tripCreditModel.findInUserCreditCards(
                paymentMethods = defaultData<PaymentMethodsModel>().copy(
                        paymentMethods = listOf(
                                defaultData<UserPaymentMethodModel>().copy(
                                        last4DigitCardNumber = "1234",
                                        issuerType = "code",
                                        expMonth = 12,
                                        expYear = 2025
                                )
                        )
                )
        )

        userPaymentMethodModel?.last4DigitCardNumber isEqualTo "1234"
        userPaymentMethodModel?.issuerType isEqualTo "code"
        userPaymentMethodModel?.expYear isEqualTo 2025
        userPaymentMethodModel?.expMonth isEqualTo 12
    }

}
