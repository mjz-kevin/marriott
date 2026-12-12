package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidYearlyQuery
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPreviousYearsNightsDetailSummaryBuilderTest :
    MarriottBaseBuilderTest<GQLPreviousYearsNightsDetailSummaryBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLPreviousYearsNightsDetailSummaryBuilder =
            GQLPreviousYearsNightsDetailSummaryBuilder(userGQLService)

    @Test
    fun `given fetchPreviousYearsNightsDetailsSummery called when response is failure then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery {
            userGQLService.fetchPreviousYearsNightsDetailsSummery(
                    any(), any(), any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "Data is NULL or blank")
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.build(
                    customerId = "customerId",
                    startYear = 2020,
                    endYear = 2024
            ) as? Either.Failure
            //then
            updatePhoneNumberResponse?.verifyError()
        }
    }

    @Test
    fun `given fetchPreviousYearsNightsDetailsSummery request is called and when response is success then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkFetchPreviousYearsNightsDetailsSummarySuccessGQLData()
        setupBuilder()
        coEvery {
            userGQLService.fetchPreviousYearsNightsDetailsSummery(
                    any(), any(), any()
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.build(
                    customerId = "customerId",
                    startYear = 2020,
                    endYear = 2024
            ) as? Either.Success
            //then
            assert(updatePhoneNumberResponse?.value != null)
            updatePhoneNumberResponse?.verifySuccess()
        }
    }

    @Test
    fun `given fetchPreviousYearsNightsDetailsSummery request called and when response is success with data error then verify api is success with data error`() {
        //given
        setupBuilder()
        coEvery {
            userGQLService.fetchPreviousYearsNightsDetailsSummery(
                    any(), any(), any()
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidYearlyQuery.Data>>()
                        .copy(
                                hasError = true
                        )
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.build(
                    customerId = "customerId",
                    startYear = 2020,
                    endYear = 2024
            ) as? Either.Failure
            //then
            updatePhoneNumberResponse?.verifyError()
        }
    }

    private fun mockkFetchPreviousYearsNightsDetailsSummarySuccessGQLData(): GQLResponse<AndroidYearlyQuery.Data> {
        val customerQueryInformation =
                defaultData<AndroidYearlyQuery.Customer>()
                        .copy(
                                loyaltyInformation = defaultData<AndroidYearlyQuery.LoyaltyInformation>().copy(
                                        rewardsSummary = defaultData<AndroidYearlyQuery.RewardsSummary>().copy(
                                                listOf(
                                                        AndroidYearlyQuery.Yearly(
                                                                year = 2021,
                                                                nonStayNights = 1,
                                                                nonStayNightsDetails = defaultData(),
                                                                paidNights = 1,
                                                                redemptionNights = 1,
                                                                stayNights = 1,
                                                                totalNights = 1,
                                                                totalRevenue = 123

                                                        )
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidYearlyQuery.Data(
                customer = customerQueryInformation
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidYearlyQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

}
