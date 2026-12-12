package com.marriott.mrt.v10.features.loyalty.sub_features.mfa

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerAuthPreferenceMutation.HighRiskTransaction
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerAuthPreferenceMutation.UpdateCustomerAuthPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.repositories.user.GQLAuthPreferenceBuilder
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLAuthPreferenceBuilderTest : MarriottBaseBuilderTest<GQLAuthPreferenceBuilder>() {

    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLAuthPreferenceBuilder =
            GQLAuthPreferenceBuilder(userGQLService)

    @Test
    fun `given user signed in and when user opted to MFA then check success`() = runTest {
        //given
        val response = mockkAuthPreferenceInput(200)
        coEvery { userGQLService.updateCustomerAuthPreference(any()) } returns Either.Success(
                response
        )
        setupBuilder()
        //when
        val builderReturnValue = builder.build("customerID", true)
        //then
        builderReturnValue.verifySuccess()
    }

    @Test
    fun `given user signed in and when user opted to MFA then check failure`() = runTest {
        //given
        coEvery { userGQLService.updateCustomerAuthPreference(any()) } returns Either.Failure(
                reason = GQLError(operationName = "")
        )
        setupBuilder()
        //when
        val builderReturnValue = builder.build("customerID", true)
        //then
        builderReturnValue.verifyError()
    }

    @Test
    fun `given user signed in and when user opted to MFA then check success with status code 400`() =
            runTest {
                //given
                val response = mockkAuthPreferenceInput(400)
                coEvery {
                    userGQLService.updateCustomerAuthPreference(
                            any()
                    )
                } returns Either.Success(
                        response
                )
                setupBuilder()
                //when
                val builderReturnValue = builder.build("customerID", true)
                //then
                builderReturnValue.verifyError()
            }

    @Test
    fun `given user signed in and when user opted to MFA and HRT enabled then check success`() =
            runTest {
                //given
                val response = mockkHRTAuthPreferenceInput()
                coEvery {
                    userGQLService.updateCustomerAuthPreferenceWithHrt(
                            any()
                    )
                } returns Either.Success(
                        response
                )
                setupBuilder()
                //when
                val builderReturnValue = builder.buildWithHrt("customerID", true)
                //then
                builderReturnValue.verifySuccess()
            }

    @Test
    fun `given user signed in and when user opted to MFA and HRT enabled then check failure when success code is not 200 `() =
            runTest {
                //given
                val response = mockkHRTAuthPreferenceFailure()
                coEvery {
                    userGQLService.updateCustomerAuthPreferenceWithHrt(
                            any()
                    )
                } returns Either.Success(
                        response
                )
                setupBuilder()
                //when
                val builderReturnValue = builder.buildWithHrt("customerID", true)
                //then
                builderReturnValue.verifyFailure()
            }

    @Test
    fun `given user signed in and when user opted to MFA and HRT enabled then check failure`() =
            runTest {
                //given
                coEvery {
                    userGQLService.updateCustomerAuthPreferenceWithHrt(any())
                } returns Either.Failure(reason = GQLError(operationName = ""))
                setupBuilder()
                //when
                val builderReturnValue = builder.buildWithHrt("customerID", true)
                //then
                builderReturnValue.verifyError()
            }

    private fun mockkAuthPreferenceInput(
            statusCode: Int
    ): GQLResponse<AndroidUpdateCustomerAuthPreferenceMutation.Data> {
        val updateCustomerAuthPreference =
                DataDefaults.defaultData<UpdateCustomerAuthPreference>().copy(
                        status = DataDefaults.defaultDataList<AndroidUpdateCustomerAuthPreferenceMutation.Status>(
                                1
                        ) { _, model ->
                            model.copy(
                                    responseStatus = ResponseStatus(
                                            code = statusCode.toString(),
                                            httpStatus = statusCode,
                                            messages = emptyList()
                                    )
                            )
                        }
                )

        val mutationData = AndroidUpdateCustomerAuthPreferenceMutation.Data(
                updateCustomerAuthPreference
        )

        return DataDefaults.defaultData<GQLResponse<AndroidUpdateCustomerAuthPreferenceMutation.Data>>()
                .copy(response = mutationData)
    }

    private fun mockkHRTAuthPreferenceInput(): GQLResponse<AndroidHrtUpdateCustomerAuthPreferenceMutation.Data> {
        val updateCustomerAuthPreference = DataDefaults.defaultData<HighRiskTransaction>()
                .copy(
                        updateCustomerAuthPreference = DataDefaults.defaultData<AndroidHrtUpdateCustomerAuthPreferenceMutation.UpdateCustomerAuthPreference>()
                                .copy(
                                        __typename = "",
                                        onHrtUpdateCustomerAuthPreferenceSuccessResponse = AndroidHrtUpdateCustomerAuthPreferenceMutation.OnHrtUpdateCustomerAuthPreferenceSuccessResponse(
                                                mfaOptIn = true
                                        )
                                )
                )

        val mutationData = AndroidHrtUpdateCustomerAuthPreferenceMutation.Data(
                updateCustomerAuthPreference
        )

        return DataDefaults.defaultData<GQLResponse<AndroidHrtUpdateCustomerAuthPreferenceMutation.Data>>()
                .copy(response = mutationData)
    }
    private fun mockkHRTAuthPreferenceFailure(): GQLResponse<AndroidHrtUpdateCustomerAuthPreferenceMutation.Data> {
        val updateCustomerAuthPreference = DataDefaults.defaultData<HighRiskTransaction>()
                .copy(
                        updateCustomerAuthPreference = DataDefaults.defaultData<AndroidHrtUpdateCustomerAuthPreferenceMutation.UpdateCustomerAuthPreference>()
                                .copy(
                                        __typename = "",
                                        onHrtUpdateCustomerAuthPreferenceSuccessResponse = null
                                )
                )

        val mutationData = AndroidHrtUpdateCustomerAuthPreferenceMutation.Data(
                updateCustomerAuthPreference
        )

        return DataDefaults.defaultData<GQLResponse<AndroidHrtUpdateCustomerAuthPreferenceMutation.Data>>()
                .copy(response = mutationData)
    }
}
