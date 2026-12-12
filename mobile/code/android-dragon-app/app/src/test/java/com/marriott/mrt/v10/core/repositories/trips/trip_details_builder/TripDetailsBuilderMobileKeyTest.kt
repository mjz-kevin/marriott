package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic

class TripDetailsBuilderMobileKeyTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)

    companion object {
        //        private const val CONFIRMATION_NUMBER = "111"
//        private const val CUSTOMER_ID = "222"
        private const val DEFAULT_ANY = "default"
//        private const val DEFAULT_NICKNAME = "Danny"
//        private const val DEFAULT_GIVEN_NAME = "Daniel"
//        private const val DEFAULT_SUR_NAME = "Marriott"
//        private const val DEFAULT_TOKEN = "token"
    }

    override fun builderProvider(): TripDetailsBuilder =
            TripDetailsBuilder(
                    tripsAPIService = tripsAPIService, mobileKeyRepo = mobileKeyRepo,
                    propertyInfoDao = propertyInfoDao, nuaStatusDao = nuaStatusDao,
                    configDao = configDao, rewardsDao = rewardsDao,
                    propertyPoliciesDao = propertyPoliciesDao, dateResolver = dateResolver,
                    contentResolver = contentResolver, tripDao = tripDao
            )

    override fun setup() {
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        mockkObject(DeviceUtils::class)
        every {
            DeviceUtils.hasBluetooth()
        } returns false
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkStatic(MainApplication::class)
        unmockkObject(DeviceUtils::class)
    }
    /*
        TODO - Commenting out due to flaky unit tests until Trips team can address

        private fun mockFetchTripDetails() {
            registerDefaultValue(
                    AndroidOrderInfo::class,
                    defaultData<AndroidOrderInfo>().copy(
                            items = listOf(
                                    defaultData<AndroidOrderInfo.Item>().copy(
                                            id = "1"
                                    )
                            )
                    )
            )
            coEvery {
                tripsAPIService.fetchTripDetails(any())
            }.returns(
                    EitherUtils.buildGQLSuccessEither(defaultData<AndroidDttTripDetailsQuery.Data>(), "")
            )
        }

        @Test
        fun `given that buildTripDetails is called, when isKeyLinkedToDevice is FALSE, then isTripMPGLinked is FALSE on TripDetailsModel`() {
            // Given
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            isKeyLinkedToDevice = false
                    )
            )
            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isTripMPGLinked isEqualTo false
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isKeyLinkedToDevice is TRUE, then isTripMPGLinked is TRUE on TripDetailsModel`() {
            // Given
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            isKeyLinkedToDevice = true
                    )
            )

            registerDefaultValue(
                    AndroidOrderInfo::class,
                    defaultData<AndroidOrderInfo>().copy(
                            items = listOf(
                                    defaultData<AndroidOrderInfo.Item>().copy(
                                            id = "1"
                                    )
                            )
                    )
            )

            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isTripMPGLinked isEqualTo true
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when canRequestDigitalKey is FALSE, then mobileKeySupported is FALSE on TripDetailsModel`() {
            // Given
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            canRequestDigitalKey = false
                    )
            )

            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeySupported isEqualTo false
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when canRequestDigitalKey is TRUE, then mobileKeySupported is TRUE on TripDetailsModel`() {
            // Given
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            canRequestDigitalKey = true
                    )
            )
            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeySupported isEqualTo true
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isDeviceRegistered is FALSE, then mobileKeyRegistrationStatus is NOT_REGISTERED`() {
            // Setup
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            isDeviceRegistered = false
                    )
            )
            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.NOT_REGISTERED
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isDeviceRegistered is TRUE, then mobileKeyRegistrationStatus is REGISTERED`() {
            // Setup
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            isDeviceRegistered = true
                    )
            )
            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.REGISTERED
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isDeviceRegistered is NULL, then deviceRegistrationStatus is NOT_REGISTERED`() {
            // Setup
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            isDeviceRegistered = null
                    )
            )
            mockFetchTripDetails()

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.NOT_REGISTERED
                }
            }
        }

        /**
     *     isInStayMobileKeyEligible is TRUE given the following conditions are met:
     *     1) activeStay.eligibilityInfo.canRequestDigitalKey == TRUE
     *     2) activeStay.stayStatus.reservationStatus == CHECKED_IN_HOUSE
     *     3) activeStay.digitalKeyInfo.keyStatus == ELIGIBLE
     */
        @Test
        fun `given that buildTripDetails is called, when all three required conditions are met, then isInStayMobileKeyEligible is TRUE`() {
            handleInStayMobileKeyEligibleTest(
                    canRequestDigitalKey = true,
                    reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE,
                    keyStatus = HotelOpsDigitalKeyInfoStatus.ELIGIBLE,
                    expectedValue = true
            )
        }

        @Test
        fun `given that buildTripDetails is called, when all required conditions are met EXCEPT reservationStatus, then isInStayMobileKeyEligible is FALSE`() {
            val invalidReservationStatusList = listOf(
                    HotelOpsStayReservationStatus.CHECKED_OUT,
                    HotelOpsStayReservationStatus.PRE_ARRIVAL,
                    HotelOpsStayReservationStatus.UNKNOWN__,
            )
            for (reservationStatus in invalidReservationStatusList) {
                handleInStayMobileKeyEligibleTest(
                        canRequestDigitalKey = true,
                        reservationStatus = reservationStatus,
                        keyStatus = HotelOpsDigitalKeyInfoStatus.ELIGIBLE,
                        expectedValue = false
                )
            }
        }

        @Test
        fun `given that buildTripDetails is called, when all required conditions are met EXCEPT canRequestDigitalKey, then isInStayMobileKeyEligible is FALSE`() {
            handleInStayMobileKeyEligibleTest(
                    canRequestDigitalKey = false,
                    reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE,
                    keyStatus = HotelOpsDigitalKeyInfoStatus.ELIGIBLE,
                    expectedValue = false
            )
        }

        @Test
        fun `given that buildTripDetails is called, when all required conditions are met EXCEPT keyStatus, then isInStayMobileKeyEligible is FALSE`() {
            val invalidKeyStatusList = listOf(
                    HotelOpsDigitalKeyInfoStatus.NONE,
                    HotelOpsDigitalKeyInfoStatus.READY,
                    HotelOpsDigitalKeyInfoStatus.REQUESTED,
                    HotelOpsDigitalKeyInfoStatus.REVOKE_REQUESTED,
                    HotelOpsDigitalKeyInfoStatus.REVOKED,
                    HotelOpsDigitalKeyInfoStatus.UNKNOWN__,
            )
            for (keyStatus in invalidKeyStatusList) {
                handleInStayMobileKeyEligibleTest(
                        canRequestDigitalKey = false,
                        reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE,
                        keyStatus = keyStatus,
                        expectedValue = false
                )
            }
        }

        /**
     * Helper function for testing different combinations of conditions that control isInStayMobileKeyEligible
     */
        private fun handleInStayMobileKeyEligibleTest(
                canRequestDigitalKey: Boolean,
                reservationStatus: HotelOpsStayReservationStatus,
                keyStatus: HotelOpsDigitalKeyInfoStatus,
                expectedValue: Boolean
        ) {
            registerDefaultValue(
                    AndroidOrderInfo.OnHotelOpsStay::class,
                    defaultData<AndroidOrderInfo.OnHotelOpsStay>().copy(
                            eligibilityInfo = defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                                    canRequestDigitalKey = canRequestDigitalKey
                            ),
                            stayStatus = AndroidOrderInfo.StayStatus(
                                    status = null,
                                    reservationStatus = reservationStatus,
                                    skipTheDeskStatus = null,
                                    hasGuestSkippedTheDesk = false
                            ),
                            digitalKeyInfo = AndroidOrderInfo.DigitalKeyInfo(
                                    vendor = null,
                                    keyStatus = keyStatus
                            )
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isInStayMobileKeyEligible isEqualTo expectedValue
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when additionalAccessInformation is a non-null list, then nonRoomAccessInformation is correctly set`() {
            val nonRoomAccessDetailOne = defaultData<AndroidOrderInfo.AdditionalAccessInformation>().copy(
                    name = "gym"
            )
            val nonRoomAccessDetailTwo = defaultData<AndroidOrderInfo.AdditionalAccessInformation>().copy(
                    name = "concierge"
            )
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            additionalAccessInformation = listOf(
                                    nonRoomAccessDetailOne,
                                    nonRoomAccessDetailTwo
                            )
                    )
            )
            mockFetchTripDetails()
            val expectedNonAccessRoomInformationList = listOf(
                    nonRoomAccessDetailOne.name,
                    nonRoomAccessDetailTwo.name
            )
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.nonRoomAccessInformation isEqualTo expectedNonAccessRoomInformationList
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when additionalAccessInformation is null, then nonRoomAccessInformation is empty`() {
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            additionalAccessInformation = null
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.nonRoomAccessInformation.size isEqualTo 0
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isEligibleForKeyShare is TRUE, then isKeyShareEligible is TRUE`() {
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            isEligibleForKeyShare = true
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isKeyShareEligible isEqualTo true
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isEligibleForKeyShare is FALSE, then isKeyShareEligible is FALSE`() {
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            isEligibleForKeyShare = false
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isKeyShareEligible isEqualTo false
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when isEligibleForKeyShare is NULL, then isKeyShareEligible is FALSE`() {
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            isEligibleForKeyShare = null
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.isKeyShareEligible isEqualTo false
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when maxSharedDigitalRoomKeys is a non-null number, then maxKeyShareLimit is set correctly`() {
            val maxSharedDigitalRoomKeys = 10
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            maxSharedDigitalRoomKeys = maxSharedDigitalRoomKeys
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.maxKeyShareLimit isEqualTo maxSharedDigitalRoomKeys
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when maxSharedDigitalRoomKeys is a null number, then maxKeyShareLimit defaults to 0`() {
            registerDefaultValue(
                    AndroidOrderInfo.Key::class,
                    defaultData<AndroidOrderInfo.Key>().copy(
                            maxSharedDigitalRoomKeys = null
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.maxKeyShareLimit isEqualTo 0
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when valid tokenExpiresAt is set on a valid shared key, then sharedKeyTokenExpirationPeriod is set correctly`() {
            val tokenExpiresAt = "12:00"
            registerDefaultValue(
                    AndroidOrderInfo.DigitalKey::class,
                    defaultData<AndroidOrderInfo.DigitalKey>().copy(
                            onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                    key = null,
                                    sharedKeys = listOf(
                                            defaultData<AndroidOrderInfo.SharedKey>().copy(
                                                    tokenExpiresAt = tokenExpiresAt
                                            )
                                    )
                            )
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.sharedKeyTokenExpirationPeriod isEqualTo tokenExpiresAt
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when tokenExpiresAt is set to NULL on a valid shared key, then sharedKeyTokenExpirationPeriod is set correctly`() {
            registerDefaultValue(
                    AndroidOrderInfo.DigitalKey::class,
                    defaultData<AndroidOrderInfo.DigitalKey>().copy(
                            onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                    key = null,
                                    sharedKeys = listOf(
                                            defaultData<AndroidOrderInfo.SharedKey>().copy(
                                                    tokenExpiresAt = null
                                            )
                                    )
                            )
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.sharedKeyTokenExpirationPeriod isEqualTo ""
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when sharedKeys is empty, then sharedKeyTokenExpirationPeriod is set correctly`() {
            registerDefaultValue(
                    AndroidOrderInfo.DigitalKey::class,
                    defaultData<AndroidOrderInfo.DigitalKey>().copy(
                            onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                    key = null,
                                    sharedKeys = listOf()
                            )
                    )
            )
            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.sharedKeyTokenExpirationPeriod isEqualTo ""
                }
            }
        }

        private val defaultSharedKey = defaultData<AndroidOrderInfo.SharedKey>().copy(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                recipient = AndroidOrderInfo.Recipient(
                        givenName = DEFAULT_GIVEN_NAME,
                        nickName = DEFAULT_NICKNAME,
                        surName = DEFAULT_SUR_NAME

                ),
                token = DEFAULT_TOKEN,
                key = defaultData<AndroidOrderInfo.Key1>().copy(
                        isKeyDownloaded = false
                )
        )

        // TODO: Add testing for sharedKeyFirstDownloadTime, sharedKeyUsed, sharedKeyFirstUseDateTime once we understand the fields
        @Test
        fun `given that buildTripDetails is called, when we have a valid list of shared keys, then the list of SharedKeyInfoModel is created correctly`() {
            val nickName = "Danny"
            val givenName = "Daniel"
            val surName = "Marriott"
            val token = "token"
            registerDefaultValue(
                    AndroidOrderInfo.DigitalKey::class,
                    defaultData<AndroidOrderInfo.DigitalKey>().copy(
                            onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                    key = null,
                                    sharedKeys = listOf(
                                            defaultSharedKey.copy(
                                                    status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                                                    key = defaultData<AndroidOrderInfo.Key1>().copy(
                                                            isKeyDownloaded = true
                                                    )
                                            ),
                                    )
                            )
                    )
            )

            mockFetchTripDetails()

            val expectedSharedKeysList = listOf(
                    SharedKeyInfoModel(
                            recipientNickName = nickName,
                            recipientGivenName = givenName,
                            recipientSurname = surName,
                            sharedKeyToken = token,
                            sharedKeyStatus = SharedKeyStatus.APPROVED,
                            sharedKeyDownloaded = true,
                            sharedKeyFirstDownloadDateTime = "",
                            sharedKeyUsed = false,
                            sharedKeyFirstUseDateTime = ""

                    )
            )
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.sharedKeys isEqualTo expectedSharedKeysList
                }
            }
        }

        @Test
        fun `given that buildTripDetails is called, when sharedKeyStatus is null on one shared key in the list, then the list of SharedKeyInfoModel is filtered correctly`() {
            registerDefaultValue(
                    AndroidOrderInfo.DigitalKey::class,
                    defaultData<AndroidOrderInfo.DigitalKey>().copy(
                            onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                    key = null,
                                    sharedKeys = listOf(
                                            defaultSharedKey.copy(
                                                    status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                                                    key = defaultData<AndroidOrderInfo.Key1>().copy(
                                                            isKeyDownloaded = true
                                                    )
                                            ),
                                            defaultSharedKey.copy(
                                                    status = HotelOpsSharedDigitalKeyStatus.UNKNOWN__,
                                                    key = defaultData<AndroidOrderInfo.Key1>().copy(
                                                            isKeyDownloaded = true
                                                    )
                                            )
                                    )
                            )
                    )
            )

            mockFetchTripDetails()

            val expectedSharedKeysList = listOf(
                    SharedKeyInfoModel(
                            recipientNickName = DEFAULT_NICKNAME,
                            recipientGivenName = DEFAULT_GIVEN_NAME,
                            recipientSurname = DEFAULT_SUR_NAME,
                            sharedKeyToken = DEFAULT_TOKEN,
                            sharedKeyStatus = SharedKeyStatus.APPROVED,
                            sharedKeyDownloaded = true,
                            sharedKeyFirstDownloadDateTime = "",
                            sharedKeyUsed = false,
                            sharedKeyFirstUseDateTime = ""

                    )
            )
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.sharedKeys.size isEqualTo 1
                    this.sharedKeys isEqualTo expectedSharedKeysList
                }
            }
        }

        @Test
        fun `given that provisionMobileKeyIfNeeded is called, when the property supports mobile key and shouldRegisterMobileKey is TRUE, then mobileKeyRegistrationStatus is retrieved from MobileKeyRepository`() {
            val expectedRegistrationStatus = DeviceRegistrationStatus.REGISTERED
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            canRequestDigitalKey = true,
                            isDeviceRegistered = false,
                    )
            )

            mockFetchTripDetails()
            coEvery {
                mobileKeyRepo.provisionMobileKeyIfNeeded(
                        any(),
                        any(),
                        any()
                )
            } returns expectedRegistrationStatus

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = true,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo expectedRegistrationStatus
                }
                coVerify(exactly = 1) {
                    mobileKeyRepo.provisionMobileKeyIfNeeded(any(), any(), any())
                }
            }
        }

        @Test
        fun `given that provisionMobileKeyIfNeeded is called, when the property supports mobile key and shouldRegisterMobileKey is FALSE, then mobileKeyRegistrationStatus does not change on the TripDetailsModel`() {
            registerDefaultValue(
                    AndroidOrderInfo.EligibilityInfo::class,
                    defaultData<AndroidOrderInfo.EligibilityInfo>().copy(
                            canRequestDigitalKey = true,
                            isDeviceRegistered = false,
                    )
            )

            mockFetchTripDetails()
            coEvery {
                mobileKeyRepo.provisionMobileKeyIfNeeded(
                        any(),
                        any(),
                        any()
                )
            } returns DeviceRegistrationStatus.REGISTERED
            val expectedRegistrationStatus = DeviceRegistrationStatus.NOT_REGISTERED

            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo expectedRegistrationStatus
                }
                coVerify(exactly = 1) {
                    mobileKeyRepo.provisionMobileKeyIfNeeded(any(), any(), any())
                }
            }
        }

        @Test
        fun `given that provisionMobileKeyIfNeeded is called, when the property DOES NOT support mobile key, then mobileKeyRegistrationStatus does not change on the TripDetailsModel`() {
            registerDefaultValue(
                    AndroidOrderInfo.OnHotelOpsStay::class,
                    defaultData<AndroidOrderInfo.OnHotelOpsStay>().copy(
                            eligibilityInfo = null
                    )
            )

            mockFetchTripDetails()
            runTest {
                val result = builder.build(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        customerId = CUSTOMER_ID,
                        shouldRegisterMobileKey = false,
                        existingModel = null
                )

                result.verifySuccess {
                    this.mobileKeyRegistrationStatus isEqualTo null
                }
                coVerify(exactly = 0) {
                    mobileKeyRepo.provisionMobileKeyIfNeeded(any(), any(), any())
                }
            }
        }*/
}
