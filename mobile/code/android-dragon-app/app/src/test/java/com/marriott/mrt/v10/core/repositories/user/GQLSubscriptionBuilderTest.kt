package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerCommunicationOptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerCommunicationOptionsMutation.UpdateCustomerCommunicationOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerSubscriptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerCommunicationOptionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.repositories.user.GQLSubscriptionBuilder.Companion.COMM_PREF_TYPE_MARKET
import com.marriott.mrt.v10.core.repositories.user.GQLSubscriptionBuilder.Companion.NOTIFICATION_METHOD
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class GQLSubscriptionBuilderTest : MarriottBaseBuilderTest<GQLSubscriptionBuilder>() {
    private val userAPIService: UserGQLService = mockk(relaxed = true)

    companion object {
        private const val BUILD_MAN = "manufacturer"
        private const val BUILD_MODEL = "model"
        private const val DEVICE_PIXEL = 2240
        private const val RELEASE_VERSION = "1.0"
        private const val MANUFACTURER = "Google"
    }

    override fun builderProvider(): GQLSubscriptionBuilder =
            GQLSubscriptionBuilder(userAPIService)

    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils.BuildInfo)
        every { DeviceUtils.BuildInfo.manufacturer() } returns BUILD_MAN
        every { DeviceUtils.BuildInfo.model() } returns BUILD_MODEL
        every { DeviceUtils.BuildInfo.releaseVersion() } returns RELEASE_VERSION
        every { DeviceUtils.BuildInfo.manufacturer() } returns MANUFACTURER

        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.getDevicePixel() } returns DEVICE_PIXEL
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given updatePushSubscription request is called and when response is success, then validate happy path`(): Unit =
            runBlocking {
                //given
                val mockkSuccessResponse = mockkUpdatePushSubscriptionSuccessGQLData()
                coEvery {
                    userAPIService.updateCustomerSubscriptions(
                            "customerId",
                            any()
                    )
                } returns Either.Success(mockkSuccessResponse)
                setupBuilder()

                //when
                val changePasswordResponse = builder.buildUpdatePushSubscription(
                        customerId = "customerId",
                        stayPushInd = true,
                        deviceId = "deviceId",
                        guestServiceId = "guestServiceId"
                ) as? Either.Success

                //then
                changePasswordResponse?.verifySuccess()
            }

    @Test
    fun `given builder is initialized when updatePushSubscription request is called then verify GQL Error Response`() {
        //given
        coEvery {
            userAPIService.updateCustomerSubscriptions(
                    "customerId",
                    any()
            )
        } returns Either.Failure(reason = GQLError(operationName = "ChangePassword"))
        setupBuilder()

        runTest {
            //when
            val changePasswordResponse = builder.buildUpdatePushSubscription(
                    customerId = "customerId",
                    stayPushInd = true,
                    deviceId = "deviceId",
                    guestServiceId = "guestServiceId"
            ) as? Either.Failure

            //then
            changePasswordResponse?.verifyError()
        }
    }

    @Test
    fun `given builder is initialized when isOfferEnabled is TRUE then expect correct list of CommunicationOptionsModel`() {
        //given
        setupBuilder()

        //when
        val result = builder.buildOffersPromotionsCommOptionModelList(isOfferEnabled = true)

        //then
        assertEquals(1, result.size)
        assertEquals(NOTIFICATION_METHOD, result[0].methodCode)
        assertEquals(COMM_PREF_TYPE_MARKET, result[0].typeCode)
        assertEquals(true, result[0].subscribed)
    }

    @Test
    fun `given updateCommunicationOptionsSubscription request is called and when response is success, then validate happy path`() =
            runTest {
                //given
                val mockkSuccessResponse = mockkCustomerCommunicationOptionsSubscriptionGQLData()
                val remoteOptionModelList = listOf(
                        CommunicationOptionsModel(
                                methodCode = NOTIFICATION_METHOD,
                                typeCode = "MGRS",
                                subscribed = true
                        )
                )
                val communicationOptionsList = listOf(
                        CustomerCommunicationOptionInput(
                                method = LookupInput(NOTIFICATION_METHOD).toOptional(),
                                type = LookupInput("MGRS").toOptional(),
                                subscribed = true.toOptional()
                        )
                )
                coEvery {
                    userAPIService.updateCustomerCommunicationOptionsSubscription(
                            "customerId", any(), communicationOptionsList
                    )
                } returns Either.Success(
                        mockkSuccessResponse
                )
                setupBuilder()

                //when
                val result = builder.updateCommunicationOptionsSubscription(
                        customerId = "customerId",
                        revisionToken = any(),
                        userChangedOptionsModelList = remoteOptionModelList,
                        remoteOptionModelList = remoteOptionModelList
                ) as? Either.Success

                //then
                result?.verifySuccess()
            }

    private fun mockkCustomerCommunicationOptionsSubscriptionGQLData(): GQLResponse<AndroidUpdateCustomerCommunicationOptionsMutation.Data> {
        val updateCustomerCommunicationOptions =
                defaultData<UpdateCustomerCommunicationOptions>().copy(
                        options = listOf(
                                AndroidUpdateCustomerCommunicationOptionsMutation.Option(
                                        method = AndroidUpdateCustomerCommunicationOptionsMutation.Method(
                                                code = NOTIFICATION_METHOD,
                                                description = "description",
                                                label = "label"
                                        ),
                                        type = AndroidUpdateCustomerCommunicationOptionsMutation.Type(
                                                code = "MGRS",
                                                description = "description",
                                                label = "label"
                                        ),
                                        subscribed = true
                                )
                        ),
                        status = listOf(
                                AndroidUpdateCustomerCommunicationOptionsMutation.Status(
                                        __typename = "UpdateCustomerCommunicationOptionsSubscription",
                                        responseStatus = ResponseStatus(
                                                code = "200",
                                                httpStatus = 200,
                                                messages = emptyList()
                                        )
                                )
                        )
                )
        val mutationData = AndroidUpdateCustomerCommunicationOptionsMutation.Data(
                updateCustomerCommunicationOptions = updateCustomerCommunicationOptions
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateCustomerCommunicationOptionsMutation.Data>>().copy(
                        response = mutationData
                )
        return gqlResponse
    }

    private fun mockkUpdatePushSubscriptionSuccessGQLData(): GQLResponse<AndroidUpdateCustomerSubscriptionsMutation.Data> {
        val customerPassword =
                defaultData<AndroidUpdateCustomerSubscriptionsMutation.UpdateCustomerSubscriptions>()
                        .copy(
                                subscriptions = mutableListOf(
                                        AndroidUpdateCustomerSubscriptionsMutation.Subscription(
                                                deviceId = "deviceId",
                                                deviceInfo = "Google model oneUat2 10.48.0-1000-UAT2-DEBUG 2240 dpi  1.0 API( 0)",
                                                guestServiceDeviceId = "guestServiceId",
                                                subscribed = true,
                                                method = AndroidUpdateCustomerSubscriptionsMutation.Method(
                                                        code = NOTIFICATION_METHOD,
                                                        description = "description",
                                                        enumCode = "enumCode",
                                                        label = "label"
                                                ),
                                                brand = AndroidUpdateCustomerSubscriptionsMutation.Brand(
                                                        code = "All"
                                                ),
                                                type = AndroidUpdateCustomerSubscriptionsMutation.Type(
                                                        code = "MGRS",
                                                        description = "description",
                                                        enumCode = "enumCode",
                                                        label = "label"
                                                )
                                        )
                                ),
                                status = listOf(
                                        AndroidUpdateCustomerSubscriptionsMutation.Status(
                                                __typename = "UpdatePushSubscriptionMutationStatus",
                                                responseStatus = ResponseStatus(
                                                        code = "200",
                                                        httpStatus = 200,
                                                        messages = emptyList()
                                                )
                                        )
                                )
                        )
        val mutationData = AndroidUpdateCustomerSubscriptionsMutation.Data(
                updateCustomerSubscriptions = customerPassword
        )
        val gqlResponse =
                defaultData<GQLResponse<AndroidUpdateCustomerSubscriptionsMutation.Data>>().copy(
                        response = mutationData
                )
        return gqlResponse
    }
}
