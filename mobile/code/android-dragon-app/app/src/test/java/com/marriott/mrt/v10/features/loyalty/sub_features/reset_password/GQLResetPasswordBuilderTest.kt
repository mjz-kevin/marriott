package com.marriott.mrt.v10.features.loyalty.sub_features.reset_password

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation.ResetCustomerPassword
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.repositories.user.GQLResetPasswordBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLResetPasswordBuilderTest : MarriottBaseBuilderTest<GQLResetPasswordBuilder>() {

    private val otpPreference = mockk<OtpPreference>(relaxed = true)
    private val userGQLService: UserGQLService = mockk<UserGQLService>(relaxed = true)

    override fun builderProvider(): GQLResetPasswordBuilder =
            GQLResetPasswordBuilder(userGQLService)

    @Test
    fun `given reset password valid input when initiate reset password api call then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkResetPasswordSuccessGQLData(200)
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "marriott",
                    lastName = "marriott",
                    countryCode = "us",
                    otpPreference = otpPreference
            ) as? Either.Success
            //then
            assert(resetPasswordResponse?.value != null)
            resetPasswordResponse?.verifySuccess()
        }
    }

    @Test
    fun `given reset password valid input when initiate reset password api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ResetPassword")
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "marriott",
                    lastName = "marriott",
                    countryCode = "us",
                    otpPreference = otpPreference
            ) as? Either.Failure
            //then
            resetPasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given reset password valid input when initiate reset password api call then verify api error if response is success with status code 400`() {
        //given
        val mockkSuccessResponse = mockkResetPasswordSuccessGQLData(statusCode = 400)
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "marriott",
                    lastName = "marriott",
                    countryCode = "us",
                    otpPreference = otpPreference
            )
            //then
            resetPasswordResponse.verifyError()
        }
    }

    private fun mockkResetPasswordSuccessGQLData(
            statusCode: Int
    ): GQLResponse<AndroidResetCustomerPasswordMutation.Data> {
        val resetCustomerPassword = DataDefaults.defaultData<ResetCustomerPassword>()
                .copy(
                        status = listOf(
                                AndroidResetCustomerPasswordMutation.Status(
                                        __typename = "PasswordResetMutationStatus",
                                        responseStatus = ResponseStatus(
                                                code = statusCode.toString(),
                                                httpStatus = statusCode,
                                                messages = emptyList()
                                        )
                                )
                        )
                )
        val mutationData = AndroidResetCustomerPasswordMutation.Data(
                resetCustomerPassword = resetCustomerPassword
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidResetCustomerPasswordMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }
}
