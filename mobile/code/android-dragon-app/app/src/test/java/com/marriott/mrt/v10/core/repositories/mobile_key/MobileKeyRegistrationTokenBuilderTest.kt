package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceRegistrationTokenQuery
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class MobileKeyRegistrationTokenBuilderTest : MarriottBaseBuilderTest<MobileKeyRegistrationTokenBuilder>() {
    private val mobileKeyService: MobileKeyService = mockk(relaxed = true)
    private val lockVendor: MobileKeyVendor = MobileKeyVendor.VING
    private val deviceId: String = "device-id"
    private val serviceResponseData: AndroidDeviceRegistrationTokenQuery.Data = mockk(relaxed = true)
    private val propertyCode: String = "property-code"

    override fun builderProvider(): MobileKeyRegistrationTokenBuilder =
            MobileKeyRegistrationTokenBuilder(mobileKeyService = mobileKeyService)

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `verify happy path for registerWithDTT where a token is successfully returned`() = runTest {
        val token = "registrationToken"

        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceResponseData,
                operationName = "deviceRegistrationTokenQuery"
        )

        coEvery {
            serviceResponseData
                    .hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationToken
                    ?.vendorRegistrationTokens
        } returns listOf(
                AndroidDeviceRegistrationTokenQuery.VendorRegistrationToken(
                        name = "VING",
                        token = token
                )
        )

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifySuccess {
            assert(this == token)
        }
    }

    @Test
    fun `verify happy path for registerWithDTT where no tokens are returned in response`() = runTest {
        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceResponseData,
                operationName = "deviceRegistrationTokenQuery"
        )

        coEvery {
            serviceResponseData
                    .hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationToken
                    ?.vendorRegistrationTokens
        } returns emptyList()

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifySuccess {
            assert(this == "")
        }
    }

    @Test
    fun `verify happy path for registerWithDTT where list is returned but the first item token is null`() = runTest {
        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceResponseData,
                operationName = "deviceRegistrationTokenQuery"
        )

        coEvery {
            serviceResponseData
                    .hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationToken
                    ?.vendorRegistrationTokens
        } returns listOf(
                AndroidDeviceRegistrationTokenQuery.VendorRegistrationToken(
                        name = "VING",
                        token = null
                )
        )

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifySuccess {
            assert(this == "")
        }
    }

    @Test
    fun `verify happy path for registerWithDTT where list is returned but the list contains no tokens for requested vendor`() = runTest {
        val token = "registrationToken"

        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = serviceResponseData,
                operationName = "deviceRegistrationTokenQuery"
        )

        coEvery {
            serviceResponseData
                    .hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationToken
                    ?.vendorRegistrationTokens
        } returns listOf(
                AndroidDeviceRegistrationTokenQuery.VendorRegistrationToken(
                        name = "ONITY",
                        token = token
                )
        )

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifySuccess {
            assert(this == "")
        }
    }

    @Test
    fun `verify unhappy path for registerWithDTT where graphql is successful but the response contains an error`() = runTest {
        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns buildGQLSuccessWithError()

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifyFailure()
    }

    @Test
    fun `verify unhappy path for registerWithDTT where gql returns a failure`() = runTest {
        coEvery {
            mobileKeyService.getDeviceRegistrationToken(input = any())
        } returns EitherUtils.buildGQLFailureError(errorMessage = "errorMsg")

        val result = builder.registerWithDTT(
                lockVendor = lockVendor,
                deviceId = deviceId,
                propertyCode = propertyCode,
        )

        result.verifyFailure()
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidDeviceRegistrationTokenQuery.Data>> {
        return Either.Success(
                GQLResponse(
                        response = defaultData<AndroidDeviceRegistrationTokenQuery.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "deviceRegistrationToken"
                )
        )
    }
}
