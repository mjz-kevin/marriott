package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEnrollCustomerMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerEmailAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerNameInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollCustomerAddressDetailsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollCustomerAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollCustomerInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsents
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentRewardsProgramInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpValidationInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.join.EnrollCustomerModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject

@Suppress("LongParameterList")
class GQLJoinBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {
    suspend fun build(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            currencyCode: String,
            emailAddress: String,
            enrollmentSource: String,
            givenName: String,
            password: String,
            phone: String,
            phoneType: String,
            dialingCountryCodeSelected: String,
            postalCode: String,
            programs: String,
            surname: String,
            nameTranslated: Boolean = false,
            localizedLanguageCode: String,
            translatedGivenName: String = "",
            translatedSurName: String = "",
            otpCode: String,
            transactionId: String,
            privacyConsents: List<EnrollmentPrivacyConsents?>,
            preferredLanguage: String
    ): Either<EnrollCustomerModel, ApiError> = callGQLEnrollCustomer(
            communicationPreferences, countryCode, currencyCode,
            emailAddress, enrollmentSource, givenName,
            password, phone, phoneType, dialingCountryCodeSelected,
            postalCode, programs, surname, nameTranslated, localizedLanguageCode,
            translatedGivenName, translatedSurName, otpCode, transactionId, privacyConsents,
            preferredLanguage
    )

    private suspend fun callGQLEnrollCustomer(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            currencyCode: String,
            emailAddress: String,
            enrollmentSource: String,
            givenName: String,
            password: String,
            phone: String,
            phoneType: String,
            dialingCountryCodeSelected: String,
            postalCode: String,
            programs: String,
            surname: String,
            nameTranslated: Boolean,
            localizedLanguageCode: String,
            translatedGivenName: String,
            translatedSurName: String,
            otpCode: String,
            transactionId: String,
            privacyConsents: List<EnrollmentPrivacyConsents?>,
            preferredLanguage: String
    ): Either<EnrollCustomerModel, ApiError> = when (
        val data = userGQLService.enrollCustomer(
                buildEnrollCustomerInput(
                        communicationPreferences = communicationPreferences,
                        countryCode = countryCode,
                        currencyCode = currencyCode,
                        emailAddress = emailAddress,
                        enrollmentSource = enrollmentSource,
                        givenName = givenName,
                        password = password,
                        phone = phone,
                        phoneType = phoneType,
                        dialingCountryCodeSelected = dialingCountryCodeSelected,
                        postalCode = postalCode,
                        programs = programs,
                        surname = surname,
                        nameTranslated = nameTranslated,
                        localizedLanguageCode = localizedLanguageCode,
                        translatedGivenName = translatedGivenName,
                        translatedSurName = translatedSurName,
                        otpCode = otpCode,
                        transactionId = transactionId,
                        privacyConsents = privacyConsents,
                        preferredLanguage = preferredLanguage
                )
        )
    ) {
        is Either.Success -> {
            if (!data.value.hasError && data.value.response?.enrollCustomer != null && data.value.response?.enrollCustomer?.rewardsNumber != null) {
                Either.Success(
                        mapResponseToEnrollCustomer(data.value.response)
                )
            } else {
                val enrollCustomer = mapResponseToEnrollCustomer(data.value.response)
                Either.Failure(ApiError(enrollCustomer.status, enrollCustomer.code))
            }
        }

        is Either.Failure -> {
            Either.Failure(data.reason.toApiError())
        }
    }

    private fun buildEnrollCustomerInput(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            currencyCode: String,
            emailAddress: String,
            enrollmentSource: String,
            givenName: String,
            password: String,
            phone: String,
            phoneType: String,
            dialingCountryCodeSelected: String,
            postalCode: String,
            programs: String,
            surname: String,
            nameTranslated: Boolean,
            localizedLanguageCode: String,
            translatedGivenName: String,
            translatedSurName: String,
            otpCode: String,
            transactionId: String,
            privacyConsents: List<EnrollmentPrivacyConsents?>,
            preferredLanguage: String
    ): EnrollCustomerInput {
        return EnrollCustomerInput(
                otpValidationInput = getOtpInput(otpCode, transactionId),
                addresses = Optional.presentIfNotNull(
                        listOf(
                                buildEnrollCustomerAddressInput(countryCode, postalCode)
                        )
                ),
                communicationPreferences = Optional.presentIfNotNull(communicationPreferences),
                currencyCode = Optional.presentIfNotNull(currencyCode),
                emailAddress = Optional.presentIfNotNull(
                        CustomerEmailAddressInput(
                                address = Optional.presentIfNotNull(emailAddress),
                                primary = Optional.presentIfNotNull(true)
                        )
                ),
                enrollmentSource = Optional.presentIfNotNull(enrollmentSource),
                givenName = if (nameTranslated) {
                    translatedGivenName
                } else {
                    givenName
                },
                password = password.toOptional(),
                phone = if (phone.isBlank().not()) {
                    Optional.presentIfNotNull(
                            buildCustomerPhoneInput(dialingCountryCodeSelected, phone, phoneType)
                    )
                } else {
                    Optional.absent()
                },
                localizedLanguage = Optional.presentIfNotNull(
                        LookupInput(localizedLanguageCode)
                ),
                localizedName = if (nameTranslated) {
                    Optional.presentIfNotNull(
                            CustomerNameInput(givenName = givenName, surname = surname)
                    )
                } else {
                    Optional.absent()
                },
                programs = Optional.presentIfNotNull(
                        arrayListOf(
                                EnrollmentRewardsProgramInput(
                                        code = Optional.presentIfNotNull(programs),
                                        preferred = Optional.presentIfNotNull(true)
                                )
                        )
                ),
                sendEnrollmentEmail = Optional.presentIfNotNull(false),
                surname = if (nameTranslated) {
                    translatedSurName
                } else {
                    surname
                },
                privacyConsents = Optional.presentIfNotNull(privacyConsents),
                preferredLanguage = Optional.presentIfNotNull(preferredLanguage)
        )
    }

    private fun getOtpInput(otpCode: String, transactionId: String): Optional<OtpValidationInput?> {
        return if (otpCode.isNotEmpty() && transactionId.isNotEmpty()) {
            Optional.presentIfNotNull(
                    OtpValidationInput(
                            oneTimePassword = otpCode,
                            transactionId = transactionId
                    )
            )
        } else {
            Optional.absent()
        }
    }

    private fun buildEnrollCustomerAddressInput(
            countryCode: String,
            postalCode: String
    ): EnrollCustomerAddressInput {
        return EnrollCustomerAddressInput(
                address = Optional.presentIfNotNull(
                        EnrollCustomerAddressDetailsInput(
                                type = Optional.presentIfNotNull(AddressType.HOME),
                                postalCode = Optional.presentIfNotNull(postalCode),
                                country = Optional.presentIfNotNull(countryCode)
                        )
                )
        )
    }

    private fun buildCustomerPhoneInput(
            dialingCountryCodeSelected: String,
            phone: String,
            phoneType: String
    ): CustomerPhoneInput {
        return CustomerPhoneInput(
                country = Optional.presentIfNotNull(
                        LookupInput(
                                dialingCountryCodeSelected
                        )
                ),
                number = Optional.presentIfNotNull(phone),
                type = Optional.presentIfNotNull(LookupInput(phoneType))
        )
    }

    private fun mapResponseToEnrollCustomer(data: AndroidEnrollCustomerMutation.Data?) =
            EnrollCustomerModel(
                    rewardsNumber = data?.enrollCustomer?.rewardsNumber,
                    status = if (data?.enrollCustomer?.status?.isNotEmpty() == true) {
                        data.enrollCustomer?.status?.lastOrNull()?.responseStatus?.messages
                                ?.lastOrNull()?.user?.responseMessage?.message.orEmpty()
                    } else {
                        ""
                    },
                    code = if (data?.enrollCustomer?.status?.isNotEmpty() == true) {
                        data.enrollCustomer?.status?.lastOrNull()?.responseStatus?.code
                    } else {
                        ""
                    }
            )
}
