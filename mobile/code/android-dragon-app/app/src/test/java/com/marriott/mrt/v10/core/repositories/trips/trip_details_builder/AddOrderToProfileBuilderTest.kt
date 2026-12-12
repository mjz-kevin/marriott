package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttAddOrderToProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceAddOrderToProfileInput
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.repositories.trips.AddOrderToProfileBuilder
import com.marriott.mrt.v10.core.repositories.trips.DTTAddOrderToProfileParams
import com.marriott.mrt.v10.core.repositories.trips.OrderIds
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for AddOrderToProfileBuilder covering all possible test cases.
 */
class AddOrderToProfileBuilderTest : MarriottBaseBuilderTest<AddOrderToProfileBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)

    companion object {
        private const val FIRST_NAME = "JOHN"
        private const val LAST_NAME = "ANDROID"
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val CUSTOMER_ID = "1666"
        private const val ORDER_ID = "101001"
        private const val LINE_ITEM_ID = "1"
        private const val DEFAULT_ANY = "default"
        private const val DEFAULT_ERROR_TEXT = "Failed"
        private const val PROPERTY_CODE = "ABC"
        private const val REQUESTED_BY = "999"
        private const val REWARDS_NUMBER = "123"
    }

    override fun builderProvider(): AddOrderToProfileBuilder =
            AddOrderToProfileBuilder(
                    tripsAPIService = tripsAPIService
            )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    @Test
    fun `given addOrderToProfile is called and it successful, then we return a succeeds`() {
        mockAddOrderToProfile(isSuccessful = true)
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this isEqualTo CONFIRMATION_NUMBER
            }
        }
    }

    @Test
    fun `assert error on success with null commerce order for addOrderToProfile`() {
        val errorMsg = "Null response for Order Id"
        coEvery {
            tripsAPIService.addOrderToProfile(any(), any())
        } returns buildSuccessfulOrderWithError()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifyError(message = errorMsg)
        }
    }

    @Test
    fun `given addOrderToProfile is called and it fails, then we return a failure`() {
        mockAddOrderToProfile(isSuccessful = false)
        runTestAndVerifyFailure()
    }

    @Test
    fun `assert response id on success with empty commerce id for addOrderToProfile`() {
        registerDefaultValue(
                AndroidDttAddOrderToProfileMutation.OnCommerceOrder::class,
                defaultData<AndroidDttAddOrderToProfileMutation.OnCommerceOrder>().copy(
                        id = ""
                )
        )
        coEvery {
            tripsAPIService.addOrderToProfile(any(), any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidDttAddOrderToProfileMutation.Data>()
        )
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this isNotEqualTo CONFIRMATION_NUMBER
            }
        }
    }

    @Test
    fun `given addOrderToProfile is called and check response status succeeds`() {
        registerDefaultValue(
                defaultData<AndroidDttAddOrderToProfileMutation.AddOrderToProfile>().copy(
                        __typename = "ResponseSuccess",
                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                code = "SUCCESS",
                                httpStatus = 200
                        )
                )
        )
        mockAddOrderToProfile(true)
        runTest {
            val result = addOrderToProfile()
            result.verifySuccess {
                val response =
                        this.response?.commerce?.order?.addOrderToProfile?.androidDttResponseStatus
                response?.code isEqualTo "SUCCESS"
                response?.httpStatus isEqualTo 200
            }
        }
    }

    /**
     * Calls Builder.build method and returns the result
     * @return Either<String, ApiError>
     */
    private suspend fun fetchResultForBuildMethod() =
            builder.build(
                DTTAddOrderToProfileParams(
                    orderIds = OrderIds(
                        orderId = ORDER_ID,
                        orderTransactionTripId = CONFIRMATION_NUMBER,
                        lineItemId = LINE_ITEM_ID,
                    ),
                    customerId = CUSTOMER_ID,
                    firstAndLastName = Pair(FIRST_NAME, LAST_NAME),
                    propertyId = PROPERTY_CODE,
                    orderRevisionNumber = 0,
                    reservationRevisionNumber = 0,
                    uxlMigrationStatus = null,
                    requestedBy = REQUESTED_BY,
                    rewardsNumber = REWARDS_NUMBER
                )
            )

    /**
     * Run the test to call addOrderToProfile and verify failure
     */
    private fun runTestAndVerifyFailure() {
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifyFailure {
                this.message isEqualTo DEFAULT_ERROR_TEXT
            }
        }
    }

    /**
     * Mocks the AddOrderToProfile call and sets up the necessary default data for the output of that call
     * @param isSuccessful: true if we want the AddOrderToProfile call to be successful
     */
    private fun mockAddOrderToProfile(isSuccessful: Boolean) {
        registerDefaultValue(
                AndroidDttAddOrderToProfileMutation.OnCommerceOrder::class,
                defaultData<AndroidDttAddOrderToProfileMutation.OnCommerceOrder>().copy(
                        id = CONFIRMATION_NUMBER
                )
        )
        val expectedOutput: Either<GQLResponse<AndroidDttAddOrderToProfileMutation.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttAddOrderToProfileMutation.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(
                            DEFAULT_ERROR_TEXT
                    )
                }

        coEvery {
            tripsAPIService.addOrderToProfile(any(), any())
        } returns expectedOutput
    }

    /**
     * Call addOrderToProfile trips service
     */
    private suspend fun addOrderToProfile() = tripsAPIService.addOrderToProfile(
            CommerceAddOrderToProfileInput(
                    customerId = CUSTOMER_ID.toOptional(),
                    orderId = ORDER_ID,
                    confirmationNumber = CONFIRMATION_NUMBER,
                    givenName = FIRST_NAME,
                    surname = LAST_NAME,
                    propertyId = PROPERTY_CODE,
                    orderRevisionNumber = 0,
                    reservationRevisionNumber = 0,
                    requestedBy = REQUESTED_BY.toOptional()
            ),
            null
    )

    /**
     * Set CommerceOrder null and check success order with error
     */
    private fun buildSuccessfulOrderWithError(): Either.Success<GQLResponse<AndroidDttAddOrderToProfileMutation.Data>> {
        val addOrderToProfile =
                defaultData<AndroidDttAddOrderToProfileMutation.AddOrderToProfile>().copy(
                        __typename = "CommerceOrder",
                        onCommerceOrder = null
                )
        val responseData = AndroidDttAddOrderToProfileMutation.Data(
                commerce = AndroidDttAddOrderToProfileMutation.Commerce(
                        order = AndroidDttAddOrderToProfileMutation.Order(
                                addOrderToProfile = addOrderToProfile
                        )
                )
        )
        return Either.Success(
                GQLResponse(
                        response = responseData,
                        hasError = true,
                        error = listOf(newApolloError(message = "Null response for Order Id")),
                        operationName = "Trips Service"
                )
        )
    }
}
