package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateDigitalKeyDownloadMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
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

class ReportMobileKeyDownloadBuilderTest : MarriottBaseBuilderTest<ReportMobileKeyDownloadBuilder>() {
    private val mobileKeyService: MobileKeyService = mockk(relaxed = true)
    private val updateDigitalKeyDownloadData: AndroidUpdateDigitalKeyDownloadMutation.Data = mockk(relaxed = true)
    private val updateDigitalKeyParams: DTTUpdateDigitalKeyDownloadParams = mockk(relaxed = true)

    companion object {
        private const val OS_VERSION = "7.0"
        private const val MANUFACTURER = "Google"
        private const val MODEL = "Pixel XL"
        private const val VENDOR_SDK_VERSION = "5"
    }

    override fun builderProvider(): ReportMobileKeyDownloadBuilder = ReportMobileKeyDownloadBuilder(
            mobileKeyService = mobileKeyService
    )

    @Before
    fun setupTest() {
        setupBuilder()
        mockkObject(BuildInfo)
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
        unmockkObject(BuildInfo)
    }

    @Test
    fun `validate happy path for reporting mobile key was downloaded as auto download`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyDownload(input = any())
        } returns EitherUtils.buildGQLSuccessEither(updateDigitalKeyDownloadData)

        coEvery {
            updateDigitalKeyParams.autoDownload
        } returns true

        val result = builder.reportMobileKeyDownload(
                params = updateDigitalKeyParams
        )

        result.verifySuccess()
    }

    @Test
    fun `validate happy path for reporting mobile key was downloaded as manual download`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyDownload(input = any())
        } returns EitherUtils.buildGQLSuccessEither(updateDigitalKeyDownloadData)

        val result = builder.reportMobileKeyDownload(
                params = updateDigitalKeyParams
        )

        result.verifySuccess()
    }

    @Test
    fun `validate unhappy path for when successful response contains an error`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyDownload(input = any())
        } returns buildGQLSuccessWithError()

        val result = builder.reportMobileKeyDownload(
                params = updateDigitalKeyParams
        )

        result.verifyFailure()
    }

    @Test
    fun `validate unhappy path for when successful response contains an error but reports as not having error`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyDownload(input = any())
        } returns EitherUtils.buildGQLSuccessEither(updateDigitalKeyDownloadData)

        coEvery {
            updateDigitalKeyDownloadData.hotelOperations.guestServices.updateDigitalKeyDownload.onHotelOpsUpdateDigitalKeyDownloadErrors?.responseErrors
        } returns listOf(
                AndroidUpdateDigitalKeyDownloadMutation.ResponseError(
                        __typename = "ResponseError",
                        androidDttResponseStatus = defaultData<AndroidDttResponseStatus>().copy(
                                __typename = "AndroidDttResponseStatus",
                                httpStatus = 404,
                                code = "code",
                                errors = listOf(
                                        AndroidDttResponseStatus.Error(
                                                code = "code",
                                                message = "error"
                                        )
                                )
                        )
                )
        )

        val result = builder.reportMobileKeyDownload(
                params = updateDigitalKeyParams
        )

        result.verifyFailure()
    }

    @Test
    fun `validate unhappy path for when response is unsuccessful`() = runTest {
        coEvery {
            mobileKeyService.updateDigitalKeyDownload(input = any())
        } returns EitherUtils.buildGQLFailureError(errorMessage = "errorMsg")

        val result = builder.reportMobileKeyDownload(
                params = updateDigitalKeyParams
        )

        result.verifyFailure()
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidUpdateDigitalKeyDownloadMutation.Data>> {
        return Either.Success(
                GQLResponse(
                        response = defaultData<AndroidUpdateDigitalKeyDownloadMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidUpdateDigitalKeyDownload"
                )
        )
    }

}
