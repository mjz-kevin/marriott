package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerContactInformationMutation.HighRiskTransaction
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerContactInformationMutation.OnHrtUpdateCustomerContactInformationSuccessResponse
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserContactInformationMutation.ContactInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserContactInformationMutation.UpdateCustomerContactInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation.Status
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserProfileMutation.UpdateCustomerProfile
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ElevatedTokenRequiredError
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class GQLEditPersonalInformationBuilderTest :
    MarriottBaseBuilderTest<GQLEditPersonalInformationBuilder>() {

    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider(): GQLEditPersonalInformationBuilder =
            GQLEditPersonalInformationBuilder(userGQLService)

    @Test
    fun `given postUserPersonalContactInformation request is called when httpStatus is 200 then verify GQL success Response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse = mockRegisterLoyaltyPromotionsGQLData(
                any(),
                200
        )
        coEvery {
            userGQLService.postUserPersonalContactInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postPersonalInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given postUserPersonalContactInformation request is called when httpStatus is 400 then verify GQL Error Response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse = mockRegisterLoyaltyPromotionsGQLData(
                any(),
                400
        )
        coEvery {
            userGQLService.postUserPersonalContactInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postPersonalInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifyError("Unable to process editing personal information")
        }
    }

    @Test
    fun `given postUserPersonalContactInformation request is called then verify GQL Error Response`() {
        //given
        coEvery {
            userGQLService.postUserPersonalContactInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "UserPersonalContactInformation")
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postPersonalInformation(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given updatePersonalContactInformationWithHrt request is called then verify GQL Error Response`() {
        //given
        coEvery {
            userGQLService.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "UserPersonalContactInformation")
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given updatePersonalContactInformationWithHrt request is called when httpStatus is 200 then verify GQL success Response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse =
                mockHrtUpdateCustomerContactInformationData(
                        httpStatus = 200,
                        successResponse = OnHrtUpdateCustomerContactInformationSuccessResponse(
                                contactInformation = AndroidHrtUpdateCustomerContactInformationMutation.ContactInformation(
                                        addresses = emptyList()
                                )
                        )
                )

        coEvery {
            userGQLService.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()

            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given updatePersonalContactInformationWithHrt request is called when httpStatus is 400 then verify GQL failure response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse =
                mockHrtUpdateCustomerContactInformationData(
                        httpStatus = 400,
                    successResponse = null
                )

        coEvery {
            userGQLService.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.updatePersonalContactInformationWithHrt(
                    customerId = "",
                    eTag = "",
                    personalInfo = any()
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given postUserGenderInformation request is called then verify GQL Error Response`() {
        //given
        coEvery {
            userGQLService.postUserGenderInformation(
                    customerId = "",
                    eTag = "",
                    gender = any()
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "postUserGenderInformation")
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postGenderPersonalInformation(
                    customerId = "",
                    eTag = "",
                    gender = any()
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given postUserGenderInformation request is called when httpStatus is 200 then verify GQL success Response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse =
                mockAndroidUpdateUserProfileData(
                        httpStatus = 200,
                )

        coEvery {
            userGQLService.postUserGenderInformation(
                    customerId = "",
                    eTag = "",
                    gender = ""

            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postGenderPersonalInformation(
                    customerId = "",
                    eTag = "",
                    gender = ""
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given postUserGenderInformation request is called when httpStatus is 400 then verify GQL failure response`() {
        //given
        val mockkRegisterLoyaltyPromotionsSuccessResponse =
                mockAndroidUpdateUserProfileData(
                        httpStatus = 400,
                )

        coEvery {
            userGQLService.postUserGenderInformation(
                    customerId = "",
                    eTag = "",
                    gender = ""
            )
        } returns Either.Success(
                mockkRegisterLoyaltyPromotionsSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postGenderPersonalInformation(
                    customerId = "",
                    eTag = "",
                    gender = ""
            )
            //then
            gpcLookUpsResponse.verifyError("Unable to process editing personal information")
        }
    }

    @Test
    fun `given postBirthDayPersonalInformation request is called then verify GQL Error Response`() {
        //given
        coEvery {
            userGQLService.postUserBirthDayInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
        } returns Either.Failure(
                reason = GQLError(operationName = "postUserBirthDayInformation")
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postBirthDayPersonalInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given postBirthDayPersonalInformation request is called when httpStatus is 200 then verify GQL success Response`() {
        //given
        val mockkBirthDayPersonalInformationSuccessResponse =
                mockBirthDayPersonalInformationData(
                        httpStatus = 200,
                )

        coEvery {
            userGQLService.postUserBirthDayInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
        } returns Either.Success(
                mockkBirthDayPersonalInformationSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postBirthDayPersonalInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given postBirthDayPersonalInformation request is called when httpStatus is 400 then verify GQL failure response`() {
        //given
        val mockkBirthDayPersonalInformationSuccessResponse =
                mockBirthDayPersonalInformationData(
                        httpStatus = 400,
                )

        coEvery {
            userGQLService.postUserBirthDayInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
        } returns Either.Success(
                mockkBirthDayPersonalInformationSuccessResponse
        )
        setupBuilder()
        //when
        runTest {
            val gpcLookUpsResponse = builder.postBirthDayPersonalInformation(
                    customerId = "",
                    eTag = "",
                    birthDay = ""
            )
            //then
            gpcLookUpsResponse.verifyError("Unable to process editing personal information")
        }
    }

    @Test
    fun `given EditedPersonalInformation request is called when httpStatus is 400 then verify GQL success Response`() {
        //given
        val editPersonalInformation = EditedPersonalInformation(
                streetAddressLine1 = "", streetAddressLine2 = "",
                city = "TEXAS", state = "", country = "USA",
                countryCode = "", zipCode = "", userEmail = "", phoneNumber = "",
                userPhoneNumberCode = "", userHomePhoneNumber = "", userHomePhoneNumberCode = "",
                userBusinessPhoneNumberCode = "", userBusinessPhoneNumber = ""
        )
        val userInfoModel = UserInfoModel(
                customerId = "customerId", givenName = "givenName", lastName = "lastName",
                localizedGivenName = "", localizedLastName = "", isEmailSubscribed = false,
                isNotificationSubscribed = false, savedPropertyIds = emptyList(),
                addresses = emptyList(), phones = emptyList(), emails = emptyList(),
                isSubscribedForOffer = true, communicationOptions = emptyList(),
                featuresByGroup = null, roomPreferences = emptyList(),
                userRelationships = emptyList(), preferredLanguageCode = "", birthday = "",
                gender = null, mfaOptIn = true
        )
        setupBuilder()
        //when
        builder.buildUserInfoModel(editPersonalInformation, userInfoModel)
        //then
        assertEquals("customerId", userInfoModel.customerId)
        assertEquals("TEXAS", editPersonalInformation.city)
        assertEquals("USA", editPersonalInformation.country)
    }

    private fun mockRegisterLoyaltyPromotionsGQLData(
            updateUserContactInformation: ContactInformation,
        httpStatus: Int
    ): GQLResponse<AndroidUpdateUserContactInformationMutation.Data> {
        val contactInformation = defaultData<UpdateCustomerContactInformation>().copy(
                contactInformation = updateUserContactInformation,
                status = listOf(
                        AndroidUpdateUserContactInformationMutation.Status(
                                __typename = "UpdateUserContactInformation",
                                responseStatus = ResponseStatus(
                                        code = "200",
                                        httpStatus = httpStatus,
                                        messages = emptyList()
                                )

                        )
                )
        )
        val androidRegisterLoyaltyPromotionsData =
                defaultData<AndroidUpdateUserContactInformationMutation.Data>().copy(
                        updateCustomerContactInformation = contactInformation
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateUserContactInformationMutation.Data>>().copy(
                        response = androidRegisterLoyaltyPromotionsData
                )

        return gqlResponse
    }

    private fun mockHrtUpdateCustomerContactInformationData(
            httpStatus: Int,
        successResponse: OnHrtUpdateCustomerContactInformationSuccessResponse?
    ): GQLResponse<AndroidHrtUpdateCustomerContactInformationMutation.Data> {
        val updatedContactInformation = defaultData<HighRiskTransaction>().copy(
                updateCustomerContactInformation = AndroidHrtUpdateCustomerContactInformationMutation.UpdateCustomerContactInformation(
                        __typename = "HrtUpdateUserContactInformation",
                        onHrtUpdateCustomerContactInformationSuccessResponse = successResponse,
                        responseStatus = ResponseStatus(
                                code = "200",
                                httpStatus = httpStatus,
                                messages = emptyList()
                        ),
                        elevatedTokenRequiredError = ElevatedTokenRequiredError(
                                emailAddress = "email",
                                mfaOptions = emptyList(),
                                phones = emptyList(),
                                sessionId = ""
                        )
                ),
        )
        val androidRegisterLoyaltyPromotionsData =
                defaultData<AndroidHrtUpdateCustomerContactInformationMutation.Data>().copy(
                        highRiskTransaction = updatedContactInformation
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidHrtUpdateCustomerContactInformationMutation.Data>>().copy(
                        response = androidRegisterLoyaltyPromotionsData
                )
        return gqlResponse
    }

    private fun mockAndroidUpdateUserProfileData(
            httpStatus: Int
    ): GQLResponse<AndroidUpdateUserProfileMutation.Data> {
        val updatedContactInformation = defaultData<AndroidUpdateUserProfileMutation.Data>().copy(
                updateCustomerProfile = UpdateCustomerProfile(
                        profile = any(),
                        status = listOf(
                                AndroidUpdateUserProfileMutation.Status(
                                        __typename = "UpdateUserProfileData",
                                        responseStatus = ResponseStatus(
                                                code = "200",
                                                httpStatus = httpStatus,
                                                messages = emptyList()
                                        )

                                )
                        )
                )
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateUserProfileMutation.Data>>().copy(
                        response = updatedContactInformation
                )
        return gqlResponse
    }

    private fun mockBirthDayPersonalInformationData(
            httpStatus: Int
    ): GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data> {
        val updatedContactInformation =
                defaultData<AndroidUpdateUserPersonalInformationMutation.Data>().copy(
                        updateCustomerPersonalInformation = AndroidUpdateUserPersonalInformationMutation.UpdateCustomerPersonalInformation(
                                personalInformation = any(),
                                status = listOf(
                                        Status(
                                                __typename = "updatedContactInformation",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = httpStatus,
                                                        messages = emptyList()
                                                )

                                        )
                                )
                        )
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data>>().copy(
                        response = updatedContactInformation
                )
        return gqlResponse
    }
}
