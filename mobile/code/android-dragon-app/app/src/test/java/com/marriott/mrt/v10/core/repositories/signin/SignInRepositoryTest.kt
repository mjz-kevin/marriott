package com.marriott.mrt.v10.core.repositories.signin

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.signIn.ChallengeUserSignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SignInRepositoryTest : MarriottBaseTest() {
    private val signInBuilder: SignInBuilder = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    private fun setupRepository() = SignInRepository(
            signInBuilder = signInBuilder,
            authManager = authManager
    )

    @Test
    fun `given username & password are not empty when signInUserViaEAA builder function is invoked and response is success then validate success model state returns from builder`() {
        //given
        val username = "test@marriott.com"
        val password = "Password1"
        val repository = setupRepository()
        coEvery { signInBuilder.build(username, password) } returns Either.Success(
                defaultData<EAASignInModel>().copy(
                        accessToken = "accessToken_8734kd89ieu9ru3903",
                        altCustomerId = "altCustomerId_1234565",
                        rewardsNumber = "customerId",
                        expiresIn = 30,
                        refreshToken = "refreshToken_9038jf093498304",
                        emailAddress = "test@marriott.com",
                        phoneNumbers = emptyList(),
                        sessionId = "sessionId_89374j98439843098",
                        mfaOptions = emptyList(),
                        otpRequired = false
                )
        )

        runTest {
            //when
            val loadingState = repository.signInUserViaEAA(username, password)

            //then
            loadingState.verifySuccess {
                it?.let { eaaSignInModel ->
                    with(eaaSignInModel) {
                        accessToken isEqualTo "accessToken_8734kd89ieu9ru3903"
                        altCustomerId isEqualTo "altCustomerId_1234565"
                        rewardsNumber isEqualTo "customerId"
                        expiresIn isEqualTo 30
                        refreshToken isEqualTo "refreshToken_9038jf093498304"
                        emailAddress isEqualTo "test@marriott.com"
                        phoneNumbers?.size isEqualTo 0
                        sessionId isEqualTo "sessionId_89374j98439843098"
                        mfaOptions?.size isEqualTo 0
                        otpRequired isEqualTo false
                    }
                }
            }
        }
    }

    @Test
    fun `given sign in user refresh token when signInUserRefreshToken builder function is invoked and response is success then validate success model state returns from builder`() {
        //given
        every { authManager.refreshToken } returns "refreshToken_093jf93u4903890"
        coEvery {
            signInBuilder.signInUserRefreshToken(
                    "refreshToken_093jf93u4903890"
            )
        } returns Either.Success(
                defaultData<EAASignInModel>().copy(
                        accessToken = "accessToken_8734kd89ieu9ru3903",
                        altCustomerId = "altCustomerId_1234565",
                        rewardsNumber = "customerId",
                        expiresIn = 30,
                        refreshToken = "refreshToken_093jf93u4903890",
                        emailAddress = "test@marriott.com",
                        phoneNumbers = emptyList(),
                        sessionId = "sessionId_89374j98439843098",
                        mfaOptions = emptyList(),
                        otpRequired = false
                )
        )
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInWithRefreshToken()

            //then
            loadingState.verifySuccess {
                it isEqualTo Unit
            }
        }
    }

    @Test
    fun `given sign in user refresh token when signInUserRefreshToken builder function is invoked and response is failure then validate error model state returns from builder`() {
        //given
        every { authManager.refreshToken } returns "refreshToken_093jf93u4903890"
        coEvery {
            signInBuilder.signInUserRefreshToken(
                    "refreshToken_093jf93u4903890"
            )
        } returns Either.Failure(
                reason = ApiError(message = "Sorry!! having trouble to refresh the token")
        )
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInWithRefreshToken()

            //then
            loadingState.isError isEqualTo true
            loadingState.getApiError()?.message isEqualTo "Sorry!! having trouble to refresh the token"
        }
    }

    @Test
    fun `given not null customerID & OTP challengeUser mockk data when challengeUser builder function in invoked and response is success then validate success model state returns from builder`() {
        //given
        every { authManager.customerId } returns "customerId"
        coEvery {
            signInBuilder.challengeUser(
                    sessionId = "sessionId_90384ijdf983u390",
                    customerId = "customerId",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )
        } returns Either.Success(
                defaultData<ChallengeUserSignInModel>().copy(
                        sessionId = "sessionId_90384ijdf983u390",
                        statusCode = "SuccessCode_200",
                        statusMessage = "SuccessStatusMessage"
                )
        )
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInOTPChallenge(
                    sessionId = "sessionId_90384ijdf983u390",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )

            //then
            loadingState.verifySuccess {
                it?.let { challengeUserSignInModel ->
                    challengeUserSignInModel.sessionId isEqualTo "sessionId_90384ijdf983u390"
                    challengeUserSignInModel.statusCode isEqualTo "SuccessCode_200"
                    challengeUserSignInModel.statusMessage isEqualTo "SuccessStatusMessage"
                }
            }
        }
    }

    @Test
    fun `given null customerID & OTP challengeUser mockk data when challengeUser builder function in invoked and response is success then validate success model state returns from builder`() {
        //given
        every { authManager.customerId } returns null
        every { authManager.tempCustomerId } returns "tempCustomerId"
        coEvery {
            signInBuilder.challengeUser(
                    sessionId = "sessionId_90384ijdf983u390",
                    customerId = "tempCustomerId",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )
        } returns Either.Success(
                defaultData<ChallengeUserSignInModel>().copy(
                        sessionId = "sessionId_90384ijdf983u390",
                        statusCode = "SuccessCode_200",
                        statusMessage = "SuccessStatusMessage"
                )
        )
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInOTPChallenge(
                    sessionId = "sessionId_90384ijdf983u390",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )

            //then
            loadingState.verifySuccess {
                it?.let { challengeUserSignInModel ->
                    challengeUserSignInModel.sessionId isEqualTo "sessionId_90384ijdf983u390"
                    challengeUserSignInModel.statusCode isEqualTo "SuccessCode_200"
                    challengeUserSignInModel.statusMessage isEqualTo "SuccessStatusMessage"
                }
            }
        }
    }

    @Test
    fun `given not null customerID & OTP challengeUser mockk data when challengeUser builder function in invoked and response is failure then validate error model state returns from builder`() {
        //given
        every { authManager.customerId } returns "customerId"
        coEvery {
            signInBuilder.challengeUser(
                    sessionId = "sessionId_90384ijdf983u390",
                    customerId = "customerId",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )
        } returns Either.Failure(ApiError(message = "Oops!! having trouble to send OTP"))
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInOTPChallenge(
                    sessionId = "sessionId_90384ijdf983u390",
                    emailAddress = "test@marriott.com",
                    phoneNumber = "+1-9693763456",
                    mfaOptionType = "OTP_EMAIL",
                    isResendOtp = true,
                    isElevatedToken = true
            )

            //then
            loadingState.isError isEqualTo true
            loadingState.getApiError()?.message isEqualTo "Oops!! having trouble to send OTP"
        }
    }

    @Test
    fun `given signInUserAdaptive EAA OTP mock data when signInUserAdaptive builder function is invoked and response is success then validate success model state returns from builder`() {
        //given
        coEvery {
            signInBuilder.signInUserAdaptive(
                otpValue = "123456",
                sessionId = "sessionId_89374j98439843098"
        )
        } returns Either.Success(
                defaultData<EAASignInModel>().copy(
                        accessToken = "accessToken_8734kd89ieu9ru3903",
                        altCustomerId = "altCustomerId_1234565",
                        rewardsNumber = "customerId",
                        expiresIn = 30,
                        refreshToken = "refreshToken_093jf93u4903890",
                        emailAddress = "test@marriott.com",
                        phoneNumbers = emptyList(),
                        sessionId = "sessionId_89374j98439843098",
                        mfaOptions = emptyList(),
                        otpRequired = false
                )
        )
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInUserEAAWithOTP(
                    otpValue = "123456",
                    sessionId = "sessionId_89374j98439843098"
            )

            //then
            loadingState.verifySuccess {
                it?.let { eaaSignInModel ->
                    eaaSignInModel.accessToken isEqualTo "accessToken_8734kd89ieu9ru3903"
                    eaaSignInModel.altCustomerId isEqualTo "altCustomerId_1234565"
                    eaaSignInModel.rewardsNumber isEqualTo "customerId"
                    eaaSignInModel.expiresIn isEqualTo 30
                    eaaSignInModel.refreshToken isEqualTo "refreshToken_093jf93u4903890"
                    eaaSignInModel.emailAddress isEqualTo "test@marriott.com"
                    eaaSignInModel.phoneNumbers?.size isEqualTo 0
                    eaaSignInModel.sessionId isEqualTo "sessionId_89374j98439843098"
                    eaaSignInModel.mfaOptions?.size isEqualTo 0
                    eaaSignInModel.otpRequired isEqualTo false
                }
            }
        }
    }

    @Test
    fun `given signInUserAdaptive EAA OTP mock data when signInUserAdaptive builder function is invoked and response is failure then validate error model state returns from builder`() {
        //given
        coEvery {
            signInBuilder.signInUserAdaptive(
                otpValue = "123456",
                sessionId = "sessionId_89374j98439843098"
        )
        } returns Either.Failure(reason = ApiError(message = "Oops!! having trouble to send OTP"))
        val repository = setupRepository()

        runTest {
            //when
            val loadingState = repository.signInUserEAAWithOTP(
                    otpValue = "123456",
                    sessionId = "sessionId_89374j98439843098"
            )

            //then
            loadingState.isError isEqualTo true
            loadingState.getApiError()?.message isEqualTo "Oops!! having trouble to send OTP"
        }
    }
}
