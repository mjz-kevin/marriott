package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEnrollCustomerMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsents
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

class GQLJoinBuilderTest : MarriottBaseBuilderTest<GQLJoinBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    override fun builderProvider(): GQLJoinBuilder =
            GQLJoinBuilder(userGQLService)

    @Test
    fun `given enrollCustomer request is called and when response is success, then validate happy path`() {
        //given
        val mockkSuccessResponse = mockkEnrollCustomerSuccessGQLData()
        setupBuilder()

        coEvery { userGQLService.enrollCustomer(any()) } returns Either.Success(
                mockkSuccessResponse
        )
        //when
        runTest {
            val enrollCustomerResponse = builder.build(
                    communicationPreferences = listOf(
                            defaultData<EnrollmentCommunicationPreference>()
                    ),
                    countryCode = "countryCode",
                    currencyCode = "currencyCode",
                    emailAddress = "emailAddress",
                    enrollmentSource = "enrollmentSource",
                    givenName = "givenName",
                    password = "password",
                    phone = "phone",
                    phoneType = "phoneType",
                    dialingCountryCodeSelected = "dialingCountryCodeSelected",
                    postalCode = "postalCode",
                    programs = "programs",
                    surname = "surname",
                    nameTranslated = true,
                    localizedLanguageCode = "localizedLanguageCode",
                    translatedGivenName = "translatedGivenName",
                    translatedSurName = "translatedSurName",
                    otpCode = "otpCode",
                    transactionId = "transactionId",
                    privacyConsents = listOf(defaultData<EnrollmentPrivacyConsents>()),
                    preferredLanguage = "preferredLanguage"
            )
            //then
            enrollCustomerResponse.verifySuccess()
        }
    }

    @Test
    fun `given enrollCustomer is called when initiate enrollCustomer api call then verify GQL Error Response`() {
        //given
        setupBuilder()
        coEvery { userGQLService.enrollCustomer(any()) } returns Either.Failure(
                reason = GQLError(operationName = "EnrollCustomer")
        )
        //when
        runTest {
            val enrollCustomerResponse = builder.build(
                    communicationPreferences = listOf(
                            defaultData<EnrollmentCommunicationPreference>()
                    ),
                    countryCode = "countryCode",
                    currencyCode = "currencyCode",
                    emailAddress = "emailAddress",
                    enrollmentSource = "enrollmentSource",
                    givenName = "givenName",
                    password = "password",
                    phone = "",
                    phoneType = "",
                    dialingCountryCodeSelected = "dialingCountryCodeSelected",
                    postalCode = "postalCode",
                    programs = "programs",
                    surname = "",
                    nameTranslated = false,
                    localizedLanguageCode = "localizedLanguageCode",
                    translatedGivenName = "translatedGivenName",
                    translatedSurName = "translatedSurName",
                    otpCode = "",
                    transactionId = "",
                    privacyConsents = listOf(defaultData<EnrollmentPrivacyConsents>()),
                    preferredLanguage = "preferredLanguage"
            )
            //then
            enrollCustomerResponse.verifyError()
        }
    }

    @Test
    fun `given enrollCustomer request is called then verify GQL Success value if api is success with response hasError`() {
        //given
        setupBuilder()

        coEvery { userGQLService.enrollCustomer(any()) } returns Either.Success(
                defaultData<GQLResponse<AndroidEnrollCustomerMutation.Data>>()
                        .copy(
                                hasError = true
                        )
        )
        //when
        runTest {
            val enrollCustomerResponse = builder.build(
                    communicationPreferences = listOf(
                            defaultData<EnrollmentCommunicationPreference>()
                    ),
                    countryCode = "countryCode",
                    currencyCode = "currencyCode",
                    emailAddress = "emailAddress",
                    enrollmentSource = "enrollmentSource",
                    givenName = "givenName",
                    password = "password",
                    phone = "phone",
                    phoneType = "phoneType",
                    dialingCountryCodeSelected = "dialingCountryCodeSelected",
                    postalCode = "postalCode",
                    programs = "programs",
                    surname = "surname",
                    nameTranslated = true,
                    localizedLanguageCode = "localizedLanguageCode",
                    translatedGivenName = "translatedGivenName",
                    translatedSurName = "translatedSurName",
                    otpCode = "otpCode",
                    transactionId = "transactionId",
                    privacyConsents = listOf(defaultData<EnrollmentPrivacyConsents>()),
                    preferredLanguage = "preferredLanguage"
            )
            //then
            enrollCustomerResponse.verifyError()
        }
    }

    private fun mockkEnrollCustomerSuccessGQLData(): GQLResponse<AndroidEnrollCustomerMutation.Data> {
        val enrollCustomer =
                defaultData<AndroidEnrollCustomerMutation.EnrollCustomer>()
                        .copy(
                                rewardsNumber = "12345123",
                                status = listOf(
                                        AndroidEnrollCustomerMutation.Status(
                                                __typename = "EnrollCustomerMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = 200,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidEnrollCustomerMutation.Data(
                enrollCustomer = enrollCustomer
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidEnrollCustomerMutation.Data>>()
                        .copy(response = mutationData)
        return gqlResponse
    }
}
