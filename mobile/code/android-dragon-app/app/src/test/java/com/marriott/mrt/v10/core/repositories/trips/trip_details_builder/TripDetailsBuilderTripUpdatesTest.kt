package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.extensions.getCheckoutTime
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Date

/**
 * Unit Tests for the Status, Stay Status, and Trip Updates on the TripDetailsModel
 */
class TripDetailsBuilderTripUpdatesTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val featureFlagRepo: FeatureFlagRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "111"
        private const val DEFAULT_PROPERTY_CODE = "BOJJI"
        private const val CUSTOMER_ID = "222"
        private const val DEVICE_ID = "czlBiMGnTGqR-XmZwjN66f"
        private const val DEFAULT_ANY = "default"
    }

    override fun builderProvider(): TripDetailsBuilder =
            TripDetailsBuilder(
                    tripsAPIService = tripsAPIService, mobileKeyRepo = mobileKeyRepo,
                    propertyInfoDao = propertyInfoDao,
                    nuaStatusDao = nuaStatusDao, configDao = configDao,
                    rewardsDao = rewardsDao, propertyPoliciesDao = propertyPoliciesDao,
                    dateResolver = dateResolver, contentResolver = contentResolver,
                    tripDao = tripDao
            )

    @Before
    override fun setup() {
        super.setup()
        clearAllMocks()
        unmockkAll()

        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        registerDefaultValue(Date::class, Date())
        registerDefaultValue(MobileKeyVendor::class, MobileKeyVendor.VING)
        registerDefaultValue(Any::class, DEFAULT_ANY)
        mockkObject(DeviceUtils.Application)
        mockkObject(TripUtils)
        setupBuilder()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    /**
     * Runs a test that will verify that status is correctly set on TripDetailsModel
     */
    private fun testTripStatus(expectedStatus: Status) {
        runTest {
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )
            result.verifySuccess {
                this.status isEqualTo expectedStatus
            }
        }
    }

    @Test
    fun `given that getTripStatus is called, when stay status is CHECK_IN_ELIGIBLE, then TripDetailsModel status is set to CHECK_IN_ELIGIBLE`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_ELIGIBLE)
        mockFetchTripDetails()
        testTripStatus(expectedStatus = Status.CHECK_IN_ELIGIBLE)
    }

    @Test
    fun `given that getTripStatus is called, when the stay status is CHECK_IN_MODIFIABLE, then TripDetailsModel status is set to CHECK_IN_ELIGIBLE`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        mockFetchTripDetails()
        testTripStatus(expectedStatus = Status.CHECK_IN_MODIFIABLE)
    }

    @Test
    fun `given that getTripStatus is called, when the stay status is CHECK_OUT_ELIGIBLE, then TripDetailsModel status is set to CHECK_OUT_ELIGIBLE`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        mockFetchTripDetails()
        testTripStatus(expectedStatus = Status.CHECK_OUT_ELIGIBLE)
    }

    @Test
    fun `given that getTripStatus is called, when the reservation is modifiable and the reservation status is CHECKED_OUT, then TripDetailsModel status is set to CHECK_OUT_MODIFIABLE`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(isModifiable = true)
        )
        mockFetchTripDetails()
        testTripStatus(expectedStatus = Status.CHECK_OUT_MODIFIABLE)
    }

    @Test
    fun `given that getTripStatus is called, when the reservation is NOT modifiable and the reservation status is CHECKED_OUT, then the TripDetailsModel status is set to NONE`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(isModifiable = false)
        )
        mockFetchTripDetails()
        testTripStatus(expectedStatus = Status.NONE)
    }

    /**
     * Runs a test that will verify that StayStatus is correctly set on TripDetailsModel
     */
    private fun testTripStayStatus(expectedStayStatus: StayStatus) {
        runTest {
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )
            result.verifySuccess {
                this.stayStatus isEqualTo expectedStayStatus
            }
        }
    }

    @Test
    fun `given that getStayStatus is called, when reservation status is PRE_ARRIVAL and stay status is CHECK_IN_MODIFIABLE, then TripDetailsModel stayStatus is MOBILE_CHECKED_IN`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        registerDefaultValue(HotelOpsStayReservationStatus.PRE_ARRIVAL)
        mockFetchTripDetails()
        testTripStayStatus(expectedStayStatus = StayStatus.MOBILE_CHECKED_IN)
    }

    @Test
    fun `given that getStayStatus is called, when reservation status is CHECKED_IN_HOUSE and stay status is NONE, then TripDetailsModel stayStatus is PHYSICAL_CHECKED_IN`() {
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        mockFetchTripDetails()
        testTripStayStatus(expectedStayStatus = StayStatus.PHYSICAL_CHECKED_IN)
    }

    @Test
    fun `given that getStayStatus is called, when the reservation status is CHECKED_IN_HOUSE and stay status is CHECK_OUT_ELIGIBLE, then TripDetailsModel stayStatus is MOBILE_CHECKED_OUT`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        mockFetchTripDetails()
        testTripStayStatus(expectedStayStatus = StayStatus.MOBILE_CHECKED_OUT)
    }

    @Test
    fun `given that getStayStatus is called, when the reservation status is CHECKED_OUT and stay status is CHECK_OUT_ELIGIBLE, then the TripDetailsModel stayStatus is NONE`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        mockFetchTripDetails()
        testTripStayStatus(expectedStayStatus = StayStatus.NONE)
    }

    /**
     * Runs a test that verifies that we have the expected trip update list
     */
    private fun testListOfUpdates(
            expectedTripUpdateType: TripUpdateType,
            expectedTripUpdate: TripUpdate
    ) {
        setupBuilder()
        val expectedTripUpdateModel = TripUpdateModel(tripUpdate = expectedTripUpdate)
        runTest {
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )
            result.verifySuccess {
                this.updates.size isEqualTo 1
                this.updates.keys isEqualTo setOf(expectedTripUpdateType)
                this.updates.values.firstOrNull() isEqualTo expectedTripUpdateModel
            }
        }
    }

    @Test
    fun `given that getInfoTripUpdates is called, when status is CHECK_OUT_MODIFIABLE and isOTA is FALSE, then THANKS_FOR_STAYING trip update is present in the list of updates`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        isModifiable = true,
                        isOta = false
                )
        )
        registerDefaultValue(HotelOpsStayStatusType.UNKNOWN__)
        // Setting to return null so we don't have the SNA Updates automatically added
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.INFO,
                expectedTripUpdate = TripUpdate.THANKS_FOR_STAYING
        )
    }

    @Test
    fun `given that getInfoTripUpdates is called, when status is CHECK_OUT_MODIFIABLE and isOTA is TRUE, then THANKS_FOR_STAYING_OTA trip update is present in the list of updates`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        isModifiable = true,
                        isOta = true
                )
        )
        registerDefaultValue(HotelOpsStayStatusType.UNKNOWN__)
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.INFO,
                expectedTripUpdate = TripUpdate.THANKS_FOR_STAYING_OTA
        )
    }

    @Test
    fun `given that getInfoTripUpdates is called, when stayStatus is PHYSICAL_CHECKED_OUT and isOTA is FALSE, then THANKS_FOR_STAYING trip update is present in the list of updates`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        isModifiable = false,
                        isOta = false
                )
        )
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.INFO,
                expectedTripUpdate = TripUpdate.THANKS_FOR_STAYING
        )
    }

    @Test
    fun `given that getInfoTripUpdates is called, when stayStatus is PHYSICAL_CHECKED_OUT and isOTA is TRUE, then THANKS_FOR_STAYING_OTA trip update is present in the list of updates`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_OUT)
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        isModifiable = false,
                        isOta = true
                )
        )
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.INFO,
                expectedTripUpdate = TripUpdate.THANKS_FOR_STAYING_OTA
        )
    }

    private fun testNoUpdateAddedToList() {
        runTest {
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )
            result.verifySuccess {
                this.updates.size isEqualTo 0
            }
        }
    }

    @Test
    fun `given that getInfoTripUpdates is called, when stayStatus is NOT PHYSICAL_CHECKED_OUT and status is NOT CHECK_OUT_MODIFIABLE, then no INFO update is present in the list of updates`() {
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when mobileKeySupported is FALSE, then no MOBILE_KEY update is present in the list of updates`() {
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = false
                )
        )

        mockBluetooth(true)
        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)
        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when the device does not have bluetooth, then no MOBILE_KEY update is present in the list of updates`() {
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(false)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)
        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )
        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when the property is excluded for onity, then no MOBILE_KEY update is present in the list of updates`() {
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )
        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when status is CHECK_IN_MODIFIABLE, stayStatus is MOBILE_CHECKED_IN, and key status is requested, then the REQUESTED_MOBILE_KEY update is present`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        registerDefaultValue(HotelOpsStayReservationStatus.PRE_ARRIVAL)
        registerDefaultValue(HotelOpsDigitalKeyStatus.REQUESTED)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))

        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )
        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY,
                expectedTripUpdate = TripUpdate.REQUESTED_MOBILE_KEY
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when guest is in stay, stayStatus is MOBILE_CHECKED_IN, and key status is requested, then the REQUESTED_MOBILE_KEY update is present`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        registerDefaultValue(HotelOpsStayReservationStatus.PRE_ARRIVAL)
        registerDefaultValue(HotelOpsDigitalKeyStatus.REQUESTED)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))

        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )
        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY,
                expectedTripUpdate = TripUpdate.REQUESTED_MOBILE_KEY
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when the trip is pre arrival and stayStatus is NOT PHYSICAL_CHECKED_IN, then the LEARN_MORE update is present`() {
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)
        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY,
                expectedTripUpdate = TripUpdate.LEARN_MORE
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when trip status is CHECK_IN_ELIGIBLE and stayStatus is NOT PHYSICAL_CHECKED_IN, then the LEARN_MORE update is present`() {
        registerDefaultValue(
                HotelOpsStayStatusType.CHECK_IN_ELIGIBLE
        )

        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)
        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY,
                expectedTripUpdate = TripUpdate.LEARN_MORE
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when the guest has not skipped the desk and mobile key status is KEY_REQUESTED, then the FRONT_DESK update is present`() {
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(HotelOpsDigitalKeyStatus.REQUESTED)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )
        registerDefaultValue(
                defaultData<ReservationStayStatus>().copy(
                        hasGuestSkippedTheDesk = false
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))

        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.FRONT_DESK,
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when we have a mobile key, isCheckoutEligibleOrLater is FALSE, MK share flag is TRUE, and isKeyShareSupported is TRUE, then SHARE_MOBILE_KEY update is present`() {
        registerDefaultValue(HotelOpsDigitalKeyStatus.READY)
        registerDefaultValue(
                defaultData<AndroidOrderInfo.Key>().copy(
                        isEligibleForKeyShare = true
                )
        )
        coEvery {
            mobileKeyRepo.keyForConfirmationNumber(CONFIRMATION_NUMBER)
        } returns defaultData<RoomKey>()

        coEvery {
            featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
        } returns true
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )
        registerDefaultValue(
                defaultData<ReservationStayStatus>().copy(
                        hasGuestSkippedTheDesk = false
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))

        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.SHARE_MOBILE_KEY,
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY
        )
    }

    @Test
    fun `given that getMobileKeyUpdates is called, when we have a valid mobile key, isCheckoutEligibleOrLater is FALSE, and key share is NOT supported, then ALL_SET update is present`() {
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        registerDefaultValue(HotelOpsDigitalKeyStatus.READY)
        registerDefaultValue(HotelOpsStayReservationStatus.CHECKED_IN_HOUSE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        canRequestDigitalKey = true
                )
        )
        registerDefaultValue(
                defaultData<ReservationStayStatus>().copy(
                        hasGuestSkippedTheDesk = false
                )
        )

        mockBluetooth(true)

        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))

        val onityExclusionList = listOf(DEFAULT_PROPERTY_CODE)

        coEvery {
            configDao.config()
        } returns defaultData<ConfigModel>().copy(
                onityExclusionListForMobileKey = onityExclusionList
        )

        every {
            any<String>().isPropertyExcludedForOnity(onityExclusionList)
        } returns false
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true
        coEvery {
            mobileKeyRepo.keyForConfirmationNumber(CONFIRMATION_NUMBER)
        } returns defaultData<RoomKey>()

        coEvery {
            featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
        } returns true

        registerDefaultValue(
                defaultData<AndroidOrderInfo.Key>().copy(
                        isEligibleForKeyShare = false
                )
        )
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.ALL_SET,
                expectedTripUpdateType = TripUpdateType.MOBILE_KEY
        )
    }

    @Test
    fun `given that getLateCheckoutUpdates is called, when isLateCheckoutEligible is TRUE, isStandardCheckoutTimeSelected is TRUE, and status is CHECK_OUT_ELIGIBLE, then NOT_REQUESTED_CHECK_OUT_ELIGIBLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns true
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that getLateCheckoutUpdates is called, when isLateCheckoutEligible is TRUE, isStandardCheckoutTimeSelected is TRUE, and status is CHECK_IN_MODIFIABLE, then NOT_REQUESTED_CHECK_OUT_ELIGIBLE update is present`() {
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns true
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, isStandardCheckoutTimeSelected is TRUE, and guest is in stay, then NOT_REQUESTED_CHECK_OUT_ELIGIBLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.NONE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true
        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns true
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, trip status is CHECK_IN_MODIFIABLE, isLateCheckoutConfirmed is TRUE, then GRANTED_CHECK_IN_MODIFIABLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                        isLateCheckOutConfirmed = true
                )
        )
        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.GRANTED_CHECK_IN_MODIFIABLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, guest is in stay, isLateCheckoutConfirmed is TRUE, then GRANTED_CHECK_IN_MODIFIABLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_ELIGIBLE)

        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                        isLateCheckOutConfirmed = true
                )
        )

        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true
        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.GRANTED_CHECK_IN_MODIFIABLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, trip status is CHECK_IN_MODIFIABLE, late checkout time was requested, then REQUESTED_CHECK_IN_MODIFIABLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)

        registerDefaultValue(
                AndroidHotelOpsStay.CheckIn::class,
                defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                        isLateCheckOutRequested = true
                )
        )
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, isLateCheckoutEligible is TRUE, when trip status is CHECK_OUT_ELIGIBLE, late checkout time was confirmed, then GRANTED_CHECK_OUT_ELIGIBLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                        isLateCheckOutConfirmed = true
                )
        )
        registerDefaultValue(AndroidOrderInfo.OnHotel(id = DEFAULT_PROPERTY_CODE))
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns false

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.GRANTED_CHECK_OUT_ELIGIBLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, trip status is CHECK_OUT_ELIGIBLE, late checkout time was requested, then REQUESTED_CHECK_OUT_ELIGIBLE update is present`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)

        registerDefaultValue(
                AndroidHotelOpsStay.CheckIn::class,
                defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                        isLateCheckOutRequested = true
                )
        )
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testListOfUpdates(
                expectedTripUpdate = TripUpdate.REQUESTED_CHECK_OUT_ELIGIBLE,
                expectedTripUpdateType = TripUpdateType.LATE_CHECK_OUT
        )
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE, trip status is CHECK_OUT_ELIGIBLE, late checkout was not requested or confirmed, then no updates are added`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false

        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when trip status is CHECK_IN_MODIFIABLE and late checkout was not requested or confirmed, then no updates are added`() {
        mockkStatic(TripDetailsModel::isStandardCheckoutTimeSelected)
        mockkStatic(PropertyPoliciesModel::getCheckoutTime)
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true

        every {
            any<TripDetailsModel>().isStandardCheckoutTimeSelected(any(), any(), any())
        } returns false

        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        every {
            TripUtils.isInStay(any(), any(), any())
        } returns true

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is FALSE and property policies is non-null, then no updates are added`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns false

        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that lateCheckoutUpdate is called, when isLateCheckoutEligible is TRUE and propertyPolicies is null, then no updates are added`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns true
        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns null

        mockNUAUpdates()
        mockFetchTripDetails()
        testNoUpdateAddedToList()
    }

    @Test
    fun `given that getSnaUpdates is called, when SNA is set, then the corresponding update with type SUIT_NIGHT_AWARD is added`() {
        registerDefaultValue(HotelOpsStayStatusType.CHECK_IN_MODIFIABLE)
        every {
            TripUtils.isLateCheckoutEligible(
                    tripDetails = any(),
                    config = any(),
                    propertyInfo = any(),
                    userRewards = any()
            )
        } returns false

        coEvery {
            propertyPoliciesDao.propertyPolicies(DEFAULT_PROPERTY_CODE)
        } returns defaultData<PropertyPoliciesModel>()
        mockFetchTripDetails()
        val map: Map<NUATripStatus, TripUpdate> = mapOf(
                NUATripStatus.APPROVED to TripUpdate.APPROVED,
                NUATripStatus.DENIED to TripUpdate.DENIED,
                NUATripStatus.PENDING to TripUpdate.PENDING,
                NUATripStatus.ELIGIBLE to TripUpdate.ELIGIBLE,
                NUATripStatus.NOT_ELIGIBLE to TripUpdate.NOT_ELIGIBLE
        )

        for ((snaStatus, expectedTripUpdate) in map) {
            handleNUATests(snaStatus, expectedTripUpdate)
        }
    }

    private fun handleNUATests(nuaTripStatus: NUATripStatus, expectedTripUpdate: TripUpdate) {
        mockNUAUpdates(snaStatus = nuaTripStatus)
        testListOfUpdates(
                expectedTripUpdate = expectedTripUpdate,
                expectedTripUpdateType = TripUpdateType.SUITE_NIGHT_AWARD
        )
    }

    /**
     * Mocks the Suite Night Awards call
     * @param snaStatus: Suite Night Award status that we want to get
     * nuaStatus is set to NO_NUA if we do not want a Suite Night Award trip update to appear
     */
    private fun mockNUAUpdates(snaStatus: NUATripStatus = NUATripStatus.NO_NUA) {
        coEvery {
            nuaStatusDao.getNuaTripStatus(any())
        } returns NUATripStatusModel(
                tripId = "0",
                status = snaStatus
        )
    }

    private fun mockFetchTripDetails(startDate: String? = null, endDate: String? = null) {
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = "1",
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().run {
                                            copy(
                                                    confirmationNumber = CONFIRMATION_NUMBER,
                                                    startDate = startDate ?: this.startDate,
                                                    endDate = endDate ?: this.endDate
                                            )
                                        }
                                )
                        )
                )
        )
        coEvery {
            tripsAPIService.fetchTripDetails(any(), any(), any(), any())
        }.returns(
                EitherUtils.buildGQLSuccessEither(
                        defaultData<AndroidDttTripDetailsQuery.Data>(),
                        ""
                )
        )
    }

    private fun mockBluetooth(hasBluetooth: Boolean) {
        mockkObject(DeviceUtils)
        every {
            DeviceUtils.hasBluetooth()
        } returns hasBluetooth
    }
}
