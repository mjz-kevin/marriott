package com.marriott.mrt.v10.core.repositories.qr

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetQrCodeQuery
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class GQLCustomerQrCodeBuilderTest : MarriottBaseBuilderTest<GQLCustomerQrCodeBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)

    override fun builderProvider() = GQLCustomerQrCodeBuilder(userGQLService)

    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils)
        mockkObject(DeviceUtils.Application)
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given customerQrCode request being called when response is success then validate the success response`() {
        //given
        every { DeviceUtils.Application.getDeviceId() } returns "deviceId"
        coEvery {
            userGQLService.getCustomerQrCode(
                    customerId = "customerId",
                    deviceId = "deviceId"
            )
        } returns Either.Success(
                defaultData<GQLResponse<AndroidGetQrCodeQuery.Data>>().copy(
                        response = defaultData<AndroidGetQrCodeQuery.Data>().copy(
                                customer = defaultData<AndroidGetQrCodeQuery.Customer>().copy(
                                        qrCode = defaultData<AndroidGetQrCodeQuery.QrCode>().copy(
                                                encryptedPayLoad = "encryptedPayLoad",
                                                expireDateTime = any(),
                                                frstn = "frstn",
                                                lstn = "lstn",
                                                lvlTypeId = "lvlTypeId",
                                                refId = "refId",
                                                eliteLvl = "eliteLvl",
                                                acctStat = "acctStat",
                                                accountId = "accountId",
                                                dateDTM = "dateDTM"
                                        )
                                )
                        )
                )
        )
        setupBuilder()

        runTest {
            //when
            val customerQrCodeResponse = builder.build(customerId = "customerId") as? Either.Success

            //then
            assert(customerQrCodeResponse != null)
            customerQrCodeResponse?.verifySuccess {
                this isInstanceOf QRModel::class.java
                this.qrCodeResponse?.length.isGreaterThan(0) isEqualTo true
            }
        }
    }

    @Test
    fun `given customerQrCode request being called when response is failure then validate the failure response`() {
        //given
        every { DeviceUtils.Application.getDeviceId() } returns "deviceId"
        coEvery {
            userGQLService.getCustomerQrCode(
                    customerId = "customerId",
                    deviceId = "deviceId"
            )
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val customerQrCodeResponse = builder.build(customerId = "customerId") as? Either.Failure

            //then
            customerQrCodeResponse?.verifyError(message = "GQL_error")
        }
    }

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "MemberNumberService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", "403")),
            nonStandardFields = any()
    )
}
