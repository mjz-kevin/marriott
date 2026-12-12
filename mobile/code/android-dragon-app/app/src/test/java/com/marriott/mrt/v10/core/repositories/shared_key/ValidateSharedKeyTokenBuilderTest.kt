package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDigitalKeyShareTokenQuery
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ValidateSharedKeyTokenBuilderTest : MarriottBaseBuilderTest<ValidateSharedKeyTokenBuilder>() {

    private var sharedKeyService: SharedKeyService = mockk(relaxed = true)

    companion object {
        private const val DEFAULT_TOKEN = "default_token"
        private const val DEFAULT_DEVICE_ID = "device-1"
        private const val DEFAULT_ORDER_ID = "001"
        private const val DEFAULT_PROPERTY_CODE = "BOJJI"
        private const val DEFAULT_DEPARTURE_DATE = "2024-12-26"
        private const val DEFAULT_ARRIVAL_DATE = "2024-12-25"
        private const val DEFAULT_CONFIRMATION_NUMBER = "929"
    }

    override fun builderProvider(): ValidateSharedKeyTokenBuilder =
            ValidateSharedKeyTokenBuilder(
                    sharedKeyService = sharedKeyService
            )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert success when digitalKeyShareToken returns a successful response with valid data`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifySuccess {
                sharedKeyToken isEqualTo DEFAULT_TOKEN
                itemId isEqualTo DEFAULT_ORDER_ID
                tripId isEqualTo DEFAULT_CONFIRMATION_NUMBER
                propertyCode isEqualTo DEFAULT_PROPERTY_CODE
                startDate isEqualTo DEFAULT_ARRIVAL_DATE
                endDate isEqualTo DEFAULT_DEPARTURE_DATE
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null token`() {
        mockDigitalKeyShareTokenSuccess(
                token = null,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null reservation`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = null
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null reservation propertyCode`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = null,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null reservation departureDate`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = null,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null reservation confirmationNumber`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = null,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with a null reservation arrivalDate`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = null
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "Failed to map result to RecipientSharedKey"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with an error on the response`() {
        mockDigitalKeyShareTokenSuccess(
                token = DEFAULT_TOKEN,
                orderId = DEFAULT_ORDER_ID,
                reservation = AndroidDigitalKeyShareTokenQuery.Reservation(
                        propertyCode = DEFAULT_PROPERTY_CODE,
                        departureDate = DEFAULT_DEPARTURE_DATE,
                        confirmationNumber = DEFAULT_CONFIRMATION_NUMBER,
                        arrivalDate = DEFAULT_ARRIVAL_DATE
                )
        )

        coEvery {
            sharedKeyService.digitalKeyShareToken(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidDigitalKeyShareTokenQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "digitalKeyShareToken"
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure {
                message isEqualTo "errorMsg"
            }
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a successful response with null onHotelOpsDigitalKeyShareToken on the response`() {
        DataDefaults.registerDefaultValue(
                defaultData<AndroidDigitalKeyShareTokenQuery.DigitalKeyShareToken>().copy(
                        onHotelOpsDigitalKeyShareToken = null
                )

        )
        coEvery {
            sharedKeyService.digitalKeyShareToken(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidDigitalKeyShareTokenQuery.Data>(),
                        hasError = false,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "digitalKeyShareToken"
                )
        )

        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when digitalKeyShareToken returns a failure response`() {
        coEvery {
            sharedKeyService.digitalKeyShareToken(any())
        } returns Either.Failure(
                reason = defaultData()
        )
        runTest {
            val result = builder.validateToken(
                    deviceId = DEFAULT_DEVICE_ID,
                    token = DEFAULT_TOKEN
            )

            result.verifyFailure()
        }
    }

    /**
     * Mocks the output of the digitalKeyShareToken call
     *
     * @param token: token associated with shared key
     * @param orderId: The unique order identifier. Acts as parent Id for multi-room reservations
     * @param reservation: active stay reservation details
     */
    private fun mockDigitalKeyShareTokenSuccess(
            token: String?,
            orderId: String?,
            reservation: AndroidDigitalKeyShareTokenQuery.Reservation?,
    ) {
        DataDefaults.registerDefaultValue(
                AndroidDigitalKeyShareTokenQuery.OnHotelOpsDigitalKeyShareToken(
                        token = token,
                        reservation = reservation,
                        orderId = orderId
                )
        )
        coEvery {
            sharedKeyService.digitalKeyShareToken(any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())
    }
}
