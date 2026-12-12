package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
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

class GQLResetPasswordBuilderTest : MarriottBaseBuilderTest<GQLResetPasswordBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    override fun builderProvider(): GQLResetPasswordBuilder =
            GQLResetPasswordBuilder(userGQLService)

    @Test
    fun `given resetPassword request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkResetPasswordSuccessGQLData("test@marriott.com")
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "firstName",
                    lastName = "lastName",
                    countryCode = "countryCode",
                    otpPreference = OtpPreference.EMAIL
            ) as? Either.Success
            //then
            assert(resetPasswordResponse?.value != null)
            resetPasswordResponse?.verifySuccess()
        }
    }

    @Test
    fun `given resetPassword request is called then verify api response is success with email null`() {
        //given
        val mockkSuccessResponse = mockkResetPasswordSuccessGQLData(null)
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "firstName",
                    lastName = "lastName",
                    countryCode = "countryCode",
                    otpPreference = OtpPreference.EMAIL
            ) as? Either.Failure
            //then
            resetPasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given change password is called when initiate change password api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ResetPassword")
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "firstName",
                    lastName = "lastName",
                    countryCode = "countryCode",
                    otpPreference = OtpPreference.EMAIL
            ) as? Either.Failure
            //then
            resetPasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given resetPassword request is called then verify GQL Success value if api is success with response hasError`() {
        //given
        setupBuilder()

        coEvery { userGQLService.resetCustomerPassword(any()) } returns Either.Success(
                DataDefaults.defaultData<GQLResponse<AndroidResetCustomerPasswordMutation.Data>>()
                        .copy(
                                hasError = true
                        )
        )
        //when
        runTest {
            val resetPasswordResponse = builder.build(
                    userName = "marriott",
                    firstName = "firstName",
                    lastName = "lastName",
                    countryCode = "countryCode",
                    otpPreference = OtpPreference.EMAIL
            ) as? Either.Failure
            //then
            resetPasswordResponse?.verifyError()
        }
    }

    private fun mockkResetPasswordSuccessGQLData(
            email: String? = null
    ): GQLResponse<AndroidResetCustomerPasswordMutation.Data> {
        val customerPassword =
                DataDefaults.defaultData<AndroidResetCustomerPasswordMutation.ResetCustomerPassword>()
                        .copy(
                                email = email,
                                phone = "12345123",
                                status = listOf(
                                        AndroidResetCustomerPasswordMutation.Status(
                                                __typename = "PasswordResetMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = 200,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidResetCustomerPasswordMutation.Data(
                resetCustomerPassword = customerPassword
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidResetCustomerPasswordMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

}
