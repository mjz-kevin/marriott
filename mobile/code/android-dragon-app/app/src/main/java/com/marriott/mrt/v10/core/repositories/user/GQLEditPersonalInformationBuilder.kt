package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddressType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.SUCCESS_OK
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLEditPersonalInformationBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {
    companion object {
        const val PHONE_BUSINESS_CODE = "BT"
        const val PHONE_HOME_CODE = "HT"
        const val PHONE_CODE_MOBILE = "MT"
        const val ADDRESS_TYPE_CODE_HOME = "H"
    }

    suspend fun postPersonalInformation(
            customerId: String,
            eTag: String,
            personalInfo: EditedPersonalInformation
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val personalContactInfoResponse = userGQLService.postUserPersonalContactInformation(
                    customerId,
                    eTag,
                    personalInfo
            )
        ) {
            is Either.Success -> {
                if (personalContactInfoResponse.value.response?.updateCustomerContactInformation?.status?.firstOrNull()?.responseStatus?.httpStatus == 200) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    personalContactInfoResponse.value.response?.updateCustomerContactInformation?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                                            ?: "Unable to process editing personal information"

                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(personalContactInfoResponse.reason.toApiError())
            }
        }
    }

    suspend fun updatePersonalContactInformationWithHrt(
            customerId: String,
            eTag: String,
            personalInfo: EditedPersonalInformation
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val response = userGQLService.updatePersonalContactInformationWithHrt(
                    customerId,
                    eTag,
                    personalInfo
            )
        ) {
            is Either.Success -> {
                val contactInformationResponse = response.value.response?.highRiskTransaction?.updateCustomerContactInformation
                val status = contactInformationResponse?.responseStatus
                if (status?.httpStatus == SUCCESS_OK ||
                        contactInformationResponse?.onHrtUpdateCustomerContactInformationSuccessResponse != null
                ) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    message = status?.messages?.firstOrNull()?.user?.responseMessage?.message,
                                    code = status?.httpStatus.toString(),
                                    httpStatus = status?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(response.reason.toApiError())
            }
        }
    }

    suspend fun postGenderPersonalInformation(
            customerId: String,
            eTag: String,
            gender: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val genderInfoResponse = userGQLService.postUserGenderInformation(
                    customerId,
                    eTag,
                    gender
            )
        ) {
            is Either.Success -> {
                if (genderInfoResponse.value.response?.updateCustomerProfile?.status?.firstOrNull()?.responseStatus?.httpStatus == 200) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    genderInfoResponse.value.response?.updateCustomerProfile?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                                            ?: "Unable to process editing personal information"
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(genderInfoResponse.reason.toApiError())

            }

        }
    }

    suspend fun postBirthDayPersonalInformation(
            customerId: String,
            eTag: String,
            birthDay: String,
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val birthDayInfoResponse = userGQLService.postUserBirthDayInformation(
                    customerId,
                    eTag,
                    birthDay
            )
        ) {
            is Either.Success -> {
                if (birthDayInfoResponse.value.response?.updateCustomerPersonalInformation?.status?.firstOrNull()?.responseStatus?.httpStatus == 200) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    birthDayInfoResponse.value.response?.updateCustomerPersonalInformation?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                                            ?: "Unable to process editing personal information"
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(birthDayInfoResponse.reason.toApiError())

            }

        }
    }

    fun buildUserInfoModel(
            editedPersonalInfo: EditedPersonalInformation,
            userInfoModel: UserInfoModel
    ): UserInfoModel {
        val emails = listOf(
                UserEmailModel(
                        editedPersonalInfo.userEmail,
                        isPrimary = true
                )
        )
        val addresses = listOf(
                UserAddressModel(
                        state = editedPersonalInfo.state,
                        country = editedPersonalInfo.country,
                        countryCode = editedPersonalInfo.countryCode,
                        postalCode = editedPersonalInfo.zipCode,
                        isMailingAddress = userInfoModel.addresses.firstOrNull()?.isMailingAddress == true,
                        isPrimaryAddress = userInfoModel.addresses.firstOrNull()?.isPrimaryAddress == true,
                        addressType = AddressType.HOME.rawValue,
                        addressCode = ADDRESS_TYPE_CODE_HOME,
                        addressLine1 = editedPersonalInfo.streetAddressLine1,
                        addressLine2 = editedPersonalInfo.streetAddressLine2.getOrDefault(),
                        city = editedPersonalInfo.city
                )
        )
        val phones = listOf(
                UserPhoneModel(
                        phoneCode = PHONE_CODE_MOBILE,
                        phoneNumber = editedPersonalInfo.phoneNumber
                ),
                UserPhoneModel(
                        phoneCode = PHONE_HOME_CODE,
                        phoneNumber = editedPersonalInfo.userHomePhoneNumber
                ),
                UserPhoneModel(
                        phoneCode = PHONE_BUSINESS_CODE,
                        phoneNumber = editedPersonalInfo.userBusinessPhoneNumber
                )
        )

        return userInfoModel.copy(
                emails = emails,
                addresses = addresses,
                phones = phones
        ).copyModelInfo(userInfoModel)
    }
}

data class EditedPersonalInformation(
        val streetAddressLine1: String,
        val streetAddressLine2: String,
        val city: String,
        val state: String,
        val country: String,
        val countryCode: String,
        val zipCode: String,
        val userEmail: String,
        val phoneNumber: String,
        val userPhoneNumberCode: String,
        val userHomePhoneNumber: String,
        val userHomePhoneNumberCode: String,
        val userBusinessPhoneNumber: String,
        val userBusinessPhoneNumberCode: String
)
