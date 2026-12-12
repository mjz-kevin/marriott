package com.marriott.mrt.v10.core.repositories.ambassador

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSaveCustomerPersonalInfoPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.AmbassadorPreferencesGQLServices
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLUpdateAmbassadorPersonalInfoBuilderTest :
    MarriottBaseBuilderTest<GQLUpdateAmbassadorPersonalInfoBuilder>() {

    private val ambassadorPreferencesGQLServices: AmbassadorPreferencesGQLServices =
            mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun builderProvider(): GQLUpdateAmbassadorPersonalInfoBuilder =
            GQLUpdateAmbassadorPersonalInfoBuilder(
                    ambassadorPreferencesGQLServices = ambassadorPreferencesGQLServices,
                    contentResolver = contentResolver
            )

    @Test
    fun `given user travel preferences input and success gql response when hit submit fun {submitAmbassadorPersonalInfoRequest} then verify Success return type of submit button`() =
            runTest {
                //given
                val response = mockUpdateAmbassadorPersonalInfoAPIResponse("SUCCESS")
                setupBuilder()

                coEvery {
                    ambassadorPreferencesGQLServices.saveAmbassadorPersonalInfoPreferences(
                            any()
                    )
                } returns Either.Success(response)

                //when
                val returnValue = builder.submitAmbassadorPersonalInfoRequest(
                        customerChildrenInfo = defaultDataList<AmbassadorPersonalInfoModel.Children>(
                                1
                        ),
                        customerId = "customerId",
                        customerIndustrialOccupation = defaultData<AmbassadorPersonalInfoModel.IndustryOccupation>(),
                        partnerName = "partnerName",
                        customerPetsInfo = defaultDataList<AmbassadorPersonalInfoModel.Pet>(1),
                        preferredName = "preferredName"
                )
                //then
                returnValue.verifySuccess()

            }

    @Test
    fun `given user travel preferences input and success gql response when hit submit fun {submitAmbassadorPersonalInfoRequest} then verify Error return type for not of success code {SUCCESS_STATUS_CODE}`() =
            runTest {
                //given
                val response = mockUpdateAmbassadorPersonalInfoAPIResponse("FAILURE")
                setupBuilder()

                coEvery {
                    ambassadorPreferencesGQLServices.saveAmbassadorPersonalInfoPreferences(
                            any()
                    )
                } returns Either.Success(response)

                //when
                val returnValue = builder.submitAmbassadorPersonalInfoRequest(
                        customerChildrenInfo = defaultDataList<AmbassadorPersonalInfoModel.Children>(
                                1
                        ),
                        customerId = "customerId",
                        customerIndustrialOccupation = defaultData<AmbassadorPersonalInfoModel.IndustryOccupation>(),
                        partnerName = "partnerName",
                        customerPetsInfo = defaultDataList<AmbassadorPersonalInfoModel.Pet>(1),
                        preferredName = "preferredName"
                )
                //then
                returnValue.verifyFailure()

            }

    @Test
    fun `given user travel preferences input and error gql response when hit submit fun {submitAmbassadorPersonalInfoRequest} then verify Error return type of submit button`() =
            runTest {
                //given
                setupBuilder()

                coEvery {
                    ambassadorPreferencesGQLServices.saveAmbassadorPersonalInfoPreferences(
                            any()
                    )
                } returns Either.Failure(GQLError(operationName = ""))

                //when
                val returnValue = builder.submitAmbassadorPersonalInfoRequest(
                        customerChildrenInfo = defaultDataList<AmbassadorPersonalInfoModel.Children>(
                                1
                        ),
                        customerId = "customerId",
                        customerIndustrialOccupation = defaultData<AmbassadorPersonalInfoModel.IndustryOccupation>(),
                        partnerName = "partnerName",
                        customerPetsInfo = defaultDataList<AmbassadorPersonalInfoModel.Pet>(1),
                        preferredName = "preferredName"
                )
                //then
                returnValue.verifyError()
            }

    private fun mockUpdateAmbassadorPersonalInfoAPIResponse(successCode: String): GQLResponse<AndroidSaveCustomerPersonalInfoPreferencesMutation.Data> {
        val status = defaultDataList<AndroidSaveCustomerPersonalInfoPreferencesMutation.Status>(
                1
        ) { _, status ->
            status.copy(
                    __typename = "",
                    responseStatus = defaultData<ResponseStatus>()
                            .copy(code = successCode)
            )
        }

        val saveCustomerPersonalInfoPreferences =
                defaultData<AndroidSaveCustomerPersonalInfoPreferencesMutation.SaveCustomerPersonalInfoPreferences>()
                        .copy(
                                status = status
                        )

        return defaultData<GQLResponse<AndroidSaveCustomerPersonalInfoPreferencesMutation.Data>>()
                .copy(
                        response = defaultData<AndroidSaveCustomerPersonalInfoPreferencesMutation.Data>()
                                .copy(
                                        saveCustomerPersonalInfoPreferences = saveCustomerPersonalInfoPreferences
                                )
                )
    }
}
