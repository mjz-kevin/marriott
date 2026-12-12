package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerFeatureDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerFeatureDetails.Feature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.AncillaryFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PreferencesFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PrivacyConsentFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus.Message
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation.Address
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation.Address1
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation.Email
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation.Phone
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRequestInclude
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class GQLUserInfoBuilderTest : MarriottBaseBuilderTest<GQLUserInfoBuilder>() {

    private val userApiService: UserGQLService = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)

    override fun builderProvider(): GQLUserInfoBuilder =
            GQLUserInfoBuilder(
                    userAPIService = userApiService,
                    pushNotificationRepository = pushNotificationRepository,
                    lookupsRepository = lookupsRepository
            )

    override fun setup() {
        super.setup()
        every { lookupsRepository.communicationOptionsTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.COMMUNICATION_OPTIONS_TYPE_TYPES,
                        dataItemList = defaultDataList<DataItem>(2) { _, obj ->
                            obj.copy(
                                    code = "EML",
                                    label = "Email",
                                    description = "Email"
                            )
                        },
                        label = "CommunicationOptions"
                )
        )
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.getDeviceId() } returns "deviceId"
        coEvery { pushNotificationRepository.getGuestServiceId() } returns "someGuestServiceId"
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given customerId is EMPTY when fetch user basic info api called then verify GQL Error Response`() {
        //given
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = ""
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given builder is initialized when fetch user basic info api is called then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkUserBasicInfoSuccessGQLData()
        coEvery { userApiService.fetchUserBasicInfo("customerId") } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given customerProfile is NULL when fetch user basic info api is called then verify API failure`() {
        //given
        coEvery {
            userApiService.fetchUserBasicInfo(
                    "customerId"
            )
        } returns buildUserBasicInfoSuccessWithError()
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifyFailure()
        }
    }

    @Test
    fun `given builder is initialized when fetch user basic info api  is called then verify GQL Error Response`() {
        //given
        coEvery { userApiService.fetchUserBasicInfo("customerId") } returns Either.Failure(
                reason = GQLError(operationName = "userBasicInfoError")
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.build(
                    existingModel = null,
                    customerId = "customerId"
            )
            //then
            gpcLookUpsResponse.verifyError()
        }
    }

    @Test
    fun `given builder is initialized when postUserPreferences GQL is called then verify GQL Success Response`() {
        //given
        val mockkSuccessResponse = mockkPostUserPreferencesSuccessGQLData(statusCode = 200)
        coEvery {
            userApiService.postUserPreferences(
                    "customerId", "eTag",
                    listOf(
                            "1", "2", "3"
                    )
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.updateSavedPreferences(
                    customerId = "customerId",
                    eTag = "eTag",
                    listOf(
                            "1",
                            "2",
                            "3"
                    )
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    @Test
    fun `given statusCode 400 when postUserPreferences GQL is called then expect error message`() {
        //given
        val mockkSuccessResponse = mockkPostUserPreferencesSuccessGQLData(statusCode = 400)
        coEvery {
            userApiService.postUserPreferences(
                    "customerId", "eTag",
                    listOf(
                            "1", "2", "3"
                    )
            )
        } returns Either.Success(
                mockkSuccessResponse
        )
        setupBuilder()

        //when
        runTest {
            val gpcLookUpsResponse = builder.updateSavedPreferences(
                    customerId = "customerId",
                    eTag = "eTag",
                    listOf("1", "2", "3")
            )
            //then
            gpcLookUpsResponse.verifySuccess()
        }
    }

    private fun mockkPostUserPreferencesSuccessGQLData(
            statusCode: Int
    ): GQLResponse<AndroidUpdateUserPreferencesMutation.Data> {
        val customerPreferencesData =
                defaultData<AndroidUpdateUserPreferencesMutation.UpdateCustomerPreferences>().copy(
                        status = listOf(
                                AndroidUpdateUserPreferencesMutation.Status(
                                        __typename = "UpdateUserPreferences",
                                        responseStatus = ResponseStatus(
                                                code = statusCode.toString(),
                                                httpStatus = statusCode,
                                                messages = defaultData<List<Message>>()
                                        )
                                )
                        )
                )
        val userBasicInformationData =
                defaultData<AndroidUpdateUserPreferencesMutation.Data>().copy(
                        updateCustomerPreferences = customerPreferencesData
                )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateUserPreferencesMutation.Data>>().copy(
                        response = userBasicInformationData
                )
        return gqlResponse
    }

    private fun mockkUserBasicInfoSuccessGQLData(): GQLResponse<AndroidUserBasicInformationQuery.Data> {
        val customerData =
                defaultData<AndroidUserBasicInformationQuery.Customer>().copy(
                        subscriptions = listOf(
                                AndroidUserBasicInformationQuery.Subscription(
                                        guestServiceDeviceId = "someGuestServiceId",
                                        deviceId = "deviceId",
                                        subscribed = true,
                                        method = any()
                                )
                        ),
                        contactInformation = mockkUserContactInformation(),
                        profile = defaultData<AndroidUserBasicInformationQuery.Profile>(),
                        communicationOptions = listOf(
                                AndroidUserBasicInformationQuery.CommunicationOption(
                                        method = AndroidUserBasicInformationQuery.Method1(
                                                code = "Push",
                                                label = "label",
                                                description = "description"
                                        ),
                                        subscribed = true,
                                        type = AndroidUserBasicInformationQuery.Type(
                                                code = "Code",
                                                label = "label",
                                                description = "description"
                                        )
                                )
                        ),
                        preferences =
                        AndroidUserBasicInformationQuery.Preferences(
                                listOf(
                                        AndroidUserBasicInformationQuery.Preference(
                                                category = AndroidUserBasicInformationQuery.Category(
                                                        code = "code"
                                                ),
                                                description = "description",
                                                id = "id",
                                                scope = AndroidUserBasicInformationQuery.Scope(
                                                        type = AndroidUserBasicInformationQuery.Type2(
                                                                code = "code",
                                                                description = "description"
                                                        ),
                                                        value = "value"
                                                )
                                        )
                                )
                        ),
                        featuresByGroup = mockkUserBasicInfoFeatureByGroup()
                )
        val userBasicInformationData =
                defaultData<AndroidUserBasicInformationQuery.Data>().copy(
                        customer = customerData
                )
        val gqlResponse = defaultData<GQLResponse<AndroidUserBasicInformationQuery.Data>>().copy(
                response = userBasicInformationData
        )
        return gqlResponse
    }

    private fun mockkUserContactInformation(): AndroidUserBasicInformationQuery.ContactInformation =
            AndroidUserBasicInformationQuery.ContactInformation(
                    __typename = "typename",
                    userContactInformation = defaultData<UserContactInformation>().copy(
                            addresses = listOf(
                                    Address(
                                            type = any(),
                                            primary = true,
                                            isMailable = true,
                                            address = Address1(
                                                    line1 = "line1",
                                                    line2 = "line2",
                                                    city = "ABC",
                                                    stateProvince = "AK",
                                                    country = UserContactInformation.Country1(
                                                            code = "code",
                                                            description = "description"
                                                    ),
                                                    postalCode = "900871"

                                            )
                                    )
                            ),
                            phones = listOf(
                                    Phone(
                                            country = defaultData<UserContactInformation.Country>(),
                                            type = defaultData<UserContactInformation.Type>(),
                                            number = "0000000000"
                                    )
                            ),
                            emails = listOf(
                                    Email(
                                            address = "abc@yopmail.com",
                                            primary = true
                                    )
                            )
                    )
            )

    private fun buildUserBasicInfoSuccessWithError(): Either.Success<GQLResponse<AndroidUserBasicInformationQuery.Data>> =
            Either.Success(
                    GQLResponse(
                            response = defaultData<AndroidUserBasicInformationQuery.Data>().copy(
                                    customer = defaultData<AndroidUserBasicInformationQuery.Customer>().copy(
                                            profile = null
                                    )
                            ),
                            hasError = true,
                            error = listOf(newApolloError(message = "errorMsg")),
                            operationName = "userBasicInfo"
                    )
            )

    private fun mockkUserBasicInfoFeatureByGroup() =
            AndroidUserBasicInformationQuery.FeaturesByGroup(
                    __typename = "typename",
                    featuresByGroupFields = FeaturesByGroupFields(
                            ancillaryFeatures = listOf(
                                    AncillaryFeature(
                                            __typename = "typename",
                                            customerFeatureDetails = CustomerFeatureDetails(
                                                    feature = Feature(
                                                            code = "code",
                                                            enumCode = ConsumerFeatureTypes.ACTIVITIES_AND_HOBBY,
                                                            description = "description"
                                                    ),
                                                    value = "value"
                                            )
                                    )
                            ),
                            privacyConsentFeatures = listOf(
                                    PrivacyConsentFeature(
                                            __typename = "typename",
                                            customerFeatureDetails = CustomerFeatureDetails(
                                                    feature = Feature(
                                                            code = "code",
                                                            enumCode = ConsumerFeatureTypes.PET,
                                                            description = "description"
                                                    ),
                                                    value = "value"
                                            )
                                    )
                            ),
                            preferencesFeatures = listOf(
                                    PreferencesFeature(
                                            __typename = "typename",
                                            customerFeatureDetails = CustomerFeatureDetails(
                                                    feature = Feature(
                                                            code = "code",
                                                            enumCode = ConsumerFeatureTypes.BEVERAGE_ALCOHOLIC,
                                                            description = "description"
                                                    ),
                                                    value = "value"
                                            )
                                    )
                            )

                    )
            )
}
