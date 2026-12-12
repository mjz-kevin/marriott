package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountActivityQuery
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class GQLAccountActivityBuilderTest : MarriottBaseBuilderTest<GQLAccountActivityBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    override fun builderProvider() = GQLAccountActivityBuilder(userGQLService, dateResolver)

    @Test
    fun `given accountActivityService request being called when typeName = {LoyaltyAccountActivity} and response is success then validate success response`() {
        //given
        coEvery {
            userGQLService.fetchUserAccountActivities(
                    customerId = "customerId",
                    numberOfMonthsSelected = 6
            )
        } returns Either.Success(mockkAccountActivityGQLData(typeName = "LoyaltyAccountActivity"))
        setupBuilder()

        runTest {
            //when
            val loyaltyAccountActivityResponse = builder.build(
                    existingModel = defaultData<UserAccountActivityModel>(),
                    customerId = "customerId",
                    numberOfMonths = 6
            ) as? Either.Success

            //then
            assert(loyaltyAccountActivityResponse != null)
            loyaltyAccountActivityResponse?.verifySuccess {
                nightsThisYear isEqualTo 30
            }
        }
    }

    @Test
    fun `given accountActivityService request being called when typeName = {LoyaltyAccountAwardActivity} and response is success then validate success response`() {
        //given
        coEvery {
            userGQLService.fetchUserAccountActivities(
                    customerId = "customerId",
                    numberOfMonthsSelected = 6
            )
        } returns Either.Success(
                mockkAccountActivityGQLData(typeName = "LoyaltyAccountAwardActivity")
        )
        setupBuilder()

        runTest {
            //when
            val loyaltyAccountActivityResponse = builder.build(
                    existingModel = defaultData<UserAccountActivityModel>(),
                    customerId = "customerId",
                    numberOfMonths = 6
            ) as? Either.Success

            //then
            assert(loyaltyAccountActivityResponse != null)
            loyaltyAccountActivityResponse?.verifySuccess {
                nightsThisYear isEqualTo 30
            }
        }
    }

    @Test
    fun `given accountActivityService request being called when response is success then validate success response`() {
        //given
        coEvery {
            userGQLService.fetchUserAccountActivities(
                    customerId = "customerId",
                    numberOfMonthsSelected = 6
            )
        } returns Either.Success(defaultData<GQLResponse<AndroidUserAccountActivityQuery.Data>>())
        setupBuilder()

        runTest {
            //when
            val loyaltyAccountActivityResponse = builder.build(
                    existingModel = defaultData<UserAccountActivityModel>(),
                    customerId = "customerId",
                    numberOfMonths = 6
            ) as? Either.Success

            //then
            assert(loyaltyAccountActivityResponse != null)
            loyaltyAccountActivityResponse?.verifySuccess()
        }
    }

    @Test
    fun `given accountActivityService request being called when customerId is blank and response is failure then validate failure response`() {
        //given
        setupBuilder()

        runTest {
            //when
            val loyaltyAccountActivityResponse = builder.build(
                    existingModel = defaultData<UserAccountActivityModel>(),
                    customerId = "",
                    numberOfMonths = 6
            ) as? Either.Failure

            //then
            loyaltyAccountActivityResponse?.verifyError(message = "Customer Id is NULL or blank")
        }
    }

    @Test
    fun `given accountActivityService request being called when response is failure then validate failure response`() {
        //given
        coEvery {
            userGQLService.fetchUserAccountActivities(
                    customerId = "customerId",
                    numberOfMonthsSelected = 6
            )
        } returns Either.Failure(buildGQLError())
        setupBuilder()

        runTest {
            //when
            val loyaltyAccountActivityResponse = builder.build(
                    existingModel = defaultData<UserAccountActivityModel>(),
                    customerId = "customerId",
                    numberOfMonths = 6
            ) as? Either.Failure

            //then
            loyaltyAccountActivityResponse?.verifyError(message = "GQL_error")
        }
    }

    private fun mockkAccountActivityGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError>? = emptyList(),
            typeName: String = "LoyaltyAccountActivity"
    ): GQLResponse<AndroidUserAccountActivityQuery.Data> {
        val accountActivityResponse = defaultData<AndroidUserAccountActivityQuery.Data>().copy(
                loyaltyInformation = defaultData<AndroidUserAccountActivityQuery.LoyaltyInformation>().copy(
                        accountActivity = defaultData<AndroidUserAccountActivityQuery.AccountActivity>().copy(
                                pageInfo = any(),
                                edges = when (typeName) {
                                    "LoyaltyAccountActivity" -> {
                                        listOf(
                                                defaultData<AndroidUserAccountActivityQuery.Edge>().copy(
                                                        node = defaultData<AndroidUserAccountActivityQuery.Node>().copy(
                                                                __typename = "LoyaltyAccountActivity",
                                                                onLoyaltyAccountActivity = buildLoyaltyAccountActivityModel()
                                                        )
                                                )
                                        )
                                    }

                                    "LoyaltyAccountAwardActivity" -> {
                                        listOf(
                                                defaultData<AndroidUserAccountActivityQuery.Edge>().copy(
                                                        node = defaultData<AndroidUserAccountActivityQuery.Node>().copy(
                                                                __typename = "LoyaltyAccountAwardActivity",
                                                                onLoyaltyAccountAwardActivity = buildLoyaltyAccountAwardActivityModel()
                                                        )
                                                )
                                        )
                                    }

                                    else -> {
                                        emptyList()
                                    }
                                }

                        ),
                        rewardsSummary = buildRewardsSummary()
                )
        )
        return defaultData<GQLResponse<AndroidUserAccountActivityQuery.Data>>().copy(
                response = accountActivityResponse,
                hasError = hasError,
                error = errors
        )
    }

    private fun buildLoyaltyAccountActivityModel() =
            defaultData<AndroidUserAccountActivityQuery.OnLoyaltyAccountActivity>().copy(
                    postDate = "2022-03-15",
                    startDate = "2022-03-15",
                    endDate = "2023-03-15",
                    type = defaultData<AndroidUserAccountActivityQuery.Type2>().copy(
                            code = "code",
                            description = "description"
                    ),
                    properties = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Property2>().copy(
                                    id = "ABCD"
                            )
                    ),
                    totalEarning = 1000.00,
                    isQualifyingActivity = true,
                    baseEarning = 2000.00,
                    eliteEarning = 1000.00,
                    extraEarning = 500.00,
                    actions = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Action1>().copy(
                                    type = defaultData<AndroidUserAccountActivityQuery.Type3>().copy(
                                            code = "code",
                                            description = "description"
                                    ),
                                    actionDate = "2023-03-15",
                                    totalEarning = 3000.00
                            )
                    )
            )

    private fun buildLoyaltyAccountAwardActivityModel() =
            defaultData<AndroidUserAccountActivityQuery.OnLoyaltyAccountAwardActivity>().copy(
                    postDate = "2022-03-15",
                    startDate = "2022-03-15",
                    endDate = "2023-03-15",
                    type = defaultData<AndroidUserAccountActivityQuery.Type1>().copy(
                            code = "code",
                            description = "description"
                    ),
                    properties = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Property1>().copy(
                                    id = "ABCD"
                            )
                    ),
                    count = 5,
                    awardType = defaultData<AndroidUserAccountActivityQuery.AwardType>().copy(
                            code = "code",
                            description = "description"
                    ),
                    actions = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Action>().copy(
                                    status = defaultData<AndroidUserAccountActivityQuery.Status>().copy(
                                            code = "code",
                                            description = "description"
                                    )
                            )
                    )
            )

    private fun buildRewardsSummary() =
            defaultData<AndroidUserAccountActivityQuery.RewardsSummary>().copy(
                    monthly = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Monthly>().copy(
                                    startDate = "2022-03-15",
                                    endDate = "2023-03-15",
                                    pointsEarned = 1000.00,
                                    previousPointsBalance = 500.00,
                                    endingPointsBalance = 300.00
                            )
                    ),
                    yearly = listOf(
                            defaultData<AndroidUserAccountActivityQuery.Yearly>().copy(
                                    totalNights = 30
                            )
                    )
            )

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "AccountActivityService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", "403")),
            nonStandardFields = any()
    )
}
