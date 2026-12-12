package com.marriott.mrt.v10.core.repositories.assess_customer_risks

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAssessCustomerRisksQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerAuthMetadataQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGenerateAccountOneTimePasswordQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGenerateCustomerOneTimePasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterMobilePhoneMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateCustomerOneTimePasswordQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateOneTimePasswordAdaptiveMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseMessage
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAuthenticationMethod
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any

/**
 * Unit tests for GQLAssessCustomerRiskInfoBuilder.
 */
class GQLAssessCustomerRiskInfoBuilderTest :
    MarriottBaseBuilderTest<GQLAssessCustomerRiskInfoBuilder>() {

    private val userAPIService = mockk<UserGQLService>()

    override fun builderProvider() = GQLAssessCustomerRiskInfoBuilder(userAPIService)

    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils)
        mockkObject(DeviceUtils.Application)
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given assessCustomerRisks API request being called when response is success then validate success response`() {
        //given
        every { DeviceUtils.Application.getDeviceId() } returns "deviceId"
        coEvery { userAPIService.assessCustomerRisks(any()) } returns Either.Success(
                defaultData<GQLResponse<AndroidAssessCustomerRisksQuery.Data>>().copy(
                        response = defaultData<AndroidAssessCustomerRisksQuery.Data>().copy(
                                assessCustomerRisks = defaultData<AndroidAssessCustomerRisksQuery.AssessCustomerRisks>().copy(
                                        actionCode = defaultData<AndroidAssessCustomerRisksQuery.ActionCode>().copy(
                                                code = "actionCode",
                                                description = "actionDescription"
                                        ),
                                        assuranceLevel = defaultData<AndroidAssessCustomerRisksQuery.AssuranceLevel>().copy(
                                                code = "assuranceLevelCode",
                                                description = "assuranceLevelDescription"
                                        ),
                                        authenticationMethods = defaultDataList<AndroidAssessCustomerRisksQuery.AuthenticationMethod>(
                                                3
                                        ) { _, obj ->
                                            obj.copy(
                                                    code = "200",
                                                    description = "AuthenticationMethodDescription"
                                            )
                                        },
                                        id = "id",
                                        riskScore = 100,
                                        transactionId = "transactionId"
                                )
                        )
                )
        )
        setupBuilder()

        runTest {
            //when
            val assessCustomerRisksResponse = builder.build(customerId = "customerId")

            //then
            assessCustomerRisksResponse.verifySuccess {
                actionCode isEqualTo "actionCode"
                actionDescription isEqualTo "actionDescription"
                assuranceLevelCode isEqualTo "assuranceLevelCode"
                assuranceLevelDescription isEqualTo "assuranceLevelDescription"
                authenticationMethods.size.isGreaterThan(0) isEqualTo true
                authenticationMethods[0] isEqualTo "200"
                id isEqualTo "id"
                riskScore isEqualTo 100
                transactionId isEqualTo "transactionId"
            }
        }
    }

    @Test
    fun `given assessCustomerRisks API request being called when response is failure then validate failure response`() {
        //given
        every { DeviceUtils.Application.getDeviceId() } returns "deviceId"
        coEvery { userAPIService.assessCustomerRisks(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val assessCustomerRisksResponse = builder.build(customerId = "customerId")

            //then
            assessCustomerRisksResponse.verifyError("GQL_error")
        }
    }

    @Test
    fun `given assessCustomerRisks API request being called when response customerId is empty validate failure response`() {
        //given
        setupBuilder()

        runTest {
            //when
            val assessCustomerRisksResponse = builder.build(customerId = "")

            //then
            assessCustomerRisksResponse.verifyError("Customer Id is NULL or blank")
        }
    }

    @Test
    fun `given generateOneTimeCustomerOTP API request being called when response is success then validate success response`() {
        //given
        coEvery { userAPIService.generateCustomerOneTimePassword(any()) } returns Either.Success(
                mockkGenerateCustomerOneTimePasswordSuccessGQLData()
        )
        setupBuilder()

        runTest {
            //when
            val generateOneTimeCustomerOTPResponse = builder.generateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "transactionId",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    maskedValue = "maskedValue"
            )

            //then
            generateOneTimeCustomerOTPResponse.verifySuccess {
                this isEqualTo "SUCCESS"
            }
        }
    }

    @Test
    fun `given generateOneTimeCustomerOTP API request being called when response is success with hasError then validate failure response`() {
        //given
        coEvery { userAPIService.generateCustomerOneTimePassword(any()) } returns Either.Success(
                mockkGenerateCustomerOneTimePasswordSuccessGQLData(hasError = true)
        )
        setupBuilder()

        runTest {
            //when
            val generateOneTimeCustomerOTPResponse = builder.generateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "transactionId",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    maskedValue = "maskedValue"
            )

            //then
            generateOneTimeCustomerOTPResponse.verifyError(message = "API Failure")
        }
    }

    @Test
    fun `given generateOneTimeCustomerOTP API request being called when response is failure then validate failure response`() {
        //given
        coEvery { userAPIService.generateCustomerOneTimePassword(any()) } returns Either.Failure(
                reason = buildGQLError()
        )
        setupBuilder()

        runTest {
            //when
            val generateOneTimeCustomerOTPResponse = builder.generateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "transactionId",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    maskedValue = "maskedValue"
            )

            //then
            generateOneTimeCustomerOTPResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given generateOneTimeCustomerOTP API request being called when customerId is empty then validate failure response`() {
        //given
        setupBuilder()

        runTest {
            //when
            val generateOneTimeCustomerOTPResponse = builder.generateOneTimeCustomerOTP(
                    customerId = "",
                    transactionId = "transactionId",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    maskedValue = "maskedValue"
            )

            //then
            generateOneTimeCustomerOTPResponse.verifyError(
                    message = "Customer Id is NULL or blank"
            )
        }
    }

    @Test
    fun `given isMobileAuthEnabled API request being called when response is success then validate the success response`() {
        //given
        coEvery {
            userAPIService.checkCustomerAuthStatus(
                    memberNumber = "12345678"
            )
        } returns Either.Success(mockkCheckCustomerAuthStatusSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val customerAuthStatusResponse = builder.isMobileAuthEnabled("12345678")

            //then
            customerAuthStatusResponse.verifySuccess {
                isPhoneAuthEnabled isEqualTo true
                isAccountActivated isEqualTo true
            }
        }
    }

    @Test
    fun `given isMobileAuthEnabled API request being called when response is success with hasError then validate the failure response`() {
        //given
        coEvery {
            userAPIService.checkCustomerAuthStatus(
                    memberNumber = "12345678"
            )
        } returns Either.Success(mockkCheckCustomerAuthStatusSuccessGQLData(hasError = true))
        setupBuilder()

        runTest {
            //when
            val customerAuthStatusResponse = builder.isMobileAuthEnabled("12345678")

            //then
            customerAuthStatusResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given isMobileAuthEnabled API request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            userAPIService.checkCustomerAuthStatus(
                    memberNumber = "12345678"
            )
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val customerAuthStatusResponse = builder.isMobileAuthEnabled("12345678")

            //then
            customerAuthStatusResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given generateAccountOneTimePassword API request being called when response is success then validate the success response`() {
        //given
        coEvery {
            userAPIService.generateAccountOneTimePassword("18599998888", "test@marriott.com", false)
        } returns Either.Success(mockkGenerateOneTimePasswordForPhoneNumberEnrollmentGQLData())
        setupBuilder()

        runTest {
            //when
            val generateAccountOneTimePasswordResponse =
                    builder.generateOneTimePasswordForPhoneNumber(
                            "18599998888",
                        "test@marriott.com",
                            false
                    )

            //then
            generateAccountOneTimePasswordResponse.verifySuccess {
                this isEqualTo "123456"
            }
        }
    }

    @Test
    fun `given generateAccountOneTimePassword API request being called when response is success with hasError then validate the success response`() {
        //given
        coEvery {
            userAPIService.generateAccountOneTimePassword("18599998888", "test@marriott.com", false)
        } returns Either.Success(
                mockkGenerateOneTimePasswordForPhoneNumberEnrollmentGQLData(hasError = true)
        )
        setupBuilder()

        runTest {
            //when
            val generateAccountOneTimePasswordResponse =
                    builder.generateOneTimePasswordForPhoneNumber(
                            "18599998888",
                        "test@marriott.com",
                            false
                    )

            //then
            generateAccountOneTimePasswordResponse.verifyFailure {
                message isEqualTo "API Success"
                field isEqualTo "max.otp.attempts.exceeded"
                httpStatus isEqualTo 204
                code isEqualTo "SUCCESS"
            }
        }
    }

    @Test
    fun `given generateAccountOneTimePassword API request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            userAPIService.generateAccountOneTimePassword("18599998888", "test@marriott.com", false)
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val generateAccountOneTimePasswordResponse =
                    builder.generateOneTimePasswordForPhoneNumber(
                            "18599998888",
                        "test@marriott.com",
                            false
                    )

            //then
            generateAccountOneTimePasswordResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given registerMobilePhone API request being called when response is success then validate the success response`() {
        //given
        coEvery {
            userAPIService.registerMobilePhone("123456", "1234567890", "12345678", "12345678")
        } returns Either.Success(mockkRegisterMobilePhoneSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val registerMobilePhoneResponse = builder.registerMobilePhone(
                    "123456",
                "1234567890",
                "12345678",
                "12345678"
            )

            //then
            registerMobilePhoneResponse.verifySuccess {
                this isEqualTo true
            }
        }
    }

    @Test
    fun `given registerMobilePhone API request being called when response is success with hasError then validate the success response`() {
        //given
        coEvery {
            userAPIService.registerMobilePhone("123456", "1234567890", "12345678", "12345678")
        } returns Either.Success(mockkRegisterMobilePhoneSuccessGQLData(hasError = true))
        setupBuilder()

        runTest {
            //when
            val registerMobilePhoneResponse = builder.registerMobilePhone(
                    "123456",
                "1234567890",
                "12345678",
                "12345678"
            )

            //then
            registerMobilePhoneResponse.verifyFailure {
                message isEqualTo "API Success"
                field isEqualTo "register_mobile_phone.error"
                httpStatus isEqualTo 204
                code isEqualTo "SUCCESS"
            }
        }
    }

    @Test
    fun `given registerMobilePhone API request being called when response is failure then validate the failure response`() {
        //given
        coEvery {
            userAPIService.registerMobilePhone("123456", "1234567890", "12345678", "12345678")
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val registerMobilePhoneResponse = builder.registerMobilePhone(
                    "123456",
                "1234567890",
                "12345678",
                "12345678"
            )

            //then
            registerMobilePhoneResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given validateOneTimeCustomerOTP API request being called when response is success then validate the success response`() {
        //given
        coEvery {
            userAPIService.validateCustomerOtpAdaptive(any())
        } returns Either.Success(mockkValidateOneTimeCustomerOTPSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val validateOneTimeCustomerOTPResponse = builder.validateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "123456",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    password = "Password1",
                    register = true
            )

            //then
            validateOneTimeCustomerOTPResponse.verifySuccess {
                this isEqualTo "1234567890"
            }
        }
    }

    @Test
    fun `given validateOneTimeCustomerOTP API request being called when response is success and ID = {null} & isUser = {true} then validate the success response`() {
        //given
        coEvery { userAPIService.validateCustomerOtpAdaptive(any()) } returns Either.Success(
                mockkValidateOneTimeCustomerOTPSuccessGQLData(
                        isIdNull = true,
                        isUser = true
                )
        )
        setupBuilder()

        runTest {
            //when
            val validateOneTimeCustomerOTPResponse = builder.validateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "123456",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    password = "Password1",
                    register = true
            )

            //then
            validateOneTimeCustomerOTPResponse.verifyFailure {
                message isEqualTo "API Success User"
                field isEqualTo "otp.validate.error"
                code isEqualTo "SUCCESS"
                httpStatus isEqualTo 204
            }
        }
    }

    @Test
    fun `given validateOneTimeCustomerOTP API request being called when response is success and ID = {null} & isUser = {false} then validate the success response`() {
        //given
        coEvery { userAPIService.validateCustomerOtpAdaptive(any()) } returns Either.Success(
                mockkValidateOneTimeCustomerOTPSuccessGQLData(
                        isIdNull = true,
                        isUser = false
                )
        )
        setupBuilder()

        runTest {
            //when
            val validateOneTimeCustomerOTPResponse = builder.validateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "123456",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    password = "Password1",
                    register = true
            )

            //then
            validateOneTimeCustomerOTPResponse.verifyFailure {
                message isEqualTo "API Success Dev"
                field isEqualTo "otp.validate.error"
                code isEqualTo "SUCCESS"
                httpStatus isEqualTo 204
            }
        }
    }

    @Test
    fun `given validateOneTimeCustomerOTP API request being called when response is failure then validate failure response`() {
        //given
        coEvery { userAPIService.validateCustomerOtpAdaptive(any()) } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val validateOneTimeCustomerOTPResponse = builder.validateOneTimeCustomerOTP(
                    customerId = "customerId",
                    transactionId = "123456",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    password = "Password1",
                    register = true
            )

            //then
            validateOneTimeCustomerOTPResponse.verifyError(message = "GQL_error")
        }
    }

    @Test
    fun `given validateOneTimeCustomerOTP API request being called when customerId is empty then validate failure response`() {
        //given
        setupBuilder()

        runTest {
            //when
            val validateOneTimeCustomerOTPResponse = builder.validateOneTimeCustomerOTP(
                    customerId = "",
                    transactionId = "123456",
                    authenticationMethod = CustomerAuthenticationMethod.OOB_EMAIL,
                    password = "Password1",
                    register = true
            )

            //then
            validateOneTimeCustomerOTPResponse.verifyError(message = "Customer Id is NULL or blank")
        }
    }

    @Test
    fun `given validateCustomerOtpAdaptive API request being called when response is success then validate success response`() {
        //given
        coEvery {
            userAPIService.validateCustomerOneTimePasswordAdaptive(any())
        } returns Either.Success(mockkValidateCustomerOtpAdaptiveSuccessGQLData())
        setupBuilder()

        runTest {
            //when
            val validateCustomerOtpAdaptiveResponse = builder.validateCustomerOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = "123456"
            )

            //then
            validateCustomerOtpAdaptiveResponse.verifySuccess {
                accessToken isEqualTo "testAccessToken"
                idToken isEqualTo "testIdToken"
                refreshToken isEqualTo "testRefreshToken"
                tokenType isEqualTo "testTokenType"
                expiresIn isEqualTo 999999999
            }
        }
    }

    @Test
    fun `given validateCustomerOtpAdaptive API request being called when response is success and isUser = {true} then validate failure response`() {
        //given
        coEvery {
            userAPIService.validateCustomerOneTimePasswordAdaptive(any())
        } returns Either.Success(mockkValidateCustomerOtpAdaptiveSuccessGQLData(isResponseIsNull = true))
        setupBuilder()

        runTest {
            //when
            val validateCustomerOtpAdaptiveResponse = builder.validateCustomerOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = "123456"
            )

            //then
            validateCustomerOtpAdaptiveResponse.verifyFailure {
                message isEqualTo "API Success User"
                field isEqualTo "adaptive.otp.validate.error"
                code isEqualTo "SUCCESS"
                httpStatus isEqualTo 204
            }
        }
    }

    @Test
    fun `given validateCustomerOtpAdaptive API request being called when response is success and isUser = {false} then validate failure response`() {
        //given
        coEvery {
            userAPIService.validateCustomerOneTimePasswordAdaptive(any())
        } returns Either.Success(mockkValidateCustomerOtpAdaptiveSuccessGQLData(isUser = false, isResponseIsNull = true))
        setupBuilder()

        runTest {
            //when
            val validateCustomerOtpAdaptiveResponse = builder.validateCustomerOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = "123456"
            )

            //then
            validateCustomerOtpAdaptiveResponse.verifyFailure {
                message isEqualTo "API Success Dev"
                field isEqualTo "adaptive.otp.validate.error"
                code isEqualTo "SUCCESS"
                httpStatus isEqualTo 204
            }
        }
    }

    @Test
    fun `given validateCustomerOtpAdaptive API request being called when response is failure then validate failure response`() {
        //given
        coEvery {
            userAPIService.validateCustomerOneTimePasswordAdaptive(any())
        } returns Either.Failure(reason = buildGQLError())
        setupBuilder()

        runTest {
            //when
            val validateCustomerOtpAdaptiveResponse = builder.validateCustomerOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = "123456"
            )

            //then
            validateCustomerOtpAdaptiveResponse.verifyError(message = "GQL_error")
        }
    }

    private fun mockkGenerateCustomerOneTimePasswordSuccessGQLData(
            hasError: Boolean = false
    ): GQLResponse<AndroidGenerateCustomerOneTimePasswordMutation.Data> {
        val mutationData = defaultData<AndroidGenerateCustomerOneTimePasswordMutation.Data>().copy(
                generateCustomerOneTimePassword = defaultData<AndroidGenerateCustomerOneTimePasswordMutation.GenerateCustomerOneTimePassword>().copy(
                        status = if (hasError) {
                            defaultDataList<AndroidGenerateCustomerOneTimePasswordMutation.Status>(
                                    1
                            ) { _, obj ->
                                obj.copy(
                                        __typename = "AndroidGenerateCustomerOneTimePasswordMutation",
                                        responseStatus = defaultData<ResponseStatus>().copy(
                                                code = "Failure",
                                                httpStatus = 402,
                                                messages = defaultDataList<ResponseStatus.Message>(
                                                        1
                                                ) { _, obj1 ->
                                                    obj1.copy(
                                                            user = defaultData<ResponseStatus.User>().copy(
                                                                    __typename = "User",
                                                                    responseMessage = defaultData<ResponseMessage>().copy(
                                                                            message = "API Failure"
                                                                    )
                                                            )
                                                    )
                                                }
                                        )
                                )
                            }
                        } else {
                            defaultDataList<AndroidGenerateCustomerOneTimePasswordMutation.Status>(
                                    1
                            ) { _, obj ->
                                obj.copy(
                                        __typename = "AndroidGenerateCustomerOneTimePasswordMutation",
                                        responseStatus = defaultData<ResponseStatus>().copy(
                                                code = "SUCCESS",
                                                httpStatus = 204,
                                                messages = defaultDataList<ResponseStatus.Message>(
                                                        1
                                                ) { _, obj1 ->
                                                    obj1.copy(
                                                            user = defaultData<ResponseStatus.User>().copy(
                                                                    __typename = "User",
                                                                    responseMessage = defaultData<ResponseMessage>().copy(
                                                                            message = "API success"
                                                                    )
                                                            )
                                                    )
                                                }
                                        )
                                )
                            }
                        }
                )
        )
        return defaultData<GQLResponse<AndroidGenerateCustomerOneTimePasswordMutation.Data>>().copy(
                response = mutationData,
                hasError = hasError,
        )
    }

    private fun mockkCheckCustomerAuthStatusSuccessGQLData(
            hasError: Boolean = false
    ): GQLResponse<AndroidCustomerAuthMetadataQuery.Data> {
        val customerAuthStatusResponse = defaultData<AndroidCustomerAuthMetadataQuery.Data>().copy(
                customerAuthMetadata = defaultData<AndroidCustomerAuthMetadataQuery.CustomerAuthMetadata>().copy(
                        isAccountActivated = true,
                        isMobileAuthEnabled = true
                )
        )
        return defaultData<GQLResponse<AndroidCustomerAuthMetadataQuery.Data>>().copy(
                response = customerAuthStatusResponse,
                hasError = hasError,
                error = if (hasError) listOf(buildApolloError()) else emptyList()
        )
    }

    private fun mockkGenerateOneTimePasswordForPhoneNumberEnrollmentGQLData(
            hasError: Boolean = false
    ): GQLResponse<AndroidGenerateAccountOneTimePasswordQuery.Data> {
        val generateAccountOneTimePasswordResponse =
                AndroidGenerateAccountOneTimePasswordQuery.Data(
                        generateAccountOneTimePassword = AndroidGenerateAccountOneTimePasswordQuery.GenerateAccountOneTimePassword(
                                __typename = "AndroidGenerateAccountOneTimePasswordQuery",
                                onGenerateAccountOneTimePasswordSuccessResponse = AndroidGenerateAccountOneTimePasswordQuery.OnGenerateAccountOneTimePasswordSuccessResponse(
                                        emailAddress = "test@marriott.com",
                                        phoneNumber = "18599998888",
                                        transactionId = "123456"
                                ),
                                responseStatus = defaultData<ResponseStatus>().copy(
                                        code = "SUCCESS",
                                        httpStatus = 204,
                                        messages = defaultDataList<ResponseStatus.Message>(
                                                1
                                        ) { _, obj ->
                                            obj.copy(
                                                    user = defaultData<ResponseStatus.User>().copy(
                                                            __typename = "User",
                                                            responseMessage = defaultData<ResponseMessage>().copy(
                                                                    message = "API Success",
                                                                    field = "max.otp.attempts.exceeded"
                                                            )
                                                    )
                                            )
                                        }
                                )
                        )
                )
        return defaultData<GQLResponse<AndroidGenerateAccountOneTimePasswordQuery.Data>>().copy(
                response = generateAccountOneTimePasswordResponse,
                hasError = hasError,
                error = if (hasError) listOf(buildApolloError()) else emptyList()
        )
    }

    private fun mockkRegisterMobilePhoneSuccessGQLData(
            hasError: Boolean = false
    ): GQLResponse<AndroidRegisterMobilePhoneMutation.Data> {
        val registerMobilePhoneResponse = AndroidRegisterMobilePhoneMutation.Data(
                registerMobilePhone = AndroidRegisterMobilePhoneMutation.RegisterMobilePhone(
                        isPhoneUpdated = true,
                        rewardsNumber = "55576678",
                        status = defaultDataList<AndroidRegisterMobilePhoneMutation.Status>(
                                1
                        ) { _, obj ->
                            obj.copy(
                                    __typename = "AndroidRegisterMobilePhoneMutation",
                                    responseStatus = defaultData<ResponseStatus>().copy(
                                            code = "SUCCESS",
                                            httpStatus = 204,
                                            messages = defaultDataList<ResponseStatus.Message>(
                                                    1
                                            ) { _, obj1 ->
                                                obj1.copy(
                                                        user = defaultData<ResponseStatus.User>().copy(
                                                                __typename = "User",
                                                                responseMessage = defaultData<ResponseMessage>().copy(
                                                                        message = "API Success",
                                                                        field = "register_mobile_phone.error"
                                                                )
                                                        )
                                                )
                                            }
                                    )
                            )
                        }
                )
        )
        return defaultData<GQLResponse<AndroidRegisterMobilePhoneMutation.Data>>().copy(
                response = registerMobilePhoneResponse,
                hasError = hasError,
                error = if (hasError) listOf(buildApolloError()) else emptyList()
        )
    }

    private fun mockkValidateOneTimeCustomerOTPSuccessGQLData(
            isIdNull: Boolean = false,
            isUser: Boolean = true
    ): GQLResponse<AndroidValidateCustomerOneTimePasswordQuery.Data> {
        val validateOneTimeCustomerOTPResponse =
                defaultData<AndroidValidateCustomerOneTimePasswordQuery.Data>().copy(
                        validateCustomerOneTimePassword = defaultData<AndroidValidateCustomerOneTimePasswordQuery.ValidateCustomerOneTimePassword>().copy(
                                id = if (isIdNull.not()) "1234567890" else null,
                                status = defaultDataList<AndroidValidateCustomerOneTimePasswordQuery.Status>(
                                    1
                                ) { _, obj ->
                                    obj.copy(
                                            __typename = "AndroidValidateCustomerOneTimePasswordQuery",
                                            responseStatus = defaultData<ResponseStatus>().copy(
                                                    code = "SUCCESS",
                                                    httpStatus = 204,
                                                    messages = defaultDataList<ResponseStatus.Message>(
                                                            1
                                                    ) { _, obj1 ->
                                                        obj1.copy(
                                                                user = if (isUser) {
                                                                    defaultData<ResponseStatus.User>().copy(
                                                                            __typename = "User",
                                                                            responseMessage = defaultData<ResponseMessage>().copy(
                                                                                    message = "API Success User",
                                                                                    field = "otp.validate.error"
                                                                            )
                                                                    )
                                                                } else {
                                                                    null
                                                                },
                                                                dev = if (isUser.not()) {
                                                                    defaultData<ResponseStatus.Dev>().copy(
                                                                            __typename = "Dev",
                                                                            responseMessage = defaultData<ResponseMessage>().copy(
                                                                                    message = "API Success Dev",
                                                                                    field = "otp.validate.error"
                                                                            )
                                                                    )
                                                                } else {
                                                                    null
                                                                }
                                                        )
                                                    }
                                            )
                                    )
                                }
                        )
                )
        return defaultData<GQLResponse<AndroidValidateCustomerOneTimePasswordQuery.Data>>().copy(
                response = validateOneTimeCustomerOTPResponse
        )
    }

    private fun mockkValidateCustomerOtpAdaptiveSuccessGQLData(
            isUser: Boolean = true,
            isResponseIsNull: Boolean = false
    ): GQLResponse<AndroidValidateOneTimePasswordAdaptiveMutation.Data> {
        val validateCustomerOtpAdaptiveResponse = defaultData<AndroidValidateOneTimePasswordAdaptiveMutation.Data>().copy(
                validateOneTimePasswordAdaptive = defaultData<AndroidValidateOneTimePasswordAdaptiveMutation.ValidateOneTimePasswordAdaptive>().copy(
                        __typename = "AndroidValidateOneTimePasswordAdaptiveMutation",
                        onValidateOneTimePasswordAdaptiveSuccessResponse = if (isResponseIsNull.not()) {
                            defaultData<AndroidValidateOneTimePasswordAdaptiveMutation.OnValidateOneTimePasswordAdaptiveSuccessResponse>().copy(
                                    accessToken = "testAccessToken",
                                    idToken = "testIdToken",
                                    refreshToken = "testRefreshToken",
                                    scope = "testScope",
                                    tokenType = "testTokenType",
                                    expiresIn = 999999999
                            )
                        } else {
                            null
                        },
                        responseStatus = defaultData<ResponseStatus>().copy(
                                code = "SUCCESS",
                                httpStatus = 204,
                                messages = defaultDataList<ResponseStatus.Message>(
                                        1
                                ) { _, obj1 ->
                                    obj1.copy(
                                            user = if (isUser) {
                                                defaultData<ResponseStatus.User>().copy(
                                                        __typename = "User",
                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                message = "API Success User",
                                                                field = "adaptive.otp.validate.error"
                                                        )
                                                )
                                            } else {
                                                null
                                            },
                                            dev = if (isUser.not()) {
                                                defaultData<ResponseStatus.Dev>().copy(
                                                        __typename = "Dev",
                                                        responseMessage = defaultData<ResponseMessage>().copy(
                                                                message = "API Success Dev",
                                                                field = "adaptive.otp.validate.error"
                                                        )
                                                )
                                            } else {
                                                null
                                            }
                                    )
                                }
                        )
                )
        )
        return defaultData<GQLResponse<AndroidValidateOneTimePasswordAdaptiveMutation.Data>>().copy(
                response = validateCustomerOtpAdaptiveResponse
        )
    }

    private fun buildGQLError() = GQLError(
            errors = listOf(buildApolloError()),
            operationName = "MemberNumberService"
    )

    private fun buildApolloError() = ApolloError(
            message = "GQL_error",
            locations = any(),
            path = any(),
            extensions = mapOf(Pair("httpStatus", "403")),
            nonStandardFields = any()
    )

}
