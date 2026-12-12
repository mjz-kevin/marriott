package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSharedDigitalKeyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyVendorType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyGuestProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsActiveStayReservationInput
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for RecipientSharedKeyDetailsBuilder
 */
class RecipientSharedKeyDetailsBuilderTest :
    MarriottBaseBuilderTest<RecipientSharedKeyDetailsBuilder>() {
    private val sharedKeyService: SharedKeyService = mockk(relaxed = true)
    override fun builderProvider(): RecipientSharedKeyDetailsBuilder =
            RecipientSharedKeyDetailsBuilder(sharedKeyService = sharedKeyService)

    companion object {
        private const val DEFAULT_ID = "0000"
        private const val DEFAULT_TOKEN = "token"
        private const val KEY_ISSUED_TIME = "12/25/2000"
    }

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but the token is not found by the server, then return failure`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(isRoomNumberHidden = true)
            )

            result.verifyFailure {
                message isEqualTo RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND
            }
        }
    }

    @Test
    fun `given build is called, when API_ERROR_TOKEN_NOT_FOUND code is found in the error response, then API_ERROR_TOKEN_NOT_FOUND failure is returned`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND
            }
        }
    }

    @Test
    fun `given build is called, when API_ERROR_RESERVATION_NOT_FOUND code is found in the error response, then API_ERROR_TOKEN_NOT_FOUND failure is returned`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_RESERVATION_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_RESERVATION_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but there is a generic error in the response, then return failure`() {
        coEvery {
            sharedKeyService.sharedDigitalKey(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidUpdateSharedKeyStatus"
                )
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo "errorMsg"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call returns a failure, then return failure`() {
        coEvery {
            sharedKeyService.sharedDigitalKey(any())
        } returns Either.Failure(
                reason = defaultData()
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure()
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but token is null, then return failure`() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData(),
                token = null
        )
        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but status is null, then return failure`() {
        mockSharedDigitalKey(
                status = null,
                key = defaultData(),
                token = DEFAULT_TOKEN
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but key is null, then return failure`() {
        val isRoomNumberHidden = true
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = null,
                token = DEFAULT_TOKEN
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = isRoomNumberHidden
                    )
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but sharedKeyStatus is null, then return failure`() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.UNKNOWN__,
                key = defaultData(),
                token = DEFAULT_TOKEN

        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful but lockVendor is null, then return failure`() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = null
                        ),
                token = DEFAULT_TOKEN
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful and isDeviceRegistered is TRUE, then return success with the expected status`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.EligibilityInfo(isDeviceRegistered = true)
        )
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                        ),
                token = DEFAULT_TOKEN
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifySuccess {
                sharedKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.REGISTERED
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful and isDeviceRegistered is FALSE, then return success with the expected status`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.EligibilityInfo(isDeviceRegistered = false)
        )
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                        ),
                token = DEFAULT_TOKEN
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifySuccess {
                sharedKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.NOT_REGISTERED
            }
        }
    }

    @Test
    fun `given build is called, when sharedDigitalKey call is successful with valid data, then return success with the correct data on the model`() {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.EligibilityInfo(isDeviceRegistered = true)
        )
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                                additionalAccessInformation = listOf(
                                        AndroidSharedDigitalKeyQuery.AdditionalAccessInformation(
                                                name = "Gym",
                                                id = "0"
                                        ),
                                        AndroidSharedDigitalKeyQuery.AdditionalAccessInformation(
                                                name = "Pool",
                                                id = "1"
                                        )
                                ),
                                guestStay = defaultData<AndroidSharedDigitalKeyQuery.GuestStay>().copy(
                                        digitalRooms = listOf(
                                                defaultData<AndroidSharedDigitalKeyQuery.DigitalRoom>().copy(
                                                        isPrimary = false,
                                                        roomNumber = "000",
                                                        directionsToElevatorsFromFrontEntrance = "North"
                                                ),
                                                defaultData<AndroidSharedDigitalKeyQuery.DigitalRoom>().copy(
                                                        isPrimary = true,
                                                        roomNumber = "001",

                                                        directionsToElevatorsFromFrontEntrance = "South"
                                                )
                                        )
                                ),
                                status = HotelOpsDigitalKeyStatus.READY,
                                issuedAt = "12/25/2000",
                                isPhotoIdRequired = true
                        ),
                token = DEFAULT_TOKEN,
        )

        runTest {
            val result = builder.build(
                    defaultData<RecipientSharedKeyDetailsParams>().copy(
                            isRoomNumberHidden = true
                    )
            )

            result.verifySuccess {
                sharedKeyToken isEqualTo DEFAULT_TOKEN
                roomNumber isEqualTo "001"
                lockVendor isEqualTo MobileKeyVendor.VING
                digitalKeyStatus isEqualTo MobileKeyStatus.KEY_READY
                keyIssuedTimestamp isEqualTo KEY_ISSUED_TIME
                isPhotoIdRequired isEqualTo true
                isRoomNumberHidden isEqualTo true
                nonRoomAccessInformation isEqualTo listOf("Gym", "Pool")
                directions isEqualTo "South"
                sharedKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.REGISTERED
            }
        }
    }

    private val detailParamsOne = RecipientSharedKeyDetailsParams(
            deviceId = "DEVICE_ONE",
            orderId = "ORDER_ID_ONE",
            rewardsNumber = "REWARDS_ONE",
            sharedKeyToken = "SHARED_KEY_ONE",
            confirmationNumber = "001",
            propertyCode = "BOJJI",
            arrivalDate = "01/01/01",
            departureDate = "01/02/01",
            isRoomNumberHidden = false
    )
    private val detailParamsTwo = RecipientSharedKeyDetailsParams(
            deviceId = "DEVICE_TWO",
            orderId = "ORDER_ID_TWO",
            rewardsNumber = "REWARDS_TWO",
            sharedKeyToken = "SHARED_KEY_TWO",
            confirmationNumber = "002",
            propertyCode = "BOJJI",
            arrivalDate = "02/02/02",
            departureDate = "02/03/02",
            isRoomNumberHidden = false
    )

    private val detailParamsThree = RecipientSharedKeyDetailsParams(
            deviceId = "DEVICE_THREE",
            orderId = "ORDER_ID_THREE",
            rewardsNumber = "REWARDS_THREE",
            sharedKeyToken = "SHARED_KEY_THREE",
            confirmationNumber = "003",
            propertyCode = "BOJJI",
            arrivalDate = "03/03/03",
            departureDate = "03/04/03",
            isRoomNumberHidden = false
    )

    @Test
    fun `given buildList is called, when sharedDigitalKey calls are successful with valid data, then success with the correct models are returned`() {
        val listOfParams = listOf(detailParamsOne, detailParamsTwo, detailParamsThree)
        mockSharedDigitalKeyOne()
        mockSharedDigitalKeyTwo()
        mockSharedDigitalKeyThree()

        runTest {
            val result = builder.buildList(listOfParams)
            result.verifySuccess {
                this.size isEqualTo 3
                this[0].roomNumber isEqualTo "000"
                this[1].roomNumber isEqualTo "002"
                this[2].roomNumber isEqualTo "004"
            }
        }
    }

    @Test
    fun `given buildList is called, when sharedDigitalKey calls have one failure token not found error and two successes, then success with the correct models are returned`() {
        val listOfParams = listOf(detailParamsOne, detailParamsTwo, detailParamsThree)
        mockSharedDigitalKeyOne()
        mockSharedDigitalKeyThree()

        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(detailParamsTwo.toInput())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )

        runTest {
            val result = builder.buildList(listOfParams)
            result.verifySuccess {
                this.size isEqualTo 2
                this[0].roomNumber isEqualTo "000"
                this[1].roomNumber isEqualTo "004"
            }
        }
    }

    @Test
    fun `given buildList is called, when sharedDigitalKey calls have one failure token not found error and one generic failure, then a success with the correct models are returned`() {
        val listOfParams = listOf(detailParamsOne, detailParamsTwo)
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(detailParamsOne.toInput())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )

        coEvery {
            sharedKeyService.sharedDigitalKey(detailParamsTwo.toInput())
        } returns Either.Failure(
                reason = defaultData()
        )

        runTest {
            val result = builder.buildList(listOfParams)
            result.verifySuccess {
                this.size isEqualTo 0
            }
        }
    }

    @Test
    fun `given buildList is called, when sharedDigitalKey calls have one generic failure and one failure token not found error, then success with the correct models are returned`() {
        val listOfParams = listOf(detailParamsOne, detailParamsTwo)
        coEvery {
            sharedKeyService.sharedDigitalKey(detailParamsOne.toInput())
        } returns EitherUtils.buildGQLFailureError()
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKeyErrors(
                        errors = listOf(
                                defaultData<AndroidSharedDigitalKeyQuery.Error>().copy(
                                        __typename = "Error",
                                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                                __typename = "AndroidDttResponseStatus",
                                                httpStatus = HttpResponseStatus.ERROR_NOT_FOUND,
                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                errors = listOf(
                                                        AndroidDttResponseStatus.Error(
                                                                code = RecipientSharedKeyDetailsBuilder.API_ERROR_TOKEN_NOT_FOUND,
                                                                message = "error"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        coEvery {
            sharedKeyService.sharedDigitalKey(detailParamsTwo.toInput())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidSharedDigitalKeyQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidSharedDigitalKey"
                )
        )
        runTest {
            val result = builder.buildList(listOfParams)
            result.verifyFailure()
        }
    }

    private fun mockSharedDigitalKeyOne() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                                additionalAccessInformation = listOf(
                                        AndroidSharedDigitalKeyQuery.AdditionalAccessInformation(
                                                name = "Gym",
                                                id = "0"
                                        ),
                                ),
                                guestStay = defaultData<AndroidSharedDigitalKeyQuery.GuestStay>().copy(
                                        digitalRooms = listOf(
                                                defaultData<AndroidSharedDigitalKeyQuery.DigitalRoom>().copy(
                                                        isPrimary = true,
                                                        roomNumber = "000",
                                                        directionsToElevatorsFromFrontEntrance = "North"
                                                )
                                        )
                                ),
                                status = HotelOpsDigitalKeyStatus.READY,
                                issuedAt = "12/25/2001",
                                isPhotoIdRequired = true
                        ),
                token = DEFAULT_TOKEN,
                inputParams = detailParamsOne
        )
    }

    private fun mockSharedDigitalKeyTwo() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                                additionalAccessInformation = listOf(
                                        AndroidSharedDigitalKeyQuery.AdditionalAccessInformation(
                                                name = "Pool",
                                                id = "1"
                                        )
                                ),
                                guestStay = defaultData<AndroidSharedDigitalKeyQuery.GuestStay>().copy(
                                        digitalRooms = listOf(
                                                defaultData<AndroidSharedDigitalKeyQuery.DigitalRoom>().copy(
                                                        isPrimary = true,
                                                        roomNumber = "002",
                                                        directionsToElevatorsFromFrontEntrance = "North"
                                                )
                                        )
                                ),
                                status = HotelOpsDigitalKeyStatus.READY,
                                issuedAt = "12/25/2002",
                                isPhotoIdRequired = true
                        ),
                token = DEFAULT_TOKEN,
                inputParams = detailParamsTwo
        )
    }

    private fun mockSharedDigitalKeyThree() {
        mockSharedDigitalKey(
                status = HotelOpsSharedDigitalKeyStatus.APPROVED,
                key = defaultData<AndroidSharedDigitalKeyQuery.Key>()
                        .copy(
                                lockVendor = HotelOpsDigitalKeyVendorType.VING,
                                additionalAccessInformation = listOf(
                                        AndroidSharedDigitalKeyQuery.AdditionalAccessInformation(
                                                name = "Parking Lot",
                                                id = "3"
                                        )
                                ),
                                guestStay = defaultData<AndroidSharedDigitalKeyQuery.GuestStay>().copy(
                                        digitalRooms = listOf(
                                                defaultData<AndroidSharedDigitalKeyQuery.DigitalRoom>().copy(
                                                        isPrimary = true,
                                                        roomNumber = "004",
                                                        directionsToElevatorsFromFrontEntrance = "North"
                                                )
                                        )
                                ),
                                status = HotelOpsDigitalKeyStatus.READY,
                                issuedAt = "12/25/2003",
                                isPhotoIdRequired = true
                        ),
                token = DEFAULT_TOKEN,
                inputParams = detailParamsThree
        )
    }

    /**
     * Mocks the output of the sharedDigitalKey call
     *
     * @param status: shared digital key status
     * @param key: details of digital key
     * @param token: token associated with shared key
     * @param inputParams: set this parameter if you want to mock the output for a specific input.
     * leave inputParams null if you want all calls to sharedDigitalKey to return the same mocked digital key
     */
    private fun mockSharedDigitalKey(
            status: HotelOpsSharedDigitalKeyStatus?,
            key: AndroidSharedDigitalKeyQuery.Key?,
            token: String?,
            inputParams: RecipientSharedKeyDetailsParams? = null
    ) {
        registerDefaultValue(
                AndroidSharedDigitalKeyQuery.OnHotelOpsSharedDigitalKey(
                        id = DEFAULT_ID,
                        key = key,
                        status = status,
                        token = token
                )
        )
        if (inputParams == null) {
            coEvery {
                sharedKeyService.sharedDigitalKey(any())
            } returns EitherUtils.buildGQLSuccessEither(defaultData())
        } else {
            coEvery {
                sharedKeyService.sharedDigitalKey(inputParams.toInput())
            } returns EitherUtils.buildGQLSuccessEither(defaultData())
        }
    }

    private fun RecipientSharedKeyDetailsParams.toInput() = HotelOpsSharedDigitalKeyInput(
            deviceId = deviceId,
            orderId = orderId.toOptional(),
            token = sharedKeyToken,
            customer = HotelOpsSharedDigitalKeyGuestProfileInput(rewardsNumber),
            reservation = toHotelOpsActiveStayReservationInput(
                    startDate = arrivalDate,
                    confirmationNumber = confirmationNumber,
                    endDate = departureDate,
                    propertyCode = propertyCode
            ),
            source = HotelOpsSourceChannel.MOBILE
    )
}
