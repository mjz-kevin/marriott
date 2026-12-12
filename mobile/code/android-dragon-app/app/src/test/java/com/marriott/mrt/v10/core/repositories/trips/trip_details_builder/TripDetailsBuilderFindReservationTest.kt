package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttFindMyReservationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TripDetailsBuilder covering FindReservation tests
 */
class TripDetailsBuilderFindReservationTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val CUSTOMER_ID = "5234444"
        private const val DEFAULT_ANY = "default"
        private const val DEFAULT_ERROR_TEXT = "Failed"
    }

    override fun builderProvider(): TripDetailsBuilder =
        TripDetailsBuilder(
            tripsAPIService = tripsAPIService, mobileKeyRepo = mobileKeyRepo,
            propertyInfoDao = propertyInfoDao, nuaStatusDao = nuaStatusDao,
            configDao = configDao, rewardsDao = rewardsDao,
            propertyPoliciesDao = propertyPoliciesDao, dateResolver = dateResolver,
            contentResolver = contentResolver, tripDao = tripDao
        )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    @Test
    fun `given findReservation is called and it fails, then we return a failure`() {
        mockFindReservation(isSuccessful = false)
        runTestAndVerifyFailure()
    }

    @Test
    fun `assert error on success with empty Items List in commerceOrder for findReservation`() {
        val errorMsg = "Empty Item List"
        runTestAndVerifyError(
                errorMsg = errorMsg,
                mockResponseMethod = ::buildSuccessfulOrderWithEmptyItemList
        )
    }

    @Test
    fun `assert error on success with null commerce order for findReservation`() {
        val errorMsg = "null order"
        runTestAndVerifyError(
                errorMsg = errorMsg,
                mockResponseMethod = ::buildSuccessfulNullCommerceOrderFindReservation
        )
    }

    @Test
    fun `assert failure on success with finding a cancelled Reservation`() {
        coEvery {
            tripsAPIService.findReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    includeAvailableNRPs = false
            )
        } returns buildSuccessfulOrderWithCancelledReservation()

        runTestAndVerifyFailure()
    }

    @Test
    fun `when findReservation succeeds for SRB, assert the confirmationNumber, firstName and lastName are correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidOrderInfo.Name::class,
                AndroidOrderInfo.Name(
                        givenName = "Test",
                        surname = "Account"
                )
        )
        mockFindReservation(isSuccessful = true)
        runTestAndVerifySuccess()
    }

    @Test
    fun `when findReservation succeeds for MRB, assert the confirmationNumber, firstName and lastName are correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidOrderInfo.Name::class,
                AndroidOrderInfo.Name(
                        givenName = "Test",
                        surname = "Account"
                )
        )
        mockFindReservation(
                isSuccessful = true,
                isMRB = true
        )
        runTestAndVerifySuccess()
    }

    /**
     * Runs the test to call findReservation and verify success
     */
    private fun runTestAndVerifySuccess() {
        runTest {
            // Action
            val result = builder.buildFindReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    existingModel = null
            )
            result.verifySuccess {
                with(this.second) {
                    confirmationNumber isEqualTo CONFIRMATION_NUMBER
                    primaryGuestInfo.firstName isEqualTo "Test"
                    primaryGuestInfo.lastName isEqualTo "Account"
                    customerId isEqualTo CUSTOMER_ID
                }
            }
        }
    }

    /**
     * Runs the test to call findReservation and verify error
     * @param errorMsg - error message to verify
     * @param mockResponseMethod - The function to buildMockResponse for error
     */
    private fun runTestAndVerifyError(
            errorMsg: String,
            mockResponseMethod: (input: String) ->
            Either.Success<GQLResponse<AndroidDttFindMyReservationQuery.Data>>
    ) {
        coEvery {
            tripsAPIService.findReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    includeAvailableNRPs = false
            )
        } returns mockResponseMethod(errorMsg)

        runTest {
            val result = builder.buildFindReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    existingModel = null
            )
            result.verifyError(message = errorMsg)
        }
    }

    /**
     * Runs the test to call findReservation and verify failure
     */
    private fun runTestAndVerifyFailure() {
        runTest {
            val result = builder.buildFindReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    existingModel = null
            )
            result.verifyFailure()
        }
    }

    /**
     * Mocks the findReservation call and sets up the necessary default data for the output of that call
     *
     * @param isSuccessful: true if we want the fetchTripDetails call to be successful
     * @param isMRB: true if we need more items in an order for MultiRoom scenario
     */
    private fun mockFindReservation(isSuccessful: Boolean, isMRB: Boolean = false) {
        val itemList = buildItemList(isMRB)
        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = itemList,
                        id = CONFIRMATION_NUMBER,
                        numberOfRooms = if (isMRB) 3 else 1,
                )
        )

        val expectedOutput: Either<GQLResponse<AndroidDttFindMyReservationQuery.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttFindMyReservationQuery.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }

        coEvery {
            tripsAPIService.findReservation(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    firstName = "Test",
                    lastName = "Account",
                    checkInDate = "2024-09-20",
                    includeAvailableNRPs = false
            )
        } returns expectedOutput
    }

    /**
    Builds item list for orderInfo based on SingleRoom or MultiRoom reservation
    @param isMRB: true if we need more items in an order for MultiRoom scenario
     */
    private fun buildItemList(isMRB: Boolean = false): List<AndroidOrderInfo.Item> {
        val itemList = mutableListOf(
                defaultData<AndroidOrderInfo.Item>().copy(
                        id = "$CONFIRMATION_NUMBER.=abcdefghijk",
                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                confirmationNumber = CONFIRMATION_NUMBER,
                        )
                )
        )
        if (isMRB) {
            //Add few more items if it is MRB
            itemList.add(
                    defaultData<AndroidOrderInfo.Item>().copy(
                            id = CONFIRMATION_NUMBER + 1 + ".=abcdefghijky",
                            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                    confirmationNumber = CONFIRMATION_NUMBER + 1,
                                    isCancellable = false,
                                    isModifiable = false
                            )

                    )
            )
            itemList.add(
                    defaultData<AndroidOrderInfo.Item>().copy(
                            id = CONFIRMATION_NUMBER + 2 + ".=abcdefghijklmnz",
                            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                    confirmationNumber = CONFIRMATION_NUMBER + 2,
                                    isCancellable = true,
                                    isModifiable = true
                            )
                    )
            )
        }
        return itemList
    }

    /**
     * Returns successful commerce order with cancellation number
     */
    private fun buildSuccessfulOrderWithCancelledReservation():
            Either.Success<GQLResponse<AndroidDttFindMyReservationQuery.Data>> {
        val orderInfoItem = defaultData<AndroidOrderInfo.Item>().copy(
                id = "$CONFIRMATION_NUMBER.=abcdefghijk",
                basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        confirmationNumber = CONFIRMATION_NUMBER,
                        cancellationNumber = "1234567"
                )
        )
        val orderInfo = defaultData<AndroidOrderInfo>().copy(
                items = listOf(orderInfoItem),
                id = CONFIRMATION_NUMBER,
        )
        return buildSuccessfulOrderWithError(
                errorMsg = "",
                orderInfo = orderInfo
        )
    }

    /**
     * Returns null commerce order on success
     */
    private fun buildSuccessfulNullCommerceOrderFindReservation(
            errorMsg: String
    ): Either.Success<GQLResponse<AndroidDttFindMyReservationQuery.Data>> {
        return buildSuccessfulOrderWithError(
                errorMsg = errorMsg,
                orderInfo = null
        )
    }

    /**
     * Returns commerce order with empty items on success
     */
    private fun buildSuccessfulOrderWithEmptyItemList(
            errorMsg: String
    ): Either.Success<GQLResponse<AndroidDttFindMyReservationQuery.Data>> {
        val orderInfo = defaultData<AndroidOrderInfo>().copy(
                id = "123",
                items = emptyList()
        )
        return buildSuccessfulOrderWithError(
                errorMsg = errorMsg,
                orderInfo = orderInfo
        )
    }

    private fun buildSuccessfulOrderWithError(orderInfo: AndroidOrderInfo?, errorMsg: String):
            Either.Success<GQLResponse<AndroidDttFindMyReservationQuery.Data>> {
        val orderByFactor = AndroidDttFindMyReservationQuery.OrderByFactor(
                __typename = "AndroidOrderInfo",
                androidOrderInfo = orderInfo,
                androidDttResponseStatus = null,
        )
        val order = AndroidDttFindMyReservationQuery.Order(
                orderByFactor = orderByFactor
        )

        val responseData = AndroidDttFindMyReservationQuery.Data(
                AndroidDttFindMyReservationQuery.Commerce(
                        order = order
                )
        )
        return Either.Success(
                GQLResponse(
                        response = responseData,
                        hasError = true,
                        error = listOf(newApolloError(message = errorMsg)),
                        operationName = "Trips Service"
                )
        )
    }
}
