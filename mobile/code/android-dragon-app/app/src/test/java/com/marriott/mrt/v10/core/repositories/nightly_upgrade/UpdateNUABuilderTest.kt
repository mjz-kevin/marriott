package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttUpdateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any

/**
 * Unit test class for UpdateNUABuilder
 */
class UpdateNUABuilderTest : MarriottBaseBuilderTest<UpdateNUABuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val PROPERTY_ID = "BOSLW"
        private const val DEFAULT_ERROR_TEXT = "Stubbed NUA upgrade error"
    }

    override fun builderProvider(): UpdateNUABuilder =
            UpdateNUABuilder(
                    tripsService = tripsAPIService
            )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `given updateNUA request is called and when response is success, then validate happy path`() = runTest {
        val result = mockSubmitNUARequest(true)
        result.verifySuccess()
    }

    @Test
    fun `given updateNUA request is called and when error in response then validate API error`() = runTest {
        val result = mockSubmitNUARequest(false)
        // Verify
        result.verifyFailure {
            this.message isEqualTo DEFAULT_ERROR_TEXT
        }
    }

    /**
     * Calls submit request for NUA method and returns the result
     * @return Either<Unit, ApiError>
     */
    private suspend fun mockSubmitNUARequest(
            isSuccessful: Boolean
    ): Either<Unit, ApiError> {
        val expectedOutput: Either<GQLResponse<AndroidDttUpdateAwardOrderMutation.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttUpdateAwardOrderMutation.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }

        coEvery {
            tripsAPIService.updateNUAOrder(
                    input = any(),
                    uxlMigrationStatus = any()
            )
        } returns expectedOutput

        return builder.submitTripNUAUpdateOrder(
                tripId = CONFIRMATION_NUMBER,
                propertyId = PROPERTY_ID,
                reservationRevisionNumber = 1,
                orderRevisionNumber = 1,
                selectedUpgrades = listOf("eee"),
                uxlMigrationStatus = any()
        )
    }
}
