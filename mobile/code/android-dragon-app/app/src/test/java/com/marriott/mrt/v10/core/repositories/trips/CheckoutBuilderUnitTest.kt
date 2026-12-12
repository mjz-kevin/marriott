package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckOutMutation
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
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
 * Unit test for CheckoutBuilder.kt
 */
class CheckoutBuilderUnitTest : MarriottBaseBuilderTest<CheckoutBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    override fun builderProvider(): CheckoutBuilder =
            CheckoutBuilder(tripsService = tripsService)

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert success when createDigitalCheckOut returns a successful response with no errors`() {
        coEvery {
            tripsService.createDigitalCheckOut(any(), any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.submitCheckout(
                    params = defaultData<DTTSubmitCheckoutParams>()
            )

            result.verifySuccess()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckOut returns a successful response with errors on the query response`() {
        coEvery {
            tripsService.createDigitalCheckOut(any(), any())
        } returns Either.Success(
                GQLResponse(
                        response = defaultData<AndroidCreateDigitalCheckOutMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "createDigitalCheckOut"
                )
        )

        runTest {
            val result = builder.submitCheckout(params = defaultData<DTTSubmitCheckoutParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckOut returns a successful response with digital key errors`() {
        registerDefaultValue(
                AndroidCreateDigitalCheckOutMutation.OnHotelOpsCreateDigitalCheckOutResponseErrors(
                        errors = listOf(
                                defaultData<AndroidCreateDigitalCheckOutMutation.Error>()
                        )
                )
        )

        coEvery {
            tripsService.createDigitalCheckOut(any(), any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        runTest {
            val result = builder.submitCheckout(params = defaultData<DTTSubmitCheckoutParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when createDigitalCheckOut returns a failure response`() {
        coEvery {
            tripsService.createDigitalCheckOut(any(), any())
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.submitCheckout(params = defaultData<DTTSubmitCheckoutParams>())
            result.verifyFailure()
        }
    }
}
