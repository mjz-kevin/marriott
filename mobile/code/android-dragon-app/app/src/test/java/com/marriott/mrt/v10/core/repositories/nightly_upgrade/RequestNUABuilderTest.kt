package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any

/**
 * Unit test class for RequestNUABuilder
 */
class RequestNUABuilderTest : MarriottBaseBuilderTest<RequestNUABuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val PROPERTY_ID = "BOSLW"
        private const val DEFAULT_ERROR_TEXT = "Stubbed NUA upgrade error"
    }

    override fun builderProvider(): RequestNUABuilder =
            RequestNUABuilder(
                    tripsService = tripsAPIService
            )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given submitNUARequest is called, when response is success then validate happy path`() = runTest {
        mockSubmitNUARequest(true)
        val result = buildSubmitRequest()
        result.verifySuccess()
    }

    @Test
    fun `given submitNUARequest is called with with default sourceRate, when response is success then validate happy path`() = runTest {
        mockSubmitNUARequest(true)
        val result = buildSubmitRequest(sourceOfRate = null)
        result.verifySuccess()
    }

    @Test
    fun `given submitNUARequest is called, when error in the response, then validate API error`() = runTest {
        mockSubmitNUARequest(false)
        val result = buildSubmitRequest()
        result.verifyFailure {
            this.message isEqualTo DEFAULT_ERROR_TEXT
        }
    }

    /**
     * Calls submit request for NUA method and returns the result
     * @return Either<Unit, ApiError>
     */
    private suspend fun buildSubmitRequest(
            sourceOfRate: ProductRateSource? = ProductRateSource.MARSHA
    ): Either<Unit, ApiError> {
        return builder.submitNUATripRequest(
                tripId = CONFIRMATION_NUMBER,
                propertyId = PROPERTY_ID,
                reservationRevisionNumber = 1,
                orderRevisionNumber = 1,
                sourceOfRate = sourceOfRate,
                selectedUpgrades = listOf("eee"),
                uxlMigrationStatus = any()
        )
    }

    /**
     * Mocks the CreateAwardOrder mutation and returns success or failure
     */
    private fun mockSubmitNUARequest(
            isSuccessful: Boolean
    ) {
        val expectedOutput: Either<GQLResponse<AndroidDttCreateAwardOrderMutation.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttCreateAwardOrderMutation.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }

        coEvery {
            tripsAPIService.createNUAOrder(
                    nuaAwardRequestInput = any(),
                    uxlMigrationStatus = any()
            )
        } returns expectedOutput
    }
}
