package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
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

class GQLUpdateUserContactInformationBuilderTest :
    MarriottBaseBuilderTest<GQLUpdateUserContactInformationBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLUpdateUserContactInformationBuilder =
            GQLUpdateUserContactInformationBuilder(userGQLService)

    @Test
    fun `given empty customerId when initiate updatePhoneNumber api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.updatePhoneNumber(any()) } returns Either.Failure(
                reason = GQLError(operationName = "Customer Id is NULL or blank")
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.updatePhoneNumber(
                    customerId = "",
                    countryCode = "countryCode",
                    phoneNumber = "12345123",
                    phoneType = "MT",
                    revisionToken = "revisionToken"
            ) as? Either.Failure
            //then
            updatePhoneNumberResponse?.verifyError()
        }
    }

    @Test
    fun `given updatePhoneNumber request is called and when response is success then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkUpdatePhoneNumberSuccessGQLData(200)
        setupBuilder()
        coEvery { userGQLService.updatePhoneNumber(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.updatePhoneNumber(
                    customerId = "customerId",
                    countryCode = "countryCode",
                    phoneNumber = "12345123",
                    phoneType = "MT",
                    revisionToken = "revisionToken"
            ) as? Either.Success
            //then
            assert(updatePhoneNumberResponse?.value != null)
            updatePhoneNumberResponse?.verifySuccess()
        }
    }

    @Test
    fun `given updatePhoneNumber request is called and when response is success with status code other than 200 then verify api is success with status code`() {
        //given
        val mockkSuccessResponse = mockkUpdatePhoneNumberSuccessGQLData(400)
        setupBuilder()
        coEvery { userGQLService.updatePhoneNumber(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.updatePhoneNumber(
                    customerId = "customerId",
                    countryCode = "countryCode",
                    phoneNumber = "12345123",
                    phoneType = "MT",
                    revisionToken = "revisionToken"
            ) as? Either.Failure
            //then
            updatePhoneNumberResponse?.verifyError()
        }
    }

    @Test
    fun `given updatePhoneNumber is called when response is failure then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.updatePhoneNumber(any()) } returns Either.Failure(
                reason = GQLError(operationName = "UpdatePhoneNumber")
        )
        //when
        runTest {
            val updatePhoneNumberResponse = builder.updatePhoneNumber(
                    customerId = "customerId",
                    countryCode = "countryCode",
                    phoneNumber = "12345123",
                    phoneType = "MT",
                    revisionToken = "revisionToken"
            ) as? Either.Failure
            //then
            updatePhoneNumberResponse?.verifyError()
        }
    }

    private fun mockkUpdatePhoneNumberSuccessGQLData(
            statusCode: Int?
    ): GQLResponse<AndroidUpdateCustomerContactInformationMutation.Data> {
        val customerContactInformation =
                defaultData<AndroidUpdateCustomerContactInformationMutation.UpdateCustomerContactInformation>()
                        .copy(
                                revisionToken = "revisionToken",
                                contactInformation = defaultData<AndroidUpdateCustomerContactInformationMutation.ContactInformation>().copy(
                                        phones = listOf(
                                                AndroidUpdateCustomerContactInformationMutation.Phone(
                                                        AndroidUpdateCustomerContactInformationMutation.Country(
                                                                code = "code"
                                                        )
                                                )
                                        )
                                ),
                                status = listOf(
                                        AndroidUpdateCustomerContactInformationMutation.Status(
                                                __typename = "CustomerContactInformationMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = statusCode.toString(),
                                                        httpStatus = statusCode,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidUpdateCustomerContactInformationMutation.Data(
                updateCustomerContactInformation = customerContactInformation
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateCustomerContactInformationMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

}
