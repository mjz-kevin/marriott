package com.marriott.mrt.v10.core.repositories.signin

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChallengeUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAARefreshAccessTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAASignInUserWithoutMFAQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSignInUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AuthenticatedUser
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.OneTimePasswordRequiredUser
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseMessage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.signIn.MFAOptionType
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

class SignInBuilderTest : MarriottBaseBuilderTest<SignInBuilder>() {
    private val userGQLService: UserGQLService = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun builderProvider() = SignInBuilder(userGQLService, authManager)

    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils.Application)
        mockkObject(LocaleUtils)
        mockkObject(MFAOptionType)
        every { DeviceUtils.Application.getGeneratedDeviceId() } returns "GeneratedDeviceId"
        every { LocaleUtils.getDeviceLanguage() } returns "DeviceLanguage"
        every { LocaleUtils.getCurrentLocaleCountry() } returns "CurrentLocaleCountry"
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given username && password are not null or empty when requesting for EAA sign in API call and response is success then validate success response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifySuccess {
                accessToken isEqualTo "accessToken"
                altCustomerId isEqualTo "alternateCustomerId"
                rewardsNumber isEqualTo "customerId"
                expiresIn isEqualTo 90
                refreshToken isEqualTo "refreshToken"
                emailAddress isEqualTo ""
                phoneNumbers?.size isEqualTo 0
                sessionId isEqualTo ""
                mfaOptions?.size isEqualTo 0
                otpRequired isEqualTo false
            }
        }
    }

    @Test
    fun `given username && password are null or empty when requesting for EAA sign in API call then validate failure response`() {
        //given
        val username = ""
        val password = ""
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifyError(message = "Username or password is null")
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting for EAA sign in API call and response is failure then validate failure response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifyFailure {
                message isEqualTo "GQL_error"
                httpStatus isEqualTo 403
                system isEqualTo "SignInService"
            }
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting for EAA sign in API call and response is success and httpStatus={403} then validate failure response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse(
                        httpStatusCode = 403,
                        statusCode = "Failure",
                        statusMessage = "FailureResponse"
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifyFailure {
                code isEqualTo "Failure"
                message isEqualTo "User_FailureResponse"
                httpStatus isEqualTo 403
            }
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting for EAA sign in API call for force change password required and response is success then validate failure response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse(
                        isAuthenticatedUser = false,
                        isOneTimePasswordRequiredUser = false,
                        typeName = "ForcePasswordChangeResponse"
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifyFailure {
                message isEqualTo null
                code isEqualTo "force.change.password.without.hurdle"
            }
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting EAA sign in API call for oneTimePasswordRequired = {true} and response is success then validate success response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse(
                        isAuthenticatedUser = false,
                        isOneTimePasswordRequiredUser = true
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifySuccess {
                accessToken isEqualTo ""
                altCustomerId isEqualTo "alternateCustomerId"
                rewardsNumber isEqualTo ""
                expiresIn isEqualTo 0
                refreshToken isEqualTo ""
                emailAddress isEqualTo "test@marriott.com"
                sessionId isEqualTo "sessionId"
                mfaOptions?.size isEqualTo 3
                mfaOptions?.get(0) isEqualTo "option1"
                mfaOptions?.get(1) isEqualTo "option2"
                mfaOptions?.get(2) isEqualTo ""
                phoneNumbers?.size isEqualTo 1
                phoneNumbers?.get(0) isEqualTo "+1-6578954321"
                otpRequired isEqualTo true
            }
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting EAA sign in API call for oneTimePasswordRequired = {false} and response is success then validate success response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse(
                        isAuthenticatedUser = false,
                        isOneTimePasswordRequiredUser = false
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifySuccess {
                accessToken isEqualTo ""
                altCustomerId isEqualTo ""
                rewardsNumber isEqualTo ""
                expiresIn isEqualTo 0
                refreshToken isEqualTo ""
                emailAddress isEqualTo ""
                sessionId isEqualTo ""
                mfaOptions?.size isEqualTo 0
                phoneNumbers?.size isEqualTo 0
                otpRequired isEqualTo true
            }
        }
    }

    @Test
    fun `given username && password are not null or empty when requesting EAA sign in API call and response is success with error then validate failure response`() {
        //given
        val username = "Test123"
        val password = "Password1"
        coEvery { userGQLService.eaaSignInUser(any()) } returns Either.Success(
                mockkEAASignInResponse(hasError = true)
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.build(username, password)

            //then
            response.verifyFailure {
                message isEqualTo "Login Failed"
                httpStatus isEqualTo 403
            }
        }
    }

    @Test
    fun `given OTP challengeUser mock when requesting challengeUserEAASignIn API call and response is success then validate success response`() {
        //given
        every { authManager.customerIdOrEmpty } returns "customerId"
        coEvery { userGQLService.challengeUserEAASignIn(any()) } returns Either.Success(
                mockkChallengeUserEAASignInResponse()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.challengeUser(
                    sessionId = "68kldfjuFHHLtpowerpoPOi09",
                    customerId = "customerId",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9867452345",
                    mfaOptionType = MFAOptionType.OTP_EMAIL,
                    isResendOtp = false,
                    isElevatedToken = true
            )
            //then
            response.verifySuccess {
                sessionId isEqualTo "68kldfjuFHHLtpowerpoPOi09"
                statusCode isEqualTo "Success"
                statusMessage isEqualTo "ChallengeUserAdaptive Success"
            }
        }
    }

    @Test
    fun `given OTP challengeUser mock when requesting challengeUserEAASignIn API call and response is failure then validate failure response`() {
        //given
        every { authManager.customerIdOrEmpty } returns "customerId"
        coEvery { userGQLService.challengeUserEAASignIn(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.challengeUser(
                    sessionId = "68kldfjuFHHLtpowerpoPOi09",
                    customerId = "customerId",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9867452345",
                    mfaOptionType = MFAOptionType.OTP_EMAIL,
                    isResendOtp = false,
                    isElevatedToken = true
            )
            //then
            response.verifyFailure {
                message isEqualTo "GQL_error"
                httpStatus isEqualTo 403
                system isEqualTo "SignInService"
            }
        }
    }

    @Test
    fun `given signInUserAdaptive mockk data when requesting signInUserAdaptive API call and response is success then validate the success response`() {
        //given
        val otpValue = "123456"
        val sessionID = "989j9034903u40jdfl"
        coEvery { userGQLService.signInUserAdaptive(any()) } returns Either.Success(
                mockkSignInUserAdaptiveResponse()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserAdaptive(otpValue, sessionID)

            //then
            response.verifySuccess {
                accessToken isEqualTo "accessToken_48590jk90349093"
                altCustomerId isEqualTo "123457"
                rewardsNumber isEqualTo "123456"
                expiresIn isEqualTo 15
                refreshToken isEqualTo "refreshToken_983h983jd9u3"
                otpRequired isEqualTo false
                emailAddress isEqualTo ""
                sessionId isEqualTo ""
                mfaOptions?.size isEqualTo 0
                phoneNumbers?.size isEqualTo 0
            }
        }
    }

    @Test
    fun `given signInUserAdaptive mockk data when requesting signInUserAdaptive API call and response is success with emptyRefreshToken then validate the failure response with User message`() {
        //given
        val otpValue = "123456"
        val sessionID = "989j9034903u40jdfl"
        coEvery { userGQLService.signInUserAdaptive(any()) } returns Either.Success(
                mockkSignInUserAdaptiveResponse(
                        hasError = true,
                        hasRefreshToken = false
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserAdaptive(otpValue, sessionID)
            response.verifyFailure {
                message isEqualTo "User_StatusMessage"
                field isEqualTo "signin.useradaptive.user.otp.failure"
            }
        }
    }

    @Test
    fun `given signInUserAdaptive mockk data when requesting signInUserAdaptive API call and response is success with emptyRefreshToken then validate the failure response with Dev message`() {
        //given
        val otpValue = "123456"
        val sessionID = "989j9034903u40jdfl"
        coEvery { userGQLService.signInUserAdaptive(any()) } returns Either.Success(
                mockkSignInUserAdaptiveResponse(
                        hasError = true,
                        hasRefreshToken = false,
                        isUserMessage = false
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserAdaptive(otpValue, sessionID)

            //then
            response.verifyFailure {
                message isEqualTo "Dev_StatusMessage"
                field isEqualTo "signin.useradaptive.dev.otp.failure"
            }
        }
    }

    @Test
    fun `given signInUserAdaptive mockk data when requesting signInUserAdaptive API call and response is failure then validate the failure response`() {
        //given
        val otpValue = "123456"
        val sessionID = "989j9034903u40jdfl"
        coEvery { userGQLService.signInUserAdaptive(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserAdaptive(otpValue, sessionID)

            //then
            response.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given signInUserRefreshToken mockk data when requesting signInUserRefreshToken API call and response is success then validate the success response`() {
        //given
        every { authManager.customerId } returns "customerId"
        every { authManager.rewardsNumber } returns "rewardsNumber"
        coEvery { userGQLService.signInUserRefreshToken(any()) } returns Either.Success(
                mockkSignInUserRefreshTokenResponse()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserRefreshToken(
                    refreshToken = "refreshToken_903ejldjfl93rljkjdjflkdjf"
            )

            //then
            response.verifySuccess {
                accessToken isEqualTo "accessToken_9873jk93409OOJ90OUF"
                expiresIn isEqualTo 15
                refreshToken isEqualTo "refreshToken_903ejldjfl93rljkjdjflkdjf"
                altCustomerId isEqualTo "customerId"
                rewardsNumber isEqualTo "rewardsNumber"
                otpRequired isEqualTo false
            }
        }
    }

    @Test
    fun `given signInUserRefreshToken mockk data when requesting signInUserRefreshToken API call and response is success but refreshToken is null then validate the failure response`() {
        //given
        coEvery { userGQLService.signInUserRefreshToken(any()) } returns Either.Success(
                mockkSignInUserRefreshTokenResponse(
                        hasError = true,
                        hasRefreshToken = false
                )
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserRefreshToken(
                    refreshToken = "refreshToken_903ejldjfl93rljkjdjflkdjf"
            )

            //then
            response.verifyFailure {
                message isEqualTo "GQL_error"
                httpStatus isEqualTo 403
            }
        }
    }

    @Test
    fun `given signInUserRefreshToken mockk data when requesting signInUserRefreshToken API call and response is failure then validate the failure response`() {
        //given
        coEvery { userGQLService.signInUserRefreshToken(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserRefreshToken(
                    refreshToken = "refreshToken_903ejldjfl93rljkjdjflkdjf"
            )

            //then
            response.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given empty refreshToken when requesting signInUserRefreshToken API call then validate the failure response`() {
        //given
        val refreshToken = ""
        setupBuilder()

        runTest {
            //when
            val response = builder.signInUserRefreshToken(refreshToken)

            //then
            response.verifyError("RefreshToken is null")
        }
    }

    private fun mockkEAASignInResponse(
            httpStatusCode: Int = 200,
            statusCode: String = "Success",
            statusMessage: String = "SuccessResponse",
            typeName: String = "EAASignIn",
            hasError: Boolean = false,
            isAuthenticatedUser: Boolean = true,
            isOneTimePasswordRequiredUser: Boolean = false
    ): GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data> {
        val response = defaultData<AndroidEAASignInUserWithoutMFAQuery.Data>().copy(
                signInUser = defaultData<AndroidEAASignInUserWithoutMFAQuery.SignInUser>().copy(
                        __typename = typeName,
                        authenticatedUser = buildAuthenticatedUser(
                                isAuthenticatedUser,
                            httpStatusCode,
                            statusCode,
                            statusMessage
                        ),
                        oneTimePasswordRequiredUser = buildOneTimePasswordRequiredUser(
                                isOneTimePasswordRequiredUser
                        )
                )
        )
        return defaultData<GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>>().copy(
                hasError = hasError,
                error = if (hasError) listOf(buildApolloError()) else emptyList(),
                response = response
        )
    }

    private fun mockkChallengeUserEAASignInResponse(): GQLResponse<AndroidChallengeUserAdaptiveQuery.Data> {
        val response = defaultData<AndroidChallengeUserAdaptiveQuery.Data>().copy(
                challengeUserAdaptive = defaultData<AndroidChallengeUserAdaptiveQuery.ChallengeUserAdaptive>().copy(
                        sessionId = "68kldfjuFHHLtpowerpoPOi09",
                        statusCode = "Success",
                        statusMessage = "ChallengeUserAdaptive Success"
                )
        )
        return defaultData<GQLResponse<AndroidChallengeUserAdaptiveQuery.Data>>().copy(
                response = response
        )
    }

    private fun mockkSignInUserAdaptiveResponse(
            hasError: Boolean = false,
            hasRefreshToken: Boolean = true,
            isUserMessage: Boolean = true
    ): GQLResponse<AndroidSignInUserAdaptiveQuery.Data> {
        val response = defaultData<AndroidSignInUserAdaptiveQuery.Data>().copy(
                signInUserAdaptive = defaultData<AndroidSignInUserAdaptiveQuery.SignInUserAdaptive>().copy(
                        customerId = "123456",
                        alternateCustomerId = "123457",
                        accessToken = "accessToken_48590jk90349093",
                        idToken = "idToken_o93lk93853jlk903",
                        refreshToken = if (hasRefreshToken) "refreshToken_983h983jd9u3" else null,
                        tokenType = "Bearer",
                        scope = "scope",
                        expiresIn = 15,
                        status = listOf(
                                defaultData<AndroidSignInUserAdaptiveQuery.Status>().copy(
                                        __typename = "SignInUserAdaptive",
                                        responseStatus = defaultData<ResponseStatus>().copy(
                                                code = if (hasError) "Failure" else "Success",
                                                httpStatus = if (hasError) 403 else 200,
                                                messages = listOf(
                                                        defaultData<ResponseStatus.Message>().copy(
                                                                dev = if (isUserMessage.not()) {
                                                                    defaultData<ResponseStatus.Dev>().copy(
                                                                        __typename = "Dev",
                                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                                message = "Dev_StatusMessage",
                                                                                field = if (hasError) "signin.useradaptive.dev.otp.failure" else "signin.useradaptive.dev.otp.success"
                                                                        )
                                                                )
                                                                } else {
                                                                    null
                                                                },
                                                                user = if (isUserMessage) {
                                                                    defaultData<ResponseStatus.User>().copy(
                                                                        __typename = "User",
                                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                                message = "User_StatusMessage",
                                                                                field = if (hasError) "signin.useradaptive.user.otp.failure" else "signin.useradaptive.user.otp.success"
                                                                        )
                                                                )
                                                                } else {
                                                                    null
                                                                }
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        return defaultData<GQLResponse<AndroidSignInUserAdaptiveQuery.Data>>().copy(
                response = response,
                hasError = hasError,
                error = listOf(buildApolloError())
        )
    }

    private fun mockkSignInUserRefreshTokenResponse(
            hasError: Boolean = false,
            hasRefreshToken: Boolean = true
    ): GQLResponse<AndroidEAARefreshAccessTokenQuery.Data> {
        val response = defaultData<AndroidEAARefreshAccessTokenQuery.Data>().copy(
                refreshAccessToken = if (hasRefreshToken) {
                    defaultData<AndroidEAARefreshAccessTokenQuery.RefreshAccessToken>().copy(
                        accessToken = "accessToken_9873jk93409OOJ90OUF",
                        idToken = "idToken_903rj90349lje9034i90238093kd",
                        expiresIn = 15,
                        status = listOf(
                                defaultData<AndroidEAARefreshAccessTokenQuery.Status>().copy(
                                        __typename = "SignInUserRefreshToken",
                                        responseStatus = defaultData<ResponseStatus>().copy(
                                                code = if (hasError) "Failure" else "Success",
                                                httpStatus = if (hasError) 403 else 200,
                                                messages = listOf(
                                                        defaultData<ResponseStatus.Message>().copy(
                                                                dev = defaultData<ResponseStatus.Dev>().copy(
                                                                        __typename = "Dev",
                                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                                message = "Dev_StatusMessage",
                                                                                field = if (hasError) "signin.refresh.token.dev.otp.failure" else "signin.refresh.token.dev.otp.success"
                                                                        )
                                                                ),
                                                                user = defaultData<ResponseStatus.User>().copy(
                                                                        __typename = "User",
                                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                                message = "User_StatusMessage",
                                                                                field = if (hasError) "signin.refresh.token.user.otp.failure" else "signin.refresh.token.user.otp.success"
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
                } else {
                    null
                }
        )
        return defaultData<GQLResponse<AndroidEAARefreshAccessTokenQuery.Data>>().copy(
                response = response,
                hasError = hasError,
                error = listOf(buildApolloError())
        )
    }

    private fun buildAuthenticatedUser(
            isAuthenticatedUser: Boolean,
            httpStatusCode: Int = 200,
            statusCode: String = "Success",
            statusMessage: String = "SuccessResponse"
    ) = if (isAuthenticatedUser) {
        defaultData<AuthenticatedUser>().copy(
                customerId = "customerId",
                alternateCustomerId = "alternateCustomerId",
                accessToken = "accessToken", idToken = "idToken",
                refreshToken = "refreshToken", scope = "scope",
                tokenType = "tokenType", expiresIn = 90,
                status = listOf(
                        defaultData<AuthenticatedUser.Status>().copy(
                                __typename = "StatusCode",
                                responseStatus = defaultData<ResponseStatus>().copy(
                                        code = statusCode,
                                        httpStatus = httpStatusCode,
                                        messages = listOf(
                                                defaultData<ResponseStatus.Message>().copy(
                                                        dev = defaultData<ResponseStatus.Dev>().copy(
                                                                __typename = "Dev",
                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                        message = "Dev_$statusMessage"
                                                                )
                                                        ),
                                                        user = defaultData<ResponseStatus.User>().copy(
                                                                __typename = "User",
                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                        message = "User_$statusMessage"
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    } else {
        null
    }

    private fun buildOneTimePasswordRequiredUser(
            isOneTimePasswordRequiredUser: Boolean
    ) = if (isOneTimePasswordRequiredUser) {
        defaultData<OneTimePasswordRequiredUser>().copy(
                sessionId = "sessionId",
                emailAddress = "test@marriott.com",
                alternateCustomerId = "alternateCustomerId",
                mfaOptions = listOf("option1", "option2", null),
                phones = listOf(
                        defaultData<OneTimePasswordRequiredUser.Phone>().copy(
                                type = defaultData<OneTimePasswordRequiredUser.Type>().copy(
                                        code = "PH",
                                        description = "Phone",
                                        label = "Phone",
                                        enumCode = "PH"
                                ),
                                number = defaultData<OneTimePasswordRequiredUser.Number>().copy(
                                        number = "6578954321",
                                        national = "USA",
                                        display = "+1-6578954321",
                                        countryCode = "US",
                                        areaCityCode = "CA",
                                        extension = "extension",
                                        international = "international",
                                        original = "original"
                                )
                        )
                )
        )
    } else {
        null
    }

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "SignInService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", 403)),
            nonStandardFields = any()
    )
}
