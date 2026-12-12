package com.marriott.mrt.v10.core.repositories.member_number

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLookupCustomerProfilesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseMessage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.ApolloError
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
import org.mockito.kotlin.any

class GQLMemberNumberBuilderTest :
    MarriottBaseBuilderTest<GQLMemberNumberBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider() = GQLMemberNumberBuilder(userGQLService)

    @Test
    fun `given memberNumber request being called when response is success then validate the success response`() {
        //given
        coEvery { userGQLService.getLookupCustomerProfiles(any()) } returns Either.Success(
                mockkSuccessLookupsCustomerProfileGQLData()
        )
        setupBuilder()

        runTest {
            //when
            val memberNumberResponse = builder.build(
                    emailId = "steve.smith@marriott.com",
                    firstName = "Steve",
                    lastName = "Smith",
                    country = "USA"
            ) as? Either.Success

            //then
            assert(memberNumberResponse != null)
            memberNumberResponse?.verifySuccess()
        }
    }

    @Test
    fun `given memberNumber request being called when response is success with httpsStatusCode = {203} then validate the failure response`() {
        //given
        coEvery { userGQLService.getLookupCustomerProfiles(any()) } returns Either.Success(
                mockkSuccessLookupsCustomerProfileGQLData(httpStatusCode = 203)
        )
        setupBuilder()

        runTest {
            //when
            val memberNumberResponse = builder.build(
                    emailId = "steve.smith@marriott.com",
                    firstName = "Steve",
                    lastName = "Smith",
                    country = "USA"
            ) as? Either.Failure

            //then
            memberNumberResponse?.verifyError(
                    message = "This information does not match your account."
            )
        }
    }

    @Test
    fun `given memberNumber request being called when response is success with hasError then validate the failure response`() {
        //given
        coEvery { userGQLService.getLookupCustomerProfiles(any()) } returns Either.Success(
                mockkSuccessLookupsCustomerProfileGQLData(
                        hasError = true,
                        errors = listOf(buildApolloError())
                )
        )
        setupBuilder()

        runTest {
            //when
            val memberNumberResponse = builder.build(
                    emailId = "steve.smith@marriott.com",
                    firstName = "Steve",
                    lastName = "Smith",
                    country = "USA"
            ) as? Either.Failure

            //then
            memberNumberResponse?.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given memberNumber request being called when response is failure then validate the failure response`() {
        //given
        coEvery { userGQLService.getLookupCustomerProfiles(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val memberNumberResponse = builder.build(
                    emailId = "steve.smith@marriott.com",
                    firstName = "Steve",
                    lastName = "Smith",
                    country = "USA"
            ) as? Either.Failure

            //then
            memberNumberResponse?.verifyError(message = "GQL_error")
        }
    }

    private fun mockkSuccessLookupsCustomerProfileGQLData(
            hasError: Boolean = false,
            errors: List<ApolloError> = emptyList(),
            httpStatusCode: Int = 204
    ): GQLResponse<AndroidLookupCustomerProfilesQuery.Data> {
        val lookupsCustomerProfileData =
                defaultData<AndroidLookupCustomerProfilesQuery.Data>().copy(
                        lookupCustomerProfiles = defaultData<AndroidLookupCustomerProfilesQuery.LookupCustomerProfiles>().copy(
                                __typename = "LookupCustomerProfiles",
                                responseStatus = defaultData<ResponseStatus>().copy(
                                        code = "SUCCESS",
                                        httpStatus = httpStatusCode,
                                        messages = listOf(
                                                defaultData<ResponseStatus.Message>().copy(
                                                        user = defaultData<ResponseStatus.User>().copy(
                                                                __typename = "User",
                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                        message = "User message"
                                                                )
                                                        ),
                                                        dev = defaultData<ResponseStatus.Dev>().copy(
                                                                __typename = "User",
                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                        message = "User message"
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        return defaultData<GQLResponse<AndroidLookupCustomerProfilesQuery.Data>>().copy(
                response = lookupsCustomerProfileData,
                hasError = hasError,
                error = errors
        )
    }

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "MemberNumberService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", "403")),
            nonStandardFields = any()
    )
}
