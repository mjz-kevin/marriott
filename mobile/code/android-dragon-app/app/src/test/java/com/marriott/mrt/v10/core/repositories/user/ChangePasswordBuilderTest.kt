package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ElevatedTokenRequiredError
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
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

class ChangePasswordBuilderTest : MarriottBaseBuilderTest<ChangePasswordBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): ChangePasswordBuilder =
            ChangePasswordBuilder(userGQLService)

    @Test
    fun `given changePassword request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkChangePasswordSuccessGQLData("test@test.com")
        setupBuilder()

        coEvery { userGQLService.changePassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val changePasswordResponse = builder.changePassword(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Success
            //then
            assert(changePasswordResponse?.value != null)
            changePasswordResponse?.verifySuccess()
        }
    }

    @Test
    fun `given changePassword request is called then verify api response is success with email null`() {
        //given
        val mockkSuccessResponse = mockkChangePasswordSuccessGQLData(null)
        setupBuilder()

        coEvery { userGQLService.changePassword(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val changePasswordResponse = builder.changePassword(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Failure
            //then
            changePasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given change password is called when initiate change password api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery { userGQLService.changePassword(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ChangePassword")
        )

        //when
        runTest {
            val changePasswordResponse = builder.changePassword(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Failure
            //then
            changePasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given changePasswordWithHrt request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkChangePasswordWithHrtSuccessGQLData("test@mailinator.com", 200)
        setupBuilder()

        coEvery { userGQLService.changePasswordWithHrt(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val changePasswordResponse = builder.changePasswordWithHrt(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Success
            //then
            assert(changePasswordResponse?.value != null)
            changePasswordResponse?.verifySuccess()
        }
    }

    @Test
    fun `given changePasswordWithHrt request is called then verify GQL Success value if api is success with status code 400`() {
        //given
        val mockkSuccessResponse = mockkChangePasswordWithHrtSuccessGQLData(null, 400)
        setupBuilder()

        coEvery { userGQLService.changePasswordWithHrt(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val changePasswordResponse = builder.changePasswordWithHrt(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Failure
            //then
            changePasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given changePassword request is called then verify GQL Success value if api is success with response hasError`() {
        //given
        setupBuilder()

        coEvery { userGQLService.changePasswordWithHrt(any()) } returns Either.Success(
                DataDefaults.defaultData<GQLResponse<AndroidHrtUpdateCustomerPasswordMutation.Data>>().copy(
                        hasError = true
                )
        )
        //when
        runTest {
            val changePasswordResponse = builder.changePasswordWithHrt(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Failure
            //then
            changePasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given changePasswordWithHrt is called when initiate change password api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery { userGQLService.changePasswordWithHrt(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ChangePassword")
        )

        //when
        runTest {
            val changePasswordResponse = builder.changePasswordWithHrt(
                    newPassword = "",
                    oldPassword = "",
                    userName = "marriott"
            ) as? Either.Failure
            //then
            changePasswordResponse?.verifyError()
        }
    }

    private fun mockkChangePasswordSuccessGQLData(
            email: String? = null
    ): GQLResponse<AndroidUpdateCustomerPasswordMutation.Data> {
        val customerPassword =
                DataDefaults.defaultData<AndroidUpdateCustomerPasswordMutation.UpdateCustomerPassword>()
                        .copy(
                                email = email,
                                status = listOf(
                                        AndroidUpdateCustomerPasswordMutation.Status(
                                                __typename = "PasswordResetMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = 200,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidUpdateCustomerPasswordMutation.Data(
                updateCustomerPassword = customerPassword
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidUpdateCustomerPasswordMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun mockkChangePasswordWithHrtSuccessGQLData(
            email: String?,
            statusCode: Int
    ): GQLResponse<AndroidHrtUpdateCustomerPasswordMutation.Data> {
        val highRiskTransaction =
                DataDefaults.defaultData<AndroidHrtUpdateCustomerPasswordMutation.HighRiskTransaction>()
                        .copy(
                                updateCustomerPassword = AndroidHrtUpdateCustomerPasswordMutation.UpdateCustomerPassword(
                                        __typename = "ChangePasswordWithHRT",
                                        onHrtUpdateCustomerPasswordSuccessResponse = AndroidHrtUpdateCustomerPasswordMutation.OnHrtUpdateCustomerPasswordSuccessResponse(
                                                email = email
                                        ),
                                        elevatedTokenRequiredError = ElevatedTokenRequiredError(
                                                emailAddress = "email",
                                                mfaOptions = emptyList(),
                                                phones = emptyList(),
                                                sessionId = ""
                                        ),
                                        responseStatus = ResponseStatus(
                                                code = statusCode.toString(),
                                                httpStatus = statusCode,
                                                messages = emptyList()
                                        )
                                )
                        )
        val mutationData = AndroidHrtUpdateCustomerPasswordMutation.Data(
                highRiskTransaction = highRiskTransaction
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidHrtUpdateCustomerPasswordMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }
}
