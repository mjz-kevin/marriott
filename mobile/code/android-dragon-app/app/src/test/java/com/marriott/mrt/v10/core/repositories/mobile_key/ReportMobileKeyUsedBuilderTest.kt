package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyUsedMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyUsedMutation.OnHotelOpsUpdateDigitalKeyUsedErrors
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyUsedMutation.UpdateDigitalKeyUsed
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.BuildInfo
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class ReportMobileKeyUsedBuilderTest : MarriottBaseBuilderTest<ReportMobileKeyUsedBuilder>() {
    private val mobileKeyService: MobileKeyService = mockk(relaxed = true)

    override fun builderProvider() = ReportMobileKeyUsedBuilder(mobileKeyService)

    companion object {
        private const val OS_VERSION = "7.0"
        private const val MANUFACTURER = "Google"
        private const val MODEL = "Pixel XL"
        private const val VENDOR_SDK_VERSION = "5"
        private const val DEVICE_ID = "fCbhrVlJSI2aaCYEQdiMLg"
    }

    @Before
    fun setupTest() {
        setupBuilder()
        mockkObject(DeviceUtils.Application)
        mockkObject(BuildInfo)
        registerDefaultValue(MobileKeyVendor.ONITY)
        registerDefaultValue(MobileKeyException.UNLOCK_REQUEST_TIMEOUT)

        coEvery {
            DeviceUtils.Application.getGuestServiceDeviceId()
        } returns DEVICE_ID

        every {
            BuildInfo.sdkVersion()
        } returns VENDOR_SDK_VERSION.toInt()

        every {
            BuildInfo.releaseVersion()
        } returns OS_VERSION

        every {
            BuildInfo.manufacturer()
        } returns MANUFACTURER

        every {
            BuildInfo.model()
        } returns MODEL
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkObject(DeviceUtils.Application)
        unmockkObject(BuildInfo)
    }

    @Test
    fun `assert success when updateDigitalKeyStatus returns onResponseStatus Success`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyUsed(input = any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData<AndroidUpdateDigitalKeyUsedMutation.Data>())

        val result = builder.updateDigitalKeyUsed(
                params = defaultData<DTTUpdateDigitalMobileKeyUsedParams>()
        )

        result.verifySuccess()
    }

    @Test
    fun `assert failure when updateDigitalKeyStatus returns onHotelOpsUpdateDigitalKeyUsedErrors`() = runTest {
        registerDefaultValue(
                UpdateDigitalKeyUsed::class,
                UpdateDigitalKeyUsed(
                        __typename = "UpdateDigitalKeyUsed",
                        onHotelOpsUpdateDigitalKeyUsedErrors = defaultData<OnHotelOpsUpdateDigitalKeyUsedErrors>().copy(
                                responseErrors = listOf(defaultData())
                        ),
                        androidDttResponseStatus = null
                )
        )

        coEvery {
            mobileKeyService.updateDigitalKeyUsed(input = any())
        } returns EitherUtils.buildGQLSuccessEither(defaultData<AndroidUpdateDigitalKeyUsedMutation.Data>())

        val result = builder.updateDigitalKeyUsed(
                params = defaultData<DTTUpdateDigitalMobileKeyUsedParams>()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when GQLResponse has error`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyUsed(input = any())
        } returns buildGQLSuccessWithError()

        val result = builder.updateDigitalKeyUsed(
                params = defaultData<DTTUpdateDigitalMobileKeyUsedParams>()
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when mobileKeyService returns a failure`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyUsed(input = any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.updateDigitalKeyUsed(
                params = defaultData<DTTUpdateDigitalMobileKeyUsedParams>()
        )

        result.verifyFailure()
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidUpdateDigitalKeyUsedMutation.Data>> {
        return Either.Success(
                GQLResponse(
                        response = defaultData<AndroidUpdateDigitalKeyUsedMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidUpdateDigitalKeyUsed"
                )
        )
    }

}
