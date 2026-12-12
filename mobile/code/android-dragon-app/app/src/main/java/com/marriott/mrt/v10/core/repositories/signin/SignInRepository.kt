package com.marriott.mrt.v10.core.repositories.signin

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_REFRESH_AUTHENTICATION_TOKEN
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_REFRESH_AUTHENTICATION_TOKEN
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SignInRepository @Inject constructor(
        private val signInBuilder: SignInBuilder,
        private val authManager: AuthManager
) {

    /**
     * Function used to Sign In user when EAA flag is true
     * @param userName - username of user
     * @param password - password associated
     * @return - Loading state of EAASignInModel
     */
    suspend fun signInUserViaEAA(userName: String, password: String): LoadingState<EAASignInModel> {
        return signInBuilder.build(userName, password).mapToLoadingState()
    }

    /**
     * This is used for all other cases other than MFA.
     * @param it - SignInModel
     */
    private fun save(it: EAASignInModel) {
        authManager.apply {
            setAccessToken(it.accessToken)
            setExpiresIn(it.expiresIn)
            setRefreshToken(it.refreshToken)
            setRewardsNumber(it.rewardsNumber)
        }
        // customerID is observed to determine sign-in status, so set it last so that all other
        // values like accessToken will be available
        authManager.setCustomerId(it.altCustomerId)
    }

    /**
     * This method should only be used by [com.marriott.mrt.v10.core.networking.graphql_services.DSAPRefreshAuthenticator]
     * to fetch the new access token by using "refresh token".
     */
    suspend fun signInWithRefreshToken(): LoadingState<Unit> {
        CrashReporter.startTransaction(TRANSACTION_REFRESH_AUTHENTICATION_TOKEN)
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION_REFRESH_AUTHENTICATION_TOKEN,
                PROPERTY_TIMER_REFRESH_AUTHENTICATION_TOKEN
        )
        val response = signInBuilder.signInUserRefreshToken(authManager.refreshToken)
        CrashReporter.leaveBreadCrumb(
                currentClass = SignInRepository::class.java,
                methodName = "signInWithRefreshToken",
                details = "EAA Refresh Complete - isSuccess = ${response is Either.Success}"
        )
        return when (response) {
            is Either.Success -> {
                save(response.value)
                CrashReporter.endTransactionTimerProperty(
                        TRANSACTION_REFRESH_AUTHENTICATION_TOKEN,
                        PROPERTY_TIMER_REFRESH_AUTHENTICATION_TOKEN
                )
                CrashReporter.endTransaction(TRANSACTION_REFRESH_AUTHENTICATION_TOKEN)
                LoadingState.Success(Unit)
            }

            is Either.Failure -> {
                CrashReporter.endTransactionTimerProperty(
                        TRANSACTION_REFRESH_AUTHENTICATION_TOKEN,
                        PROPERTY_TIMER_REFRESH_AUTHENTICATION_TOKEN
                )
                CrashReporter.failTransaction(TRANSACTION_REFRESH_AUTHENTICATION_TOKEN)
                LoadingState.Error(error = response.reason)
            }
        }
    }

    /**
     * Function that interacts with builder to generate one time password
     * @param sessionId - sessionId received by API
     * @param emailAddress - emailAddress of user
     * @param phoneNumber - phoneNumber used while registering
     * @param mfaOptionType - selected authentication type email or sms
     * @return ChallengeUserSignInModel or error
     */
    suspend fun signInOTPChallenge(
            sessionId: String,
            emailAddress: String,
            phoneNumber: String,
            mfaOptionType: String,
            isResendOtp: Boolean,
            isElevatedToken: Boolean
    ) =
            signInBuilder.challengeUser(
                    sessionId = sessionId,
                    customerId = authManager.customerId ?: authManager.tempCustomerId.orEmpty(),
                    emailAddress = emailAddress,
                    phoneNumber = phoneNumber,
                    mfaOptionType = mfaOptionType,
                    isResendOtp = isResendOtp,
                    isElevatedToken = isElevatedToken
            ).mapToLoadingState()

    /**
     * Function that interacts with builder to sign in user via EAA flow
     * @param sessionId - sessionId received by API
     * @param otpValue - otpValue entered by user
     * @return EAASignInModel or error
     */
    suspend fun signInUserEAAWithOTP(otpValue: String, sessionId: String) =
            signInBuilder.signInUserAdaptive(otpValue, sessionId).mapToLoadingState()

    suspend fun invalidateRefreshToken() = authManager.refreshToken?.let {
        signInBuilder.invalidateRefreshToken(
                it,
        )
    }
}
