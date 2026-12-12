package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateSharedKeyStatusMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateSharedKeyStatusMutation.UpdateDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AcceptSharedKeyInvitationBuilderTest :
        MarriottBaseBuilderTest<AcceptSharedKeyInvitationBuilder>() {

    private val sharedKeyService: SharedKeyService = mockk(relaxed = true)

    companion object {
        private const val OS_VERSION = "osVersion"
        private const val MANUFACTURER = "manufacturer"
        private const val MODEL = "model"
    }

    override fun builderProvider(): AcceptSharedKeyInvitationBuilder =
            AcceptSharedKeyInvitationBuilder(sharedKeyService = sharedKeyService)

    @Before
    fun setupTest() {
        setupBuilder()
        registerDefaultValue(MobileKeyVendor.SAFLOK)
        mockkObject(DeviceUtils.BuildInfo)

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
    fun `assert success when updateDigitalKeyStatus returns successful response with no errors`() {
        registerDefaultValue(
                AndroidDttResponseStatus::class,
                AndroidDttResponseStatus(
                        __typename = "ResponseStatus",
                        code = "Success",
                        httpStatus = 200,
                        errors = emptyList(),
                        warnings = emptyList()
                )
        )

        coEvery {
            sharedKeyService.updateDigitalKeyStatus(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidUpdateSharedKeyStatusMutation.Data>()
        )

        runTest {
            val result = builder.acceptKey(defaultData<AcceptSharedKeyInvitationParams>())
            result.verifySuccess()
        }
    }

    @Test
    fun `assert failure when updateDigitalKeyStatus returns error response`() {
        registerDefaultValue(
                UpdateDigitalKeyStatus::class,
                UpdateDigitalKeyStatus(
                        __typename = "UpdateDigitalKeyStatus",
                        androidDttResponseStatus = null,
                        onHotelOpsUpdateDigitalKeyStatusErrors = null
                )
        )

        coEvery {
            sharedKeyService.updateDigitalKeyStatus(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidUpdateSharedKeyStatusMutation.Data>()
        )

        runTest {
            val result = builder.acceptKey(defaultData<AcceptSharedKeyInvitationParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when service returns gql success with error`() {
        registerDefaultValue(
                AndroidDttResponseStatus::class,
                AndroidDttResponseStatus(
                        __typename = "ResponseStatus",
                        code = "Success",
                        httpStatus = 200,
                        errors = emptyList(),
                        warnings = emptyList()
                )
        )

        coEvery {
            sharedKeyService.updateDigitalKeyStatus(any())
        } returns buildGQLSuccessWithError()

        runTest {
            val result = builder.acceptKey(defaultData<AcceptSharedKeyInvitationParams>())
            result.verifyFailure()
        }
    }

    @Test
    fun `assert failure when service returns gql failure`() {
        coEvery {
            sharedKeyService.updateDigitalKeyStatus(any())
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.acceptKey(defaultData<AcceptSharedKeyInvitationParams>())
            result.verifyFailure()
        }
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidUpdateSharedKeyStatusMutation.Data>> {
        return Either.Success(
                GQLResponse(
                        response = defaultData<AndroidUpdateSharedKeyStatusMutation.Data>(),
                        hasError = true,
                        error = listOf(newApolloError(message = "errorMsg")),
                        operationName = "androidUpdateSharedKeyStatus"
                )
        )
    }
}
