package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDigitalKeyInvitationSentMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ConfirmSharedKeyInvitationSentBuilderTest : MarriottBaseBuilderTest<ConfirmSharedKeyInvitationSentBuilder>() {

    companion object {
        private val TRIP = defaultData<Trip>()
        private const val TOKEN = "token"
        private const val DEVICE_ID = "some-device-id"
        private const val EXPIRY_TIME = "expiry-time"
        private const val RECIPIENT_NICKNAME = "nickname"

    }

    private val sharedKeyService: SharedKeyService = mockk(relaxed = true)

    override fun builderProvider(): ConfirmSharedKeyInvitationSentBuilder =
            ConfirmSharedKeyInvitationSentBuilder(sharedKeyService = sharedKeyService)

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert success when confirmSharedKeyInvitationSent returns successful response with no errors`() = runTest {
        registerDefaultValue(
                AndroidDttResponseStatus::class,
                AndroidDttResponseStatus(
                        code = "",
                        errors = emptyList(),
                        httpStatus = HttpResponseStatus.SUCCESS_OK,
                        __typename = "ResponseStatus",
                        warnings = emptyList()
                )
        )

        coEvery {
            sharedKeyService.confirmDigitalKeyInvitationSent(any())
        } returns EitherUtils.buildGQLSuccessEither(
            defaultData<AndroidConfirmDigitalKeyInvitationSentMutation.Data>()
        )

        val result = builder.confirmSharedKeyInvitationSent(
                trip = TRIP,
                deviceId = DEVICE_ID,
                token = TOKEN,
                expiryTime = EXPIRY_TIME,
                recipientNickname = RECIPIENT_NICKNAME,
                termsAndConditionsAccepted = true,
        )

        result.verifySuccess()
    }

    @Test
    fun `assert failure when confirmSharedKeyInvitationSent returns graphql error`() = runTest {
        coEvery {
            sharedKeyService.confirmDigitalKeyInvitationSent(any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.confirmSharedKeyInvitationSent(
                trip = TRIP,
                deviceId = DEVICE_ID,
                token = TOKEN,
                expiryTime = EXPIRY_TIME,
                recipientNickname = RECIPIENT_NICKNAME,
                termsAndConditionsAccepted = true,
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when confirmSharedKeyInvitationSent returns successful response with errors`() = runTest {
        coEvery {
            sharedKeyService.confirmDigitalKeyInvitationSent(any())
        } returns buildGQLSuccessWithError()

        val result = builder.confirmSharedKeyInvitationSent(
                trip = TRIP,
                deviceId = DEVICE_ID,
                token = TOKEN,
                expiryTime = EXPIRY_TIME,
                recipientNickname = RECIPIENT_NICKNAME,
                termsAndConditionsAccepted = true,
        )

        result.verifyFailure()
    }

    @Test
    fun `assert failure when confirmSharedKeyInvitationSent returns successful response when httpStatus is not 200`() = runTest {
        registerDefaultValue(
                AndroidDttResponseStatus::class,
                AndroidDttResponseStatus(
                        code = "",
                        errors = emptyList(),
                        httpStatus = HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR,
                        __typename = "ResponseStatus",
                        warnings = emptyList()
                )
        )

        coEvery {
            sharedKeyService.confirmDigitalKeyInvitationSent(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidConfirmDigitalKeyInvitationSentMutation.Data>()
        )

        val result = builder.confirmSharedKeyInvitationSent(
                trip = TRIP,
                deviceId = DEVICE_ID,
                token = TOKEN,
                expiryTime = EXPIRY_TIME,
                recipientNickname = RECIPIENT_NICKNAME,
                termsAndConditionsAccepted = true,
        )

        result.verifyFailure()
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidConfirmDigitalKeyInvitationSentMutation.Data>> =
            Either.Success(
                    GQLResponse(
                            response = defaultData(),
                            hasError = true,
                            error = listOf(newApolloError(message = "errorMsg")),
                            operationName = "androidConfirmDigitalKeyInvitationSent"
                    )
            )
}
