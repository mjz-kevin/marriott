package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.repositories.trips.CreateDigitalKeyBuilder
import com.marriott.mrt.v10.core.repositories.trips.DTTCreateDigitalKeyParams
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CreateDigitalKeyBuilder
 */
class CreateDigitalKeyBuilderUnitTest : MarriottBaseBuilderTest<CreateDigitalKeyBuilder>() {

    private var tripsService: TripsService = mockk(relaxed = true)

    companion object {
        private const val OS_VERSION = "osVersion"
        private const val MANUFACTURER = "manufacturer"
        private const val MODEL = "model"
    }
    override fun builderProvider(): CreateDigitalKeyBuilder =
            CreateDigitalKeyBuilder(tripsService = tripsService)

    @Before
    fun setupTest() {
        setupBuilder()
        registerDefaultValue(MobileKeyVendor.SAFLOK)
        mockkObject(DeviceUtils.BuildInfo)

        every {
            DeviceUtils.BuildInfo.releaseVersion()
        } returns OS_VERSION

        every {
            DeviceUtils.BuildInfo.manufacturer()
        } returns MANUFACTURER

        every {
            DeviceUtils.BuildInfo.model()
        } returns MODEL
    }

    override fun tearDown() {
        unmockkObject(DeviceUtils.BuildInfo)
        super.tearDown()
    }

    @Test
    fun `assert success when createDigitalKey returns a successful response with valid data`() {
        coEvery {
            tripsService.createDigitalKey(any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.createDigitalKey(
                    params = defaultData<DTTCreateDigitalKeyParams>()
            )

            result.verifySuccess()
        }
    }

    @Test
    fun `assert failure when createDigitalKey returns a successful response with errors on the query response`() {
        coEvery {
            tripsService.createDigitalKey(any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidCreateDigitalKeyMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "digitalKeyShareToken"
                )
        )

        runTest {
            val result = builder.createDigitalKey(params = defaultData<DTTCreateDigitalKeyParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalKey returns a successful response with digital key errors`() {
        registerDefaultValue(
                AndroidCreateDigitalKeyMutation.DigitalKeyError::class,
                AndroidCreateDigitalKeyMutation.DigitalKeyError(
                        __typename = "DigitalKeyError",
                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                __typename = "AndroidDttResponseStatus",
                                httpStatus = 404,
                                code = "code",
                                errors = listOf(
                                        AndroidDttResponseStatus.Error(
                                                code = "code",
                                                message = "error"
                                        )
                                )
                        )
                )
        )
        registerDefaultValue(
                AndroidCreateDigitalKeyMutation.OnHotelOpsCreateDigitalKeyErrors(
                        digitalKeyErrors = listOf(
                                defaultData<AndroidCreateDigitalKeyMutation.DigitalKeyError>()
                        )
                )
        )

        coEvery {
            tripsService.createDigitalKey(any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.createDigitalKey(params = defaultData<DTTCreateDigitalKeyParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalKey returns a failure response`() {
        coEvery {
            tripsService.createDigitalKey(any())
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.createDigitalKey(params = defaultData<DTTCreateDigitalKeyParams>())
            result.verifyFailure()
        }
    }
}
