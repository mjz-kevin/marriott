package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckInMutation
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit test for CheckInBuilder.kt
 */
class CheckInBuilderUnitTest : MarriottBaseBuilderTest<CheckInBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun builderProvider(): CheckInBuilder =
            CheckInBuilder(tripsService = tripsService, contentResolver = contentResolver)

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert success when createDigitalCheckIn returns a successful response with no errors`() {
        coEvery {
            tripsService.createDigitalCheckIn(any(), any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.submitCheckIn(
                    params = defaultData<DTTSubmitCheckInParams>()
            )

            result.verifySuccess()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckIn returns a successful response with errors on the query response`() {
        coEvery {
            tripsService.createDigitalCheckIn(any(), any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidCreateDigitalCheckInMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "createDigitalCheckIn"
                )
        )

        runTest {
            val result = builder.submitCheckIn(params = defaultData<DTTSubmitCheckInParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckIn returns a successful response with digital key errors`() {
        registerDefaultValue(
                AndroidCreateDigitalCheckInMutation.OnHotelOpsCreateDigitalCheckInResponseErrors(
                        errors = listOf(
                                defaultData<AndroidCreateDigitalCheckInMutation.Error>()
                        )
                )
        )

        coEvery {
            tripsService.createDigitalCheckIn(any(), any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.submitCheckIn(params = defaultData<DTTSubmitCheckInParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckIn returns a failure response`() {
        coEvery {
            tripsService.createDigitalCheckIn(any(), any())
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.submitCheckIn(params = defaultData<DTTSubmitCheckInParams>())
            result.verifyFailure()
        }
    }
}
