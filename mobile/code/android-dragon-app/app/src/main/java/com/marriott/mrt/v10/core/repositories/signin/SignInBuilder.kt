package com.marriott.mrt.v10.core.repositories.signin

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChallengeUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAASignInUserWithoutMFAQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSignInUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AuthenticatedUser
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.OneTimePasswordRequiredUser
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ChallengeUserAdaptiveInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.MfaOptionType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RefreshAccessTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SignInUserAdaptiveInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SignInUserInput
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.getHttpStatusCode
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants.APIErrorReasonConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.signIn.ChallengeUserSignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.MFAOptionType
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder class for all GQL operations related to login
 * @property userGQLService - GQL service which calls mutation or query
 */
class SignInBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
        private val authManager: AuthManager
) {

    companion object {
        const val REDIRECT_URI = "https://www.marriott.com"
        const val SCOPE =
                "READ_CONSUMERS WRITE_CONSUMERS READ_LOCATIONS WRITE_TRIPS READ_TRIPS READ_STAYS WRITE_STAYS admin:READ_OTP admin:WRITE_OTP admin:AUTHENTICATE_PHONE MANAGE_ACCT_AUTH_E INVOKE_GRAPH_QRY_B"
        const val STATE = "currently unused by Android client"
        const val RESPONSE_TYPE = "code"
        const val GRANT_TYPE = "authorization_code"
        const val GRANT_TYPE_REFRESH = "refresh_token"
        const val FORCE_PASSWORD_CHANGE_RESPONSE = "ForcePasswordChangeResponse"
        private const val CLIENT_ID = "cn_marriott_android"
    }

    /**
     * Builder function that is called from Sign in ViewModel
     * @param userName - username of user ex: email, rewardsNumber
     * @param password - password associated with that account
     * @return - SignInModel or API error containing necessary data
     */
    suspend fun build(userName: String?, password: String?): Either<EAASignInModel, ApiError> =
            withContext(Dispatchers.IO) {
                if (userName.isNullOrEmpty() || password.isNullOrEmpty()) {
                    Either.Failure(ApiError("Username or password is null"))
                } else {
                    val signInUserInput = SignInUserInput(
                            clientId = Optional.present(CLIENT_ID),
                            redirectUri = Optional.present(REDIRECT_URI),
                            responseType = RESPONSE_TYPE,
                            scope = SCOPE,
                            grantType = GRANT_TYPE,
                            state = STATE,
                            userName = userName,
                            password = password,
                            deviceInformation = DeviceUtils.Application.getGeneratedDeviceId()
                    )
                    when (val response = userGQLService.eaaSignInUser(signInUserInput)) {
                        is Either.Success -> {
                            processEAAResponse(response.value)
                        }

                        is Either.Failure -> {
                            Either.Failure(response.reason.toApiError())
                        }
                    }
                }
            }

    private fun processEAAResponse(
            response: GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>
    ) = when {
        // Check if user is authenticated successfully
        response.isAuthenticatedUserPresent() -> {
            val responseStatus = response.getResponseStatus()
            if (responseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK) {
                Either.Success(
                        mapToSignInModel(response.response?.signInUser?.authenticatedUser)
                )
            } else {
                Either.Failure(
                        ApiError(
                                code = responseStatus?.code,
                                message = responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message,
                                httpStatus = responseStatus?.httpStatus
                        )
                )
            }
        }
        //Check if force change password required
        response.isForceChangePasswordRequired() -> {
            Either.Failure(
                    ApiError(
                            message = null,
                            code = APIErrorReasonConstants.REASON_FORCE_CHANGE_PASSWORD_WITHOUT_HURDLE
                    )
            )
        }
        // Send for OTP
        !response.hasError -> {
            Either.Success(
                    mapToOtpRequiredSignInModel(
                            response.response?.signInUser?.oneTimePasswordRequiredUser
                    )
            )
        }
        // All other failures
        else -> {
            Either.Failure(
                    ApiError(
                            message = "Login Failed",
                            httpStatus = response.error?.firstOrNull()?.getHttpStatusCode()
                    )
            )
        }
    }

    private fun GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>.isAuthenticatedUserPresent() =
            !this.hasError && this.response?.signInUser?.authenticatedUser != null

    private fun GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>.isForceChangePasswordRequired() =
            !this.hasError && this.response?.signInUser?.__typename == FORCE_PASSWORD_CHANGE_RESPONSE

    private fun GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>.getResponseStatus(): ResponseStatus? {
        return this.response?.signInUser?.authenticatedUser?.status?.firstOrNull()?.responseStatus
    }

    /**
     * Builder function that interacts with GQL API to generate one time password
     * If otpRequired field in sign in response is true then user is presented with OTP options screen
     * when user selects any of the otp options example email or sms and then taps on submit this function
     * sends one time password to the selected email or sms
     * @param sessionId session identifier from ForgeRock for elevated token
     * @param customerId tempCustomerId that is saved in authManager
     * @param emailAddress emailAddress used to register
     * @param phoneNumber phoneNumber used to register
     * @param mfaOptionType OTP Option type chosen by user email or sms
     * @param isElevatedToken to generate elevate token when true
     * @return ChallengeUserSignInModel or APIError
     */
    suspend fun challengeUser(
            sessionId: String,
            customerId: String,
            emailAddress: String,
            phoneNumber: String,
            mfaOptionType: String,
            isResendOtp: Boolean,
            isElevatedToken: Boolean
    ): Either<ChallengeUserSignInModel, ApiError> {
        val challengeUserAdaptiveInput = ChallengeUserAdaptiveInput(
                sessionId = sessionId,
                alternateCustomerId = customerId,
                locale = "${LocaleUtils.getDeviceLanguage()}-${LocaleUtils.getCurrentLocaleCountry()}",
                isResendOtp = isResendOtp,
                emailAddress = Optional.presentIfNotNull(emailAddress),
                phoneNumber = Optional.presentIfNotNull(phoneNumber),
                mfaOption = getMFAOptionType(mfaOptionType),
                isElevateToken = Optional.presentIfNotNull(isElevatedToken)
        )
        return when (
            val response =
                userGQLService.challengeUserEAASignIn(challengeUserAdaptiveInput)
        ) {
            is Either.Success -> Either.Success(
                    mapToChallengeUserSignInModel(response.value.response)
            )

            is Either.Failure -> Either.Failure(response.reason.toApiError())
        }
    }

    /**
     * Builder function that interacts with GQL to sign in user using EAA flow
     * When user enters the received one time password via email or sms and taps on verify
     * This function uses the entered value and tries to login the user
     * @param otpValue - otpValue received via email or sms
     * @param sessionId - sessionId received by API
     * @return - EAASignInModel or APIError
     */
    suspend fun signInUserAdaptive(
            otpValue: String,
            sessionId: String
    ): Either<EAASignInModel, ApiError> {
        val signInUserAdaptiveInput = SignInUserAdaptiveInput(
                sessionId = sessionId,
                otpValue = otpValue,
                redirectUri = REDIRECT_URI.toOptional(),
                responseType = RESPONSE_TYPE,
                scope = SCOPE,
                state = STATE,
                grantType = GRANT_TYPE
        )
        return when (val data = userGQLService.signInUserAdaptive(signInUserAdaptiveInput)) {
            is Either.Success -> {
                if (!data.value.hasError && !data.value.response?.signInUserAdaptive?.refreshToken.isNullOrEmpty()) {
                    Either.Success(mapToEAASignInModel(data.value.response?.signInUserAdaptive))
                } else {
                    val messageBody = data.value.response?.signInUserAdaptive?.status?.firstOrNull()
                            ?.responseStatus?.messages?.firstOrNull()
                    Either.Failure(
                            ApiError(
                                    message = messageBody?.user?.responseMessage?.message
                                            ?: messageBody?.dev?.responseMessage?.message,
                                    field = messageBody?.user?.responseMessage?.field
                                            ?: messageBody?.dev?.responseMessage?.field
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    /**
     * Builder function that interacts with GQL to attempt to refresh the user's access token using
     * their existing refresh token. This is part of the EAA/ForgeRock sign in.
     */
    suspend fun signInUserRefreshToken(refreshToken: String?): Either<EAASignInModel, ApiError> {
        if (refreshToken.isNullOrEmpty()) {
            return Either.Failure(ApiError("RefreshToken is null"))
        } else {
            val refreshAccessTokenInput = RefreshAccessTokenInput(
                    refreshToken = refreshToken,
                    grantType = GRANT_TYPE_REFRESH,
                    redirectUri = REDIRECT_URI
            )

            return when (
                val data =
                        userGQLService.signInUserRefreshToken(refreshAccessTokenInput)
            ) {
                is Either.Success -> {
                    if (data.value.hasError || data.value.response?.refreshAccessToken?.accessToken.isNullOrEmpty()) {
                        CrashReporter.leaveBreadCrumb(
                                currentClass = SignInBuilder::class.java,
                                methodName = "signInUserRefreshToken",
                                details = "EAA Refresh API Success - with errors"
                        )

                        Either.Failure(
                                reason = ApiError(
                                        message = data.value.error?.firstOrNull()?.message,
                                        httpStatus = data.value.error?.firstOrNull()
                                                ?.getHttpStatusCode()
                                )
                        )
                    } else {
                        CrashReporter.leaveBreadCrumb(
                                currentClass = SignInBuilder::class.java,
                                methodName = "signInUserRefreshToken",
                                details = "EAA Refresh API Success - no errors"
                        )

                        Either.Success(
                                EAASignInModel(
                                        accessToken = data.value.response?.refreshAccessToken?.accessToken.orEmpty(),
                                        expiresIn = data.value.response?.refreshAccessToken?.expiresIn.getOrDefault(
                                                0
                                        ),
                                        refreshToken = refreshToken,
                                        altCustomerId = authManager.customerId.orEmpty(),
                                        rewardsNumber = authManager.rewardsNumber.orEmpty(),
                                        otpRequired = false
                                )
                        )
                    }
                }

                is Either.Failure -> {
                    CrashReporter.leaveBreadCrumb(
                            currentClass = SignInBuilder::class.java,
                            methodName = "signInUserRefreshToken",
                            details = "EAA Refresh API Failure"
                    )

                    Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
                }
            }
        }
    }

    /**
     * Invalidates the token.
     *
     * @param refreshToken the refresh token
     */
    suspend fun invalidateRefreshToken(
            refreshToken: String
    ): Either<Unit, Unit> = withContext(Dispatchers.IO) {
        when (userGQLService.invalidateToken(refreshToken)) {
            is Either.Success -> {
                Either.Success(Unit)
            }
            is Either.Failure -> {
                Either.Failure(Unit)
            }
        }
    }

    private fun mapToSignInModel(responseData: AuthenticatedUser?): EAASignInModel =
            EAASignInModel(
                    accessToken = responseData?.accessToken.orEmpty(),
                    altCustomerId = responseData?.alternateCustomerId.orEmpty(),
                    rewardsNumber = responseData?.customerId.orEmpty(),
                    expiresIn = responseData?.expiresIn.getOrDefault(0),
                    refreshToken = responseData?.refreshToken.orEmpty(),
                    emailAddress = "",
                    phoneNumbers = emptyList(),
                    sessionId = "",
                    mfaOptions = emptyList(),
                    otpRequired = false
            )

    private fun mapToOtpRequiredSignInModel(
            responseData: OneTimePasswordRequiredUser?
    ): EAASignInModel =
            EAASignInModel(
                    accessToken = "",
                    altCustomerId = responseData?.alternateCustomerId.orEmpty(),
                    rewardsNumber = "",
                    expiresIn = 0,
                    refreshToken = "",
                    emailAddress = responseData?.emailAddress ?: "",
                    sessionId = responseData?.sessionId.orEmpty(),
                    mfaOptions = responseData?.mfaOptions?.map { option -> option ?: "" }
                            ?: emptyList(),
                    phoneNumbers = responseData?.phones?.map {
                        it?.number?.display.getOrDefault()
                    } ?: emptyList(),
                    otpRequired = true
            )

    private fun mapToEAASignInModel(
            responseData: AndroidSignInUserAdaptiveQuery.SignInUserAdaptive?
    ): EAASignInModel =
            EAASignInModel(
                    accessToken = responseData?.accessToken.orEmpty(),
                    altCustomerId = responseData?.alternateCustomerId.orEmpty(),
                    rewardsNumber = responseData?.customerId.orEmpty(),
                    expiresIn = responseData?.expiresIn.getOrDefault(0),
                    refreshToken = responseData?.refreshToken.orEmpty(),
                    otpRequired = false,
                    emailAddress = "",
                    sessionId = "",
                    mfaOptions = emptyList(),
                    phoneNumbers = emptyList()
            )

    private fun mapToChallengeUserSignInModel(
            responseData: AndroidChallengeUserAdaptiveQuery.Data?
    ): ChallengeUserSignInModel {
        return ChallengeUserSignInModel(
                sessionId = responseData?.challengeUserAdaptive?.sessionId,
                statusCode = responseData?.challengeUserAdaptive?.statusCode,
                statusMessage = responseData?.challengeUserAdaptive?.statusMessage
        )
    }

    private fun getMFAOptionType(optionType: String): MfaOptionType {
        return when (optionType) {
            MFAOptionType.OTP_EMAIL -> MfaOptionType.OTP_EMAIL
            MFAOptionType.OOB_SMS -> MfaOptionType.OOB_SMS
            else -> MfaOptionType.UNKNOWN__
        }
    }

}
