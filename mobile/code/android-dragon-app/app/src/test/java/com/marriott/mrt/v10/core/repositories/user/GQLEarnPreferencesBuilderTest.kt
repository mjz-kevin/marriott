package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateLoyaltyRewardsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLEarnPreferencesBuilderTest : MarriottBaseBuilderTest<GQLEarnPreferencesBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    override fun builderProvider(): GQLEarnPreferencesBuilder =
            GQLEarnPreferencesBuilder(userGQLService)

    @Test
    fun `given updateLoyaltyRewards request with isHpCurrencySelected is true when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkEarnPreferenceSuccessGQLData()
        setupBuilder()

        coEvery { userGQLService.updateLoyaltyRewards(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val earnPreferenceResponse = builder.build(
                    customerId = "customerId",
                    eTag = "eTag",
                    isHpCurrencySelected = true,
                    currencyCode = "currencyCode",
                    accountNumber = "accountNumber",
                    airLineCode = "airLineCode"
            ) as? Either.Success
            //then
            assert(earnPreferenceResponse?.value != null)
            earnPreferenceResponse?.verifySuccess()
        }
    }

    @Test
    fun `given updateLoyaltyRewards request with isHpCurrencySelected is false when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkEarnPreferenceSuccessGQLData()
        setupBuilder()

        coEvery { userGQLService.updateLoyaltyRewards(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val earnPreferenceResponse = builder.build(
                    customerId = "customerId",
                    eTag = "eTag",
                    isHpCurrencySelected = false,
                    currencyCode = "currencyCode",
                    accountNumber = "accountNumber",
                    airLineCode = "airLineCode"
            ) as? Either.Success
            //then
            assert(earnPreferenceResponse?.value != null)
            earnPreferenceResponse?.verifySuccess()
        }
    }

    @Test
    fun `given updateLoyaltyRewards when error in updateLoyaltyRewards api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.updateLoyaltyRewards(any()) } returns Either.Failure(
                reason = GQLError(operationName = "Error Update Loyalty Rewards")
        )
        //when
        runTest {
            val earnPreferenceResponse = builder.build(
                    customerId = "customerId",
                    eTag = "eTag",
                    isHpCurrencySelected = true,
                    currencyCode = "currencyCode",
                    accountNumber = "accountNumber",
                    airLineCode = "airLineCode"
            ) as? Either.Failure
            //then
            earnPreferenceResponse?.verifyError()
        }
    }

    @Test
    fun `given updateLoyaltyRewards request is called then verify GQL Success value if api is success with response hasError`() {
        //given
        setupBuilder()
        coEvery { userGQLService.updateLoyaltyRewards(any()) } returns Either.Success(
                DataDefaults.defaultData<GQLResponse<AndroidUpdateLoyaltyRewardsMutation.Data>>()
                        .copy(
                                hasError = true
                        )
        )
        //when
        runTest {
            val earnPreferenceResponse = builder.build(
                    customerId = "customerId",
                    eTag = "eTag",
                    isHpCurrencySelected = true,
                    currencyCode = "currencyCode",
                    accountNumber = "accountNumber",
                    airLineCode = "airLineCode"
            ) as? Either.Failure
            //then
            earnPreferenceResponse?.verifyError()
        }
    }

    private fun mockkEarnPreferenceSuccessGQLData(): GQLResponse<AndroidUpdateLoyaltyRewardsMutation.Data> {
        val loyaltyRewards =
                DataDefaults.defaultData<AndroidUpdateLoyaltyRewardsMutation.UpdateLoyaltyRewards>()
                        .copy(
                                status = listOf(
                                        AndroidUpdateLoyaltyRewardsMutation.Status(
                                                __typename = "UpdateLoyaltyRewardsMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = 200,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidUpdateLoyaltyRewardsMutation.Data(
                updateLoyaltyRewards = loyaltyRewards
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidUpdateLoyaltyRewardsMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

}
