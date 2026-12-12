package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation.UpdateCustomerPersonalInformation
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

class GQLUpdatePreferredLanguageBuilderTest :
    MarriottBaseBuilderTest<GQLUpdatePreferredLanguageBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLUpdatePreferredLanguageBuilder =
            GQLUpdatePreferredLanguageBuilder(userGQLService)

    @Test
    fun `given postUserPreferredLanguage request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkGQLData()
        setupBuilder()

        coEvery {
            userGQLService.postUserPreferredLanguage(
                    any(), any(), any()
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val response = builder.postUserPreferredLanguage(
                    customerId = "customerId",
                    preferredLanguageCode = "EN",
                    eTag = "eTag"
            )
            //then
            response.verifySuccess()
        }
    }

    @Test
    fun `given postUserPreferredLanguage request is called and when response is failure, then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery {
            userGQLService.postUserPreferredLanguage(
                    any(), any(), any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "postUserPreferredLanguage")
        )

        //when
        runTest {
            val response = builder.postUserPreferredLanguage(
                    customerId = "customerId",
                    preferredLanguageCode = "EN",
                    eTag = "eTag"
            )
            //then
            response.verifyError()
        }
    }

    private fun mockkGQLData(): GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data> {
        val personalInformation = DataDefaults.defaultData<UpdateCustomerPersonalInformation>()
                .copy(
                        personalInformation = AndroidUpdateUserPersonalInformationMutation.PersonalInformation(
                                birthday = "birthday",
                                preferredLanguage = AndroidUpdateUserPersonalInformationMutation.PreferredLanguage(
                                        code = "EN"
                                )
                        )
                )
        val mutationData = AndroidUpdateUserPersonalInformationMutation.Data(
                updateCustomerPersonalInformation = personalInformation
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }
}
