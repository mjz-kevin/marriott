package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCancelAwardOrderMutation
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
 * Unit tests for CancelNuaBuilder covering all possible test cases.
 */
class CancelNuaBuilderTest : MarriottBaseBuilderTest<CancelNUABuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val PROPERTY_ID = "BOSLW"
        private const val DEFAULT_ERROR_TEXT = "Failed to Retrieve NUA data"
    }

    override fun builderProvider(): CancelNUABuilder =
            CancelNUABuilder(tripsService = tripsAPIService)

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given cancelNUAOrder is called, when response is success then validate happy path`() =
            runTest {
                mockCancelNUA(true)
                val result = buildCancelNUARequest()
                result.verifySuccess()
            }

    @Test
    fun `given cancelNUAOrder is called, when error in the response, then validate API error`() =
            runTest {
                mockCancelNUA(false)
                val result = buildCancelNUARequest()
                result.verifyFailure {
                    this.message isEqualTo DEFAULT_ERROR_TEXT
                }
            }

    /**
     * Mocks the cancelNUA call and sets up the necessary default data for the output of that call
     */
    private fun mockCancelNUA(isSuccessful: Boolean) {
        val expectedOutput: Either<GQLResponse<AndroidDttCancelAwardOrderMutation.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttCancelAwardOrderMutation.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }
        coEvery {
            tripsAPIService.cancelNUAOrder(
                    cancelAwardInput = any(),
                    uxlMigrationStatus = any()
            )
        } returns expectedOutput
    }

    /**
     * Calls Builder.submitCancelNUARequest method and returns the result
     * @return Either<Unit, ApiError>
     */
    private suspend fun buildCancelNUARequest(
            sourceOfRate: ProductRateSource? = ProductRateSource.MARSHA
    ): Either<Unit, ApiError> {
        return builder.submitCancelNUARequest(
                confirmationNumber = CONFIRMATION_NUMBER,
                propertyId = PROPERTY_ID,
                orderRevisionNumber = 1,
                reservationRevisionNumber = 1,
                sourceOfRate = sourceOfRate,
                uxlMigrationStatus = any()
        )
    }
}
