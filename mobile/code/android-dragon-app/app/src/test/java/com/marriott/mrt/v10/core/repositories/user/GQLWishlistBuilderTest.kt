package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCustomerWishlistMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerWishlistQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseMessage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.WishlistGQLService
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.wishlist.GQLWishlistBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Date

class GQLWishlistBuilderTest : MarriottBaseBuilderTest<GQLWishlistBuilder>() {

    private val wishlistGQLService: WishlistGQLService = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    override fun builderProvider(): GQLWishlistBuilder =
            GQLWishlistBuilder(wishlistGQLService, featureFlagRepository)

    @Test
    fun `given customerId is empty when initiate getCustomerWishlist api call then verify GQL Error Response`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery { wishlistGQLService.getCustomerWishlist("", emptyMap()) } returns Either.Failure(
                reason = GQLError(operationName = "Customer Id is empty")
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.build(
                    customerId = "",
                    existingModel = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    @Test
    fun `given customerId when initiate getCustomerWishlist api call then verify GQL Success with Error Response`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_WILDCARD_SUPPORT_FEATURE
            )
        } returns true
        coEvery {
            wishlistGQLService.getCustomerWishlist(
                    "customerId", any()
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidCustomerWishlistQuery.Data>>()
                        .copy(
                                hasError = true,
                                error = getErrorList()
                        )
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    @Test
    fun `given customerId when initiate getCustomerWishlist api called then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkCustomerWishlistSuccessGQLData()
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_WILDCARD_SUPPORT_FEATURE
            )
        } returns true
        coEvery {
            wishlistGQLService.getCustomerWishlist(
                    "customerId", any()
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifySuccess()
        }
    }

    @Test
    fun `given customerId when initiate getCustomerWishlist api called with wishlistUninitializedCode then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkUninitializedCustomerWishlistSuccessGQLData()
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_WILDCARD_SUPPORT_FEATURE
            )
        } returns true
        coEvery {
            wishlistGQLService.getCustomerWishlist(
                    "customerId", any()
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifySuccess()
        }
    }

    @Test
    fun `given customerId when initiate getCustomerWishlist api call gives error then verify GQL Failure Response`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery {
            wishlistGQLService.getCustomerWishlist(
                    "customerId", any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "Api Error")
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.build(
                    customerId = "customerId",
                    existingModel = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    @Test
    fun `given customerId is empty when initiate createOrUpdateWishlist api call then verify GQL Error Response`() {
        //given
        coEvery {
            wishlistGQLService.createOrUpdateWishlist("", getUserWishlist(), any())
        } returns Either.Failure(
                reason = GQLError(operationName = "Customer Id is empty")
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.createOrUpdateWishlist(
                    customerId = "",
                    wishList = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    @Test
    fun `given customerId is empty when initiate createOrUpdateWishlist api call then verify GQL Success with error Response`() {
        //given
        coEvery {
            wishlistGQLService.createOrUpdateWishlist("", getUserWishlist(), any())
        } returns Either.Success(
                defaultData<GQLResponse<AndroidCreateCustomerWishlistMutation.Data>>()
                        .copy(
                                hasError = true
                        )
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.createOrUpdateWishlist(
                    customerId = "",
                    wishList = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    @Test
    fun `given customerId when initiate createOrUpdateWishlist api called then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkCustomerWishlistMutationSuccessGQLData()
        coEvery {
            wishlistGQLService.createOrUpdateWishlist(
                    "customerId", any(), any()
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.createOrUpdateWishlist(
                    customerId = "customerId",
                    wishList = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifySuccess()
        }
    }

    @Test
    fun `given customerId when initiate createOrUpdateWishlist then verify GQL Failure Response`() {
        //given
        coEvery {
            wishlistGQLService.createOrUpdateWishlist(
                    "customerId", any(), any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "Api Error")
        )
        setupBuilder()
        //when
        runTest {
            val customerWishlistResponse = builder.createOrUpdateWishlist(
                    customerId = "customerId",
                    wishList = getUserWishlist()
            )
            //then
            customerWishlistResponse.verifyError()
        }
    }

    private fun getUserWishlist() = defaultData<UserWishlistModel>().copy(
            customerId = "customerId",
            httpStatusCode = 200,
            shouldConvertFavorites = true,
            wishlistList = listOf(
                    defaultData<UserWishlist>().copy(
                            wishlistId = "wishlistId",
                            name = "name",
                            startDate = Date(),
                            endDate = Date(),
                            numRooms = 5,
                            numGuests = 5,
                            properties = listOf("properties")
                    )
            ),
            pendingChanges = false
    )

    private fun mockkCustomerWishlistSuccessGQLData(): GQLResponse<AndroidCustomerWishlistQuery.Data> {
        val customerWishlist =
                defaultData<AndroidCustomerWishlistQuery.CustomerWishlist>()
                        .copy(
                                __typename = "CustomerWishlist",
                                onWishlistResponse = getCustomerWishlistResponse(),
                                responseStatus = getResponseStatus()
                        )
        val mutationData = AndroidCustomerWishlistQuery.Data(
                customerWishlist = customerWishlist
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidCustomerWishlistQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun mockkUninitializedCustomerWishlistSuccessGQLData(): GQLResponse<AndroidCustomerWishlistQuery.Data> {
        val customerWishlist =
                defaultData<AndroidCustomerWishlistQuery.CustomerWishlist>()
                        .copy(
                                __typename = "CustomerWishlist",
                                onWishlistResponse = getCustomerWishlistResponse(),
                                responseStatus = getUnInitializedResponseStatus()
                        )
        val mutationData = AndroidCustomerWishlistQuery.Data(
                customerWishlist = customerWishlist
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidCustomerWishlistQuery.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun mockkCustomerWishlistMutationSuccessGQLData(): GQLResponse<AndroidCreateCustomerWishlistMutation.Data> {
        val createCustomerWishlist =
                defaultData<AndroidCreateCustomerWishlistMutation.CreateCustomerWishlist>()
                        .copy(
                                status = getStatuses()
                        )
        val mutationData = AndroidCreateCustomerWishlistMutation.Data(
                createCustomerWishlist = createCustomerWishlist
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidCreateCustomerWishlistMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun getStatuses() = listOf(
            defaultData<AndroidCreateCustomerWishlistMutation.Status>().copy(
                    __typename = "Status",
                    responseStatus = getResponseStatus()
            )
    )

    private fun getResponseStatus() = defaultData<ResponseStatus>().copy(
            code = "code",
            httpStatus = 200,
            messages = getMessagesList()
    )

    private fun getUnInitializedResponseStatus() = defaultData<ResponseStatus>().copy(
            code = "WISHLIST_NOT_INITIALIZED",
            httpStatus = 200,
            messages = getMessagesList()
    )

    private fun getMessagesList() = listOf(
            defaultData<ResponseStatus.Message>().copy(
                    dev = defaultData<ResponseStatus.Dev>().copy(
                            __typename = "Dev",
                            responseMessage = getResponseMessage()
                    ),
                    user = defaultData<ResponseStatus.User>().copy(
                            __typename = "User",
                            responseMessage = getResponseMessage()
                    ),
                    ops = defaultData<ResponseStatus.Ops>().copy(
                            __typename = "Ops",
                            responseMessage = getResponseMessage()
                    )
            )
    )

    private fun getResponseMessage() = defaultData<ResponseMessage>().copy(
            details = "details",
            field = "field",
            id = "id",
            message = "message",
            type = "type"
    )

    private fun getCustomerWishlistResponse() =
            defaultData<AndroidCustomerWishlistQuery.OnWishlistResponse>().copy(
                    __typename = "Wishlist",
                    lastModifiedDate = "lastModifiedDate",
                    wishlists = getCustomerWishlists()
            )

    private fun getCustomerWishlists() = listOf(
            defaultData<AndroidCustomerWishlistQuery.Wishlist>().copy(
                    __typename = "Wishlist",
                    startDate = "startDate",
                    endDate = "endDate",
                    id = "id",
                    numberOfGuests = 5,
                    numberOfRooms = 5,
                    properties = listOf(
                            defaultData<AndroidCustomerWishlistQuery.Property>().copy(
                                    id = "propertyId"
                            )
                    )
            )
    )

    private fun getErrorList() = listOf(
            ApolloError(
                    message = "error message",
                    extensions = mapOf(Pair("httpStatus", 400)),
                    locations = null,
                    path = null,
                    nonStandardFields = null
            )
    )

}
