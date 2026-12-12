package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyShareTokenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyShareTokenMutation.OnHotelOpsCreateDigitalKeyShareToken
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CreateSharedMobileKeyTokenBuilderTest : MarriottBaseBuilderTest<CreateSharedMobileKeyTokenBuilder>() {

    companion object {
        private const val TOKEN = "shared-key-token"
        private const val EXPIRY_TIME = "shared-key-token-expiry-time"
    }

    private val sharedKeyService: SharedKeyService = mockk(relaxed = true)

    override fun builderProvider(): CreateSharedMobileKeyTokenBuilder =
            CreateSharedMobileKeyTokenBuilder(
                    sharedKeyService = sharedKeyService
            )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert success when createDigitalKeyShareToken returns successful response with no errors`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateDigitalKeyShareToken(
                        token = TOKEN,
                        expiresAt = EXPIRY_TIME,
                )
        )

        coEvery {
            sharedKeyService.createDigitalKeyShareToken(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateDigitalKeyShareTokenMutation.Data>()
        )

        val result = builder.createDigitalKeyShareToken(params = defaultData())
        result.verifySuccess {
            token isEqualTo TOKEN
            expiryTime isEqualTo EXPIRY_TIME
        }
    }

    @Test
    fun `assert failure when createDigitalKeyShareToken returns successful response but has null token`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateDigitalKeyShareToken(
                        token = null,
                        expiresAt = EXPIRY_TIME,
                )
        )

        coEvery {
            sharedKeyService.createDigitalKeyShareToken(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateDigitalKeyShareTokenMutation.Data>()
        )

        val result = builder.createDigitalKeyShareToken(params = defaultData())
        result.verifyFailure {
            message isEqualTo "token or expiryTime is null or empty"
        }
    }

    @Test
    fun `assert failure when createDigitalKeyShareToken returns successful response but has null expiryTime`() = runTest {
        registerDefaultValue(
                OnHotelOpsCreateDigitalKeyShareToken(
                        token = TOKEN,
                        expiresAt = null,
                )
        )

        coEvery {
            sharedKeyService.createDigitalKeyShareToken(any())
        } returns EitherUtils.buildGQLSuccessEither(
                defaultData<AndroidCreateDigitalKeyShareTokenMutation.Data>()
        )

        val result = builder.createDigitalKeyShareToken(params = defaultData())
        result.verifyFailure {
            message isEqualTo "token or expiryTime is null or empty"
        }
    }

    @Test
    fun `assert failure when createDigitalKeyShareToken returns failed response`() = runTest {
        coEvery {
            sharedKeyService.createDigitalKeyShareToken(any())
        } returns EitherUtils.buildGQLFailureError()

        val result = builder.createDigitalKeyShareToken(params = defaultData())
        result.verifyFailure()
    }

    @Test
    fun `assert failure when createDigitalKeyShareToken gql success with an error`() = runTest {
        coEvery {
            sharedKeyService.createDigitalKeyShareToken(any())
        } returns buildGQLSuccessWithError()

        val result = builder.createDigitalKeyShareToken(params = defaultData())
        result.verifyFailure()
    }

    private fun buildGQLSuccessWithError(): Either.Success<GQLResponse<AndroidCreateDigitalKeyShareTokenMutation.Data>> =
            Either.Success(
                    GQLResponse(
                            response = defaultData<AndroidCreateDigitalKeyShareTokenMutation.Data>(),
                            hasError = true,
                            error = listOf(newApolloError(message = "errorMsg")),
                            operationName = "androidCreateDigitalKeyShareToken"
                    )
            )
}
