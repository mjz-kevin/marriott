package com.marriott.mrt.v10.features.loyalty.sub_features.logged_out_change_password

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCompleteCustomerPasswordResetMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.repositories.user.GQLCompleteCustomerPasswordResetBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLCompleteCustomerPasswordResetBuilderTest :
    MarriottBaseBuilderTest<GQLCompleteCustomerPasswordResetBuilder>() {

    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLCompleteCustomerPasswordResetBuilder =
            GQLCompleteCustomerPasswordResetBuilder(userGQLService = userGQLService)

    @Test
    fun `given user signed out state and when try to reset password via reset token then verify success response with 200 code`() {
        //given
        setupBuilder()
        val response = mockkGQLSuccessResponse(200)
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Success(
                response
        )
        //when
        runTest {
            val builderReturn = builder.build("", "")
            //then
            builderReturn.verifySuccess()
        }
    }

    @Test
    fun `given user signed out state and when try to reset password via reset token then verify success response with 400 code`() {
        //given
        setupBuilder()
        val response = mockkGQLSuccessResponse(400)
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Success(
                response
        )
        //when
        runTest {
            val builderReturn = builder.build("", "")
            //then
            builderReturn.verifyFailure()
        }
    }

    @Test
    fun `given user signed out state and when try to reset password via reset token then verify error response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ResetPassword")
        )
        //when
        runTest {
            val builderReturn = builder.build("", "")
            //then
            builderReturn.verifyFailure()
        }
    }

    @Test
    fun `given user signed out state and when try to reset password via phone otp then verify success response with 200 code`() {
        //given
        setupBuilder()
        val response = mockkGQLSuccessResponse(200)
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Success(
                response
        )
        //when
        runTest {
            val builderReturn = builder.build("", "", "", "")
            //then
            builderReturn.verifySuccess()
        }
    }

    @Test
    fun `given user signed out state and when try to reset password via phone otp then verify success response with 400 code`() {
        //given
        setupBuilder()
        val response = mockkGQLSuccessResponse(400)
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Success(
                response
        )
        //when
        runTest {
            val builderReturn = builder.build("", "", "", "")
            //then
            builderReturn.verifyFailure()
        }
    }

    @Test
    fun `given user signed out state and when try to reset password via phone otp then verify error response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.completeCustomerPasswordReset(any()) } returns Either.Failure(
                reason = GQLError(operationName = "ResetPassword")
        )
        //when
        runTest {
            val builderReturn = builder.build("", "", "", "")
            //then
            builderReturn.verifyFailure()
        }
    }

    private fun mockkGQLSuccessResponse(
            statusCode: Int
    ): GQLResponse<AndroidCompleteCustomerPasswordResetMutation.Data> {
        val status =
                DataDefaults.defaultDataList<AndroidCompleteCustomerPasswordResetMutation.Status>(
                        1
                ) { _, model ->
                    model.copy(
                            __typename = "PasswordReset",
                            responseStatus = ResponseStatus(
                                    code = statusCode.toString(),
                                    httpStatus = statusCode,
                                    messages = emptyList()
                            )
                    )
                }
        val completeCustomerPasswordReset =
                DataDefaults.defaultData<AndroidCompleteCustomerPasswordResetMutation.CompleteCustomerPasswordReset>()
                        .copy(status = status)
        val completeCustomerPasswordResetData =
                DataDefaults.defaultData<AndroidCompleteCustomerPasswordResetMutation.Data>()
                        .copy(completeCustomerPasswordReset = completeCustomerPasswordReset)
        return DataDefaults.defaultData<GQLResponse<AndroidCompleteCustomerPasswordResetMutation.Data>>()
                .copy(response = completeCustomerPasswordResetData)
    }

}
