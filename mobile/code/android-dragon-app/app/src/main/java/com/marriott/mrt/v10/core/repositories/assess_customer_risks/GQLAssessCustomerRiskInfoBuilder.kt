package com.marriott.mrt.v10.core.repositories.assess_customer_risks

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAssessCustomerRisksQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateOneTimePasswordAdaptiveMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AssessCustomerRisksInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAuthenticationMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerRiskEvent
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeviceRisksAdditionalMetadataInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeviceRisksMetadataInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GenerateCustomerOneTimePasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ValidateCustomerOneTimePasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ValidateOneTimePasswordAdaptiveInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLAssessCustomerRiskInfoBuilder @Inject constructor(
        private val userAPIService: UserGQLService,
) {

    /**
     * Values to be used in Graphql Query
     */
    companion object {
        const val DEVICE_PRINT = "devicePrint"
        const val GATEWAY_PROD = "gatewayprod"
        const val IP_ADDRESS_VALUE = "255.255.255.255"
        const val MI_WEBSITE = "https://www.marriott.com/default.mi"
        private const val EMPTY_CUST_ID_MESSAGE = "Customer Id is NULL or blank"
    }

    /**
     * Error codes for validating One Time Password flows
     *
     * For more information about possible error codes,
     * see [wiki](https://marriottcloud.atlassian.net/wiki/spaces/UGI/pages/edit-v2/473269566#SMS%2FEmail-Request-mapping-Error-codes-and-Description).
     */
    object OneTimePasswordErrorCodes {
        const val OTP_MAX_ATTEMPTS_EXCEEDED = "max.otp.attempts.exceeded"
        const val SESSION_EXPIRED = "session.expired"
    }

    suspend fun build(
            customerId: String
    ): Either<AssessCustomerRiskModel, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty()) {
            Either.Failure(ApiError(EMPTY_CUST_ID_MESSAGE))
        } else {
            val input = AssessCustomerRisksInput(
                    deviceId = Optional.presentIfNotNull(DeviceUtils.Application.getDeviceId()),
                    event = Optional.presentIfNotNull(CustomerRiskEvent.CHANGE_ADDRESS),
                    id = customerId,
                    metadata = Optional.presentIfNotNull(listOf(getMetadata(DeviceUtils.Application.getDeviceId())))
            )
            when (val data = userAPIService.assessCustomerRisks(input)) {
                is Either.Success -> {
                    Either.Success(
                            mapRiskResponseToModel(response = data.value.response)
                    )
                }

                is Either.Failure -> {
                    Either.Failure(data.reason.toApiError())
                }
            }
        }

    }

    /**
     * Function to generate One Time Password using GraphQL
     * @param customerId - Users Customer ID
     * @param transactionId - Transaction Id provided by AssessCustomerRisk API
     * @param authenticationMethod - Available and user selected authentication method as per AssessCustomerRisk API
     * @param maskedValue - Masked Phone or Email value
     * @return - Success or Error - OneTimePassword is sent to registered phone or email
     */
    suspend fun generateOneTimeCustomerOTP(
            customerId: String,
            transactionId: String?,
            authenticationMethod: CustomerAuthenticationMethod,
            maskedValue: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty()) {
            Either.Failure(ApiError(EMPTY_CUST_ID_MESSAGE))
        } else {
            val input = GenerateCustomerOneTimePasswordInput(
                    id = customerId,
                    transactionId = transactionId ?: "",
                    authenticationMethod = authenticationMethod,
                    maskedValue = maskedValue
            )
            when (val data = userAPIService.generateCustomerOneTimePassword(input)) {
                is Either.Success -> {
                    if (!data.value.hasError) {
                        Either.Success(
                                data.value.response?.generateCustomerOneTimePassword?.status?.firstOrNull()?.responseStatus?.code.getOrDefault()
                        )
                    } else {
                        Either.Failure(
                                ApiError(
                                        data.value.response?.generateCustomerOneTimePassword?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message.getOrDefault()
                                )
                        )
                    }
                }

                is Either.Failure -> {
                    Either.Failure(data.reason.toApiError())
                }
            }
        }
    }

    /**
     * To check whether the mobile phone is auth enabled or not.
     * @param memberNumber - User member number
     * @return - Success or Error - API call is success or not.
     */
    suspend fun isMobileAuthEnabled(
            memberNumber: String
    ): Either<CustomerAuthStatusModel, ApiError> = withContext(Dispatchers.IO) {
        when (val data = userAPIService.checkCustomerAuthStatus(memberNumber)) {
            is Either.Success -> {
                val successResponse = data.value.response?.customerAuthMetadata
                if (!data.value.hasError && successResponse != null) {
                    Either.Success(
                            CustomerAuthStatusModel(
                                    isPhoneAuthEnabled = successResponse.isMobileAuthEnabled ?: false,
                                    isAccountActivated = successResponse.isAccountActivated
                            )
                    )
                } else {
                    Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                }

            }
            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Returns the transaction ID and generates OTP for Phone Number enrollment.
     *
     * @param phoneNumber - phone number
     * @param email - email
     * @param checkAccountAssociation - check account association
     * @return - Success or Error - OneTimePassword is sent to registered phone
     */
    suspend fun generateOneTimePasswordForPhoneNumber(
            phoneNumber: String,
            email: String,
            checkAccountAssociation: Boolean,
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        when (val data = userAPIService.generateAccountOneTimePassword(phoneNumber, email, checkAccountAssociation)) {
            is Either.Success -> {
                val successResponse =
                        data.value.response?.generateAccountOneTimePassword?.onGenerateAccountOneTimePasswordSuccessResponse
                if (!data.value.hasError && successResponse != null && successResponse.transactionId != null) {
                    Either.Success(successResponse.transactionId.getOrDefault())
                } else {
                    val responseStatus = data.value.response?.generateAccountOneTimePassword?.responseStatus
                    val responseMessage = responseStatus?.messages?.firstOrNull()?.user?.responseMessage
                    Either.Failure(
                            ApiError(
                                    message = responseMessage?.message.getOrDefault(),
                                    field = responseMessage?.field,
                                    code = responseStatus?.code,
                                    httpStatus = responseStatus?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Function to register mobile phone for the user
     * @param otpCode - oneTimePassword
     * @param phoneNumber - User Phone number
     * @param rewardsNumber - User member number
     * @param transactionId- transactionId
     * @return API response which includes success/failure
     */
    suspend fun registerMobilePhone(
            otpCode: String,
            phoneNumber: String,
            rewardsNumber: String,
            transactionId: String
    ): Either<Boolean, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = userAPIService.registerMobilePhone(
                otpCode,
                phoneNumber,
                rewardsNumber,
                transactionId
        )
        ) {
            is Either.Success -> {
                val successResponse = data.value.response?.registerMobilePhone
                if (!data.value.hasError && successResponse != null && successResponse.isPhoneUpdated == true) {
                    Either.Success(true)
                } else {
                    val responseStatus = successResponse?.status?.firstOrNull()?.responseStatus
                    val responseMessage = responseStatus?.messages?.firstOrNull()?.user?.responseMessage
                    Either.Failure(
                            ApiError(
                                    message = responseMessage?.message.getOrDefault(),
                                    field = responseMessage?.field,
                                    code = responseStatus?.code,
                                    httpStatus = responseStatus?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Function to validate Generated OneTimePassword
     * @param customerId - Users Customer Id
     * @param transactionId - Transaction Id provided by AssessCustomerRisk API
     * @param authenticationMethod - Available and user selected authentication method as per AssessCustomerRisk API
     * @param password - OTP entered by User
     * @param register - Boolean to check if we need to save this device to Profile
     * @return - Success or Error based on the OTP entered
     */
    suspend fun validateOneTimeCustomerOTP(
            customerId: String,
            transactionId: String?,
            authenticationMethod: CustomerAuthenticationMethod,
            password: String,
            register: Boolean
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        if (customerId.isEmpty()) {
            Either.Failure(ApiError(EMPTY_CUST_ID_MESSAGE))
        } else {
            val input = ValidateCustomerOneTimePasswordInput(
                    id = customerId,
                    transactionId = transactionId ?: "",
                    authenticationMethod = authenticationMethod,
                    password = password,
                    register = Optional.presentIfNotNull(register)
            )
            when (val data = userAPIService.validateCustomerOtpAdaptive(input)) {
                is Either.Success -> {
                    val status = data.value.response?.validateCustomerOneTimePassword?.status?.firstOrNull()?.responseStatus
                    val message = status?.messages?.firstOrNull()
                    data.value.response?.validateCustomerOneTimePassword?.id?.let {
                        Either.Success(it)
                    }
                            ?: Either.Failure(
                                    ApiError(
                                            message = message?.user?.responseMessage?.message
                                                    ?: message?.dev?.responseMessage?.message,
                                            field = message?.user?.responseMessage?.field
                                                    ?: message?.dev?.responseMessage?.field,
                                            code = status?.code,
                                            httpStatus = status?.httpStatus
                                    )
                            )
                }

                is Either.Failure -> {
                    Either.Failure(data.reason.toApiError())
                }
            }
        }
    }

    /**
     * Function to validate Generated OneTimePassword
     * @param isElevatedToken - Boolean to check if elevated token required
     * @param otpValue - OTP entered by user
     * @param sessionId - Session id
     * @return - Success or Error based on the OTP entered
     */
    suspend fun validateCustomerOtpAdaptive(
            isElevatedToken: Boolean,
            otpValue: String,
            sessionId: String
    ): Either<ValidateOneTimePasswordAdaptiveModel, ApiError> = withContext(Dispatchers.IO) {
        // We are passing a hardcoded value for redirectUri instead of MI_WEBSITE
        // due to backend validation returning a 400
        val input = ValidateOneTimePasswordAdaptiveInput(
                isElevatedToken = Optional.presentIfNotNull(isElevatedToken),
                otpValue = otpValue,
                redirectUri = MI_WEBSITE,
                sessionId = sessionId
        )
        when (val data = userAPIService.validateCustomerOneTimePasswordAdaptive(input)) {
            is Either.Success -> {
                val response = data.value.response
                response?.validateOneTimePasswordAdaptive?.onValidateOneTimePasswordAdaptiveSuccessResponse?.let {
                    Either.Success(
                            mapValidateOtpPasswordToModel(response = it)
                    )
                } ?: handleValidateCustomerOtpAdaptiveError(response)
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    private fun handleValidateCustomerOtpAdaptiveError(
            response: AndroidValidateOneTimePasswordAdaptiveMutation.Data?
    ): Either<ValidateOneTimePasswordAdaptiveModel, ApiError> {
        val status = response?.validateOneTimePasswordAdaptive?.responseStatus
        val message = status?.messages?.firstOrNull()
        return Either.Failure(
                ApiError(
                        message = message?.user?.responseMessage?.message
                                ?: message?.dev?.responseMessage?.message,
                        field = message?.user?.responseMessage?.field
                                ?: message?.dev?.responseMessage?.field,
                        code = status?.code,
                        httpStatus = status?.httpStatus
                )
        )
    }

    private fun mapValidateOtpPasswordToModel(
            response: AndroidValidateOneTimePasswordAdaptiveMutation.OnValidateOneTimePasswordAdaptiveSuccessResponse
    ) =
            ValidateOneTimePasswordAdaptiveModel(
                    accessToken = response.accessToken.getOrDefault(),
                    idToken = response.idToken.getOrDefault(),
                    refreshToken = response.refreshToken.getOrDefault(),
                    tokenType = response.tokenType.getOrDefault(),
                    expiresIn = response.expiresIn
            )

    private fun getMetadata(deviceId: String): DeviceRisksMetadataInput {
        val input = DeviceRisksAdditionalMetadataInput(
                key = Optional.presentIfNotNull(DEVICE_PRINT),
                value = Optional.presentIfNotNull(deviceId)
        )

        return DeviceRisksMetadataInput(
                additionalMetadata = Optional.presentIfNotNull(listOf(input)),
                devicePrint = Optional.presentIfNotNull(deviceId),
                deviceTokenCookie = Optional.presentIfNotNull(GATEWAY_PROD),
                httpAcceptLanguage = Optional.presentIfNotNull(LocaleUtils.getDeviceLanguage()),
                httpReferrer = Optional.presentIfNotNull(MI_WEBSITE),
                ipAddress = Optional.presentIfNotNull(IP_ADDRESS_VALUE),
                userAgent = Optional.presentIfNotNull(DeviceUtils.Application.getDeviceUserAgent())
        )
    }

    private fun mapRiskResponseToModel(response: AndroidAssessCustomerRisksQuery.Data?): AssessCustomerRiskModel {
        return AssessCustomerRiskModel(
                actionCode = response?.assessCustomerRisks?.actionCode?.code,
                actionDescription = response?.assessCustomerRisks?.actionCode?.description,
                assuranceLevelCode = response?.assessCustomerRisks?.assuranceLevel?.code,
                assuranceLevelDescription = response?.assessCustomerRisks?.assuranceLevel?.description,
                authenticationMethods = getAuthenticationMethodsList(
                        response?.assessCustomerRisks?.authenticationMethods
                ),
                deviceStatusCode = response?.assessCustomerRisks?.deviceStatus?.code,
                deviceStatusDescription = response?.assessCustomerRisks?.deviceStatus?.description,
                id = response?.assessCustomerRisks?.id,
                riskScore = response?.assessCustomerRisks?.riskScore,
                transactionId = response?.assessCustomerRisks?.transactionId
        )
    }

    private fun getAuthenticationMethodsList(authenticationMethods: List<AndroidAssessCustomerRisksQuery.AuthenticationMethod?>?): List<String?> {
        val methodsList = mutableListOf<String?>()
        authenticationMethods?.forEach { authenticationMethod ->
            methodsList.add(authenticationMethod?.code)
        }

        return methodsList
    }
}

/**
 * Model class that holds the data of the assessCustomerRiskGraphQL response
 * Since the data of this response is not saved to DB, table has not been created
 */
data class AssessCustomerRiskModel(
        val actionCode: String?,
        val actionDescription: String?,
        val assuranceLevelCode: String?,
        val assuranceLevelDescription: String?,
        // authenticationMethods denotes which option should be made visible, i.e. either email or SMS or none
        val authenticationMethods: List<String?>,
        val deviceStatusCode: String?,
        val deviceStatusDescription: String?,
        val id: String?,
        val riskScore: Int?,
        val transactionId: String?
)

data class ValidateOneTimePasswordAdaptiveModel(
        val accessToken: String?,
        val idToken: String?,
        val refreshToken: String?,
        val tokenType: String?,
        val expiresIn: Int?,
)

data class CustomerAuthStatusModel(
        val isPhoneAuthEnabled: Boolean?,
        val isAccountActivated: Boolean?
)

/**
 * companion objects for EMAIL and SMS types
 */
object AssessCustomerRiskAuthenticationMethodTypes {
    const val OOB_EMAIL = "OOB_EMAIL"
    const val OOB_SMS = "OOB_SMS"
    const val OOB_PHONE = "OOB_PHONE"
}
