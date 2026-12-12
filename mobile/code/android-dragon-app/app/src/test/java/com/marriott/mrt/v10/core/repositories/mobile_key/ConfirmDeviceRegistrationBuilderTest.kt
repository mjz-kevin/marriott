package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDeviceRegistrationMutation
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ConfirmDeviceRegistrationBuilderTest : MarriottBaseBuilderTest<ConfirmDeviceRegistrationBuilder>() {
    private val mobileKeyService: MobileKeyService = mockk(relaxed = true)
    private val confirmDeviceRegistrationData: AndroidConfirmDeviceRegistrationMutation.Data = mockk(relaxed = true)
    private val confirmDeviceRegistrationParams: DTTConfirmDeviceRegistrationParams = mockk(relaxed = true)

    companion object {
        private const val VENDOR_SDK_VERSION = "5"
        private const val OS_VERSION = "7.0"
        private const val MANUFACTURER = "Google"
        private const val MODEL = "Pixel XL"
    }

    override fun builderProvider(): ConfirmDeviceRegistrationBuilder =
            ConfirmDeviceRegistrationBuilder(mobileKeyService = mobileKeyService)

    @Before
    fun setupTest() {
        setupBuilder()
        mockkObject(DeviceUtils.BuildInfo)
        every {
            DeviceUtils.BuildInfo.sdkVersion()
        } returns VENDOR_SDK_VERSION.toInt()

        every {
            DeviceUtils.BuildInfo.releaseVersion()
        } returns OS_VERSION

        every {
            DeviceUtils.BuildInfo.manufacturer()
        } returns MANUFACTURER

        every {
            DeviceUtils.BuildInfo.model()
        } returns MODEL
    }

    override fun tearDown() {
        unmockkObject(DeviceUtils.BuildInfo)
        super.tearDown()
    }

    @Test
    fun `validate happy path where confirmDeviceRegistration returns true`() = runTest {
        coEvery {
            mobileKeyService.confirmDeviceRegistration(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = confirmDeviceRegistrationData,
                operationName = "confirmDeviceRegistration"
        )

        coEvery {
            confirmDeviceRegistrationData.hotelOperations.guestServices.confirmDeviceRegistration.onHotelOpsConfirmDeviceRegistration?.isDeviceRegistered
        } returns true

        val result = builder.confirmDeviceRegistration(
                params = confirmDeviceRegistrationParams
        )

        result.verifySuccess {
            assert(this == DeviceRegistrationStatus.REGISTERED)
        }
    }

    @Test
    fun `validate happy path where confirmDeviceRegistration returns false`() = runTest {
        coEvery {
            mobileKeyService.confirmDeviceRegistration(input = any())
        } returns EitherUtils.buildGQLSuccessEither(
                data = confirmDeviceRegistrationData,
                operationName = "confirmDeviceRegistration"
        )

        coEvery {
            confirmDeviceRegistrationData.hotelOperations.guestServices.confirmDeviceRegistration.onHotelOpsConfirmDeviceRegistration?.isDeviceRegistered
        } returns false

        val result = builder.confirmDeviceRegistration(
                params = confirmDeviceRegistrationParams
        )

        result.verifySuccess {
            assert(this == DeviceRegistrationStatus.NOT_REGISTERED)
        }
    }

    @Test
    fun `validate unhappy path where confirmDeviceRegistration graphql is successful but response contains an error`() = runTest {
        coEvery {
            mobileKeyService.confirmDeviceRegistration(input = any())
        } returns buildSuccessWithError()

        val result = builder.confirmDeviceRegistration(
                params = confirmDeviceRegistrationParams
        )

        result.verifyFailure()
    }

    @Test
    fun `validate unhappy path where confirmDeviceRegistration graphql returns an error`() = runTest {
        coEvery {
            mobileKeyService.confirmDeviceRegistration(input = any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.confirmDeviceRegistration(
                params = confirmDeviceRegistrationParams
        )

        result.verifyFailure()
    }

    private fun buildSuccessWithError(): Either.Success<GQLResponse<AndroidConfirmDeviceRegistrationMutation.Data>> =
            Either.Success(
                    GQLResponse(
                            response = defaultData<AndroidConfirmDeviceRegistrationMutation.Data>(),
                            hasError = true,
                            error = listOf(newApolloError(message = "errorMsg")),
                            operationName = "confirmDeviceRegistration"
                    )
            )
}
