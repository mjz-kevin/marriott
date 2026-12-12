package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddCustomerFeaturesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerFeatureDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.AncillaryFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PreferencesFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PrivacyConsentFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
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

class GQLCustomerFeaturesBuilderTest : MarriottBaseBuilderTest<GQLCustomerFeaturesBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider() = GQLCustomerFeaturesBuilder(userGQLService)

    @Test
    fun `given updateCustomerFeatures request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkGQLData()
        setupBuilder()

        coEvery { userGQLService.updateCustomerFeatures(any(), any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val response = builder.updateCustomerFeatures(
                    customerId = "customerId",
                    customerFeaturesList = emptyList()
            ) as? Either.Success
            //then
            assert(response?.value != null)
            response?.verifySuccess()
        }
    }

    @Test
    fun `given updateCustomerFeatures is called when initiate api call then verify GQL Error Response`() {
        //given
        setupBuilder()

        coEvery { userGQLService.updateCustomerFeatures(any(), any()) } returns Either.Failure(
                reason = GQLError(operationName = "UpdateCustomerFeatures")
        )

        //when
        runTest {
            val response = builder.updateCustomerFeatures(
                    customerId = "customerId",
                    customerFeaturesList = emptyList()
            ) as? Either.Failure
            //then
            response?.verifyError()
        }
    }

    private fun mockkGQLData(): GQLResponse<AndroidAddCustomerFeaturesMutation.Data> {
        val addCustomerFeatures =
                DataDefaults.defaultData<AndroidAddCustomerFeaturesMutation.AddCustomerFeatures>()
                        .copy(
                                customer = AndroidAddCustomerFeaturesMutation.Customer(
                                        featuresByGroup = AndroidAddCustomerFeaturesMutation.FeaturesByGroup(
                                                __typename = "AddCustomerFeatures",
                                                featuresByGroupFields = FeaturesByGroupFields(
                                                        ancillaryFeatures = getMockkAncillaryFeatures(),
                                                        privacyConsentFeatures = getMockkPrivacyConsentFeatures(),
                                                        preferencesFeatures = getMockkPreferencesFeatures()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidAddCustomerFeaturesMutation.Data(
                addCustomerFeatures = addCustomerFeatures
        )
        val gqlResponse =
                DataDefaults.defaultData<GQLResponse<AndroidAddCustomerFeaturesMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }

    private fun getMockkAncillaryFeatures() = listOf(
            AncillaryFeature(
                    __typename = "AncillaryFeature",
                    customerFeatureDetails = getMockkCustomerFeatureDetails()
            )
    )

    private fun getMockkPrivacyConsentFeatures() = listOf(
            PrivacyConsentFeature(
                    __typename = "PrivacyConsentFeature",
                    customerFeatureDetails = getMockkCustomerFeatureDetails()
            )
    )

    private fun getMockkPreferencesFeatures() = listOf(
            PreferencesFeature(
                    __typename = "PreferencesFeature",
                    customerFeatureDetails = getMockkCustomerFeatureDetails()
            )
    )

    private fun getMockkCustomerFeatureDetails() = CustomerFeatureDetails(
            feature = CustomerFeatureDetails.Feature(
                    code = "",
                    enumCode = ConsumerFeatureTypes.ACTIVITIES_AND_HOBBY,
                    description = ""
            ),
            value = ""
    )

}
