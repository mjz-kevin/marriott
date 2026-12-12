package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.apollographql.apollo3.api.Input
import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidActivateCustomerMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddCustomerFeaturesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAssessCustomerRisksQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChallengeUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCompleteCustomerPasswordResetMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerActivationReadinessQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerAuthMetadataQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAARefreshAccessTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEAASignInUserWithoutMFAQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidEnrollCustomerMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFolioQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFoliosQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGenerateAccountOneTimePasswordQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGenerateCustomerOneTimePasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetQrCodeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidInvalidateRefreshTokenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLookupCustomerProfilesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterLoyaltyPromotionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterMobilePhoneMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSignInUserAdaptiveQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTransliterateQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerAuthPreferenceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerCommunicationOptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerSubscriptionsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateLoyaltyRewardsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserContactInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPersonalInformationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserPreferencesMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateUserProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountActivityQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserAccountProgramPartnersQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserCorporateRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRelationshipInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRewardsInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateCustomerOneTimePasswordQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidValidateOneTimePasswordAdaptiveMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidYearlyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AccountActivationReadinessInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ActivateCustomerInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddCustomerFeaturesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AssessCustomerRisksInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ChallengeUserAdaptiveInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CompleteCustomerPasswordResetInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerActivationReadinessInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAddressDetailsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerCommunicationOptionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerContactInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerEmailAddressInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerFeaturesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPersonalInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPreferenceScopeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerSubscriptionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollCustomerInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.FolioInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.Gender
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GenerateAccountOneTimePasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GenerateCustomerOneTimePasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtUpdateCustomerAuthPreferenceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtUpdateCustomerContactInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtUpdateCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.InvalidateRefreshTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupCustomerProfilesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpValidationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RefreshAccessTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RegisterLoyaltyPromotionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RegisterMobilePhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ResetCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SignInUserAdaptiveInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SignInUserInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.TransliterateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerAuthPreferenceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerCommunicationOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerContactInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPersonalInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPreferencesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerSubscriptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateLoyaltyRewardsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ValidateCustomerOneTimePasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ValidateOneTimePasswordAdaptiveInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.EditedPersonalInformation
import com.marriott.mrt.v10.core.repositories.user.GQLEditPersonalInformationBuilder.Companion.PHONE_BUSINESS_CODE
import com.marriott.mrt.v10.core.repositories.user.GQLEditPersonalInformationBuilder.Companion.PHONE_HOME_CODE
import com.marriott.mrt.v10.core.repositories.user.GQLUpdateUserContactInformationBuilder.Companion.PHONE_CODE_MOBILE
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * This contract define all queries to fetch the user's information from remote
 */
class UserGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Method fetches the User's basic information from marriott systems
     */
    suspend fun fetchUserBasicInfo(
            customerId: String
    ): Either<GQLResponse<AndroidUserBasicInformationQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidUserBasicInformationQuery(customerId))

    /**
     * Method to fetch the User's rewards information from backend
     */
    suspend fun fetchUserRewardsInfo(
            customerId: String
    ): Either<GQLResponse<AndroidUserRewardsInformationQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidUserRewardsInformationQuery(customerId))

    /**
     * Method to fetch the User's account activity information from backend
     * Passing customer id, sort order and numberOfMonths parameters to the query
     */
    suspend fun fetchUserAccountActivities(
            customerId: String,
            numberOfMonthsSelected: Int
    ): Either<GQLResponse<AndroidUserAccountActivityQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidUserAccountActivityQuery(
                            customerId,
                            sort = "-postDate,-startDate",
                            numberOfMonths = numberOfMonthsSelected
                    )
            )

    /**
     * Returns the user's program partners from backend
     *
     * @param customerId the user's customer ID
     * @return response if API is successful, error otherwise
     */
    suspend fun fetchUserAccountProgramPartners(
            customerId: String
    ): Either<GQLResponse<AndroidUserAccountProgramPartnersQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidUserAccountProgramPartnersQuery(customerId)
            )

    suspend fun postUserPreferredLanguage(
            customerId: String,
            preferredLanguageCode: String,
            eTag: String,
    ): Either<GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateUserPersonalInformationMutation(
                            payload = UpdateCustomerPersonalInformationInput(
                                    id = customerId,
                                    revisionToken = eTag,
                                    personalInformation = Optional.presentIfNotNull(
                                            CustomerPersonalInformationInput(
                                                    // Implementation note: Since we only want to update the
                                                    // preferredLanguage, GraphQL team said we should set birthday to
                                                    // null. We can't technically set it to null, but Optional.absent()
                                                    // seems appropriate. Not 100% sure if this is the right way to
                                                    // handle this.
                                                    birthday = Optional.absent(),
                                                    preferredLanguage = Optional.presentIfNotNull(
                                                            LookupInput(
                                                                    preferredLanguageCode
                                                            )
                                                    )
                                            )
                                    )
                            )
                    ),
                    headers = mapOf("If-Match" to eTag)
            )

    /**
     * Method allows to update the User's preferences in the backend
     * The scope of all preferences are hardcoded to brand : MC
     */
    suspend fun postUserPreferences(
            customerId: String,
            eTag: String,
            idList: List<String>
    ): Either<GQLResponse<AndroidUpdateUserPreferencesMutation.Data>, GQLError> {
        val customerPreferences: Optional<List<CustomerPreferenceInput?>> =
                Optional.presentIfNotNull(
                        idList.map {
                            CustomerPreferenceInput(
                                    it,
                                    Optional.presentIfNotNull(
                                            CustomerPreferenceScopeInput(
                                                    type = Optional.presentIfNotNull(
                                                            LookupInput(code = "brand")
                                                    ),
                                                    value = Optional.presentIfNotNull("MC")
                                            )
                                    )
                            )
                        }
                )

        return marriottEndPoint.mutate(
                AndroidUpdateUserPreferencesMutation(
                        payload = UpdateCustomerPreferencesInput(
                                customerId = customerId,
                                revisionToken = eTag,
                                preferences = customerPreferences
                        )
                )
        )
    }

    /**
     * Method gets the risks associated with the customer to display the phone and email
     */
    suspend fun assessCustomerRisks(
            assessCustomerRisksInput: AssessCustomerRisksInput
    ): Either<GQLResponse<AndroidAssessCustomerRisksQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidAssessCustomerRisksQuery(assessCustomerRisksInput))

    /**
     * Function to generate OneTimePassword for the user
     * @param generateCustomerOneTimePasswordInput
     * @return
     */
    suspend fun generateCustomerOneTimePassword(
            generateCustomerOneTimePasswordInput: GenerateCustomerOneTimePasswordInput
    ): Either<GQLResponse<AndroidGenerateCustomerOneTimePasswordMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidGenerateCustomerOneTimePasswordMutation(
                            generateCustomerOneTimePasswordInput
                    )
            )

    /**
     * Function to generate OneTimePassword for the user
     * @param phoneNumber - User Phone number
     * @param email- User email
     * @return
     */
    suspend fun generateAccountOneTimePassword(
            phoneNumber: String,
            email: String,
            checkAccountAssociation: Boolean
    ): Either<GQLResponse<AndroidGenerateAccountOneTimePasswordQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidGenerateAccountOneTimePasswordQuery(
                            GenerateAccountOneTimePasswordInput(
                                    checkAccountAssociation = checkAccountAssociation.toOptional(),
                                    emailAddress = email.toOptional(),
                                    phoneNumber = phoneNumber.toOptional()
                            )
                    )
            )

    /**
     * Function to check auth status of account and mobile phone
     * @param memberNumber - User member number
     * @return response from server
     */
    suspend fun checkCustomerAuthStatus(
            memberNumber: String,
    ): Either<GQLResponse<AndroidCustomerAuthMetadataQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidCustomerAuthMetadataQuery(memberNumber))

    /**
     * Function to register mobile phone for the user
     * @param otpCode - oneTimePassword
     * @param phoneNumber - User Phone number
     * @param rewardsNumber - User member number
     * @param transactionId- transactionId
     * @return response if API is successful, error otherwise
     */
    suspend fun registerMobilePhone(
            otpCode: String,
            phoneNumber: String,
            rewardsNumber: String,
            transactionId: String
    ): Either<GQLResponse<AndroidRegisterMobilePhoneMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidRegisterMobilePhoneMutation(
                            RegisterMobilePhoneInput(
                                    oneTimePassword = otpCode,
                                    phoneNumber = phoneNumber,
                                    rewardsNumber = rewardsNumber,
                                    transactionId = transactionId
                            )
                    )
            )

    /**
     * Function to Validate user entered OneTimePassword
     * @param input
     * @return
     */
    suspend fun validateCustomerOtpAdaptive(
            input: ValidateCustomerOneTimePasswordInput
    ): Either<GQLResponse<AndroidValidateCustomerOneTimePasswordQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidValidateCustomerOneTimePasswordQuery(
                            input
                    )
            )

    /**
     * Function to Validate user entered OneTimePassword with HRT
     * @param validateOneTimePasswordAdaptiveInput
     * @return
     */
    suspend fun validateCustomerOneTimePasswordAdaptive(
            validateOneTimePasswordAdaptiveInput: ValidateOneTimePasswordAdaptiveInput
    ): Either<GQLResponse<AndroidValidateOneTimePasswordAdaptiveMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidValidateOneTimePasswordAdaptiveMutation(
                            validateOneTimePasswordAdaptiveInput
                    )
            )

    /**
     * Function to update phone number of user
     * @param UpdateCustomerContactInformationInput
     * @return
     */
    suspend fun updatePhoneNumber(
            updateCustomerContactInformationInput: UpdateCustomerContactInformationInput
    ): Either<GQLResponse<AndroidUpdateCustomerContactInformationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateCustomerContactInformationMutation(
                            updateCustomerContactInformationInput
                    )
            )

    /**
     * Method fetches the Customer Activation Readiness information from marriott systems
     */
    suspend fun fetchCustomerActivationReadiness(
            activationSource: String,
            country: String,
            givenName: String,
            postalCode: String,
            surname: String,
            username: String,
    ): Either<GQLResponse<AndroidCustomerActivationReadinessQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidCustomerActivationReadinessQuery(
                            CustomerActivationReadinessInput(
                                    activationSource = activationSource,
                                    country = country,
                                    givenName = givenName,
                                    postalCode = Optional.presentIfNotNull(postalCode),
                                    surname = surname,
                                    username = username
                            )
                    )
            )

    /**
     * Activate customer with phone OTP code
     * @param activationSource Activation source code
     * @param country Country code eg: CN, US...
     * @param givenName First name of customer
     * @param surname Last name of customer
     * @param postalCode Postal code
     * @param rewardsNumber rewards number
     */
    suspend fun fetchAccountActivationReadiness(
            activationSource: String,
            country: String,
            givenName: String,
            postalCode: String,
            surname: String,
            rewardsNumber: String,
    ): Either<GQLResponse<AndroidAccountActivationReadinessQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidAccountActivationReadinessQuery(
                            AccountActivationReadinessInput(
                                    activationSource = Input.optional(activationSource),
                                    countryCode = country,
                                    givenName = givenName,
                                    postalCode = Optional.presentIfNotNull(postalCode),
                                    surname = surname,
                                    rewardsNumber = rewardsNumber
                            )
                    )
            )

    @Suppress("LongParameterList")
    suspend fun activateCustomer(
            activationSource: String,
            countryCode: String,
            givenName: String,
            surname: String,
            password: String,
            postalCode: String?,
            rewardsNumber: String,
            emailAddress: String,
    ): Either<GQLResponse<AndroidActivateCustomerMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidActivateCustomerMutation(
                            ActivateCustomerInput(
                                    activationSource = Optional.presentIfNotNull(activationSource),
                                    countryCode = countryCode,
                                    emailAddress = Optional.presentIfNotNull(
                                            CustomerEmailAddressInput(
                                                    address = Optional.presentIfNotNull(
                                                            emailAddress
                                                    )
                                            )
                                    ),
                                    givenName = givenName,
                                    surname = surname,
                                    password = password,
                                    postalCode = Optional.presentIfNotNull(postalCode),
                                    rewardsNumber = rewardsNumber
                            )
                    )
            )

    /**
     * Activate customer with phone OTP code
     * @param activationSource Activation source code
     * @param countryCode Country code eg: CN, US...
     * @param givenName First name of customer
     * @param surname Last name of customer
     * @param password Password of the account
     * @param postalCode Postal code
     * @param rewardsNumber Member number
     * @param emailAddress Email address of customer
     * @param phoneNumber Phone number of customer
     * @param oneTimePassword One time password of user input
     * @param transactionId Transaction id from response of one time password API
     */
    @Suppress("LongParameterList")
    suspend fun activateCustomerWithOtpCode(
            activationSource: String,
            countryCode: String,
            givenName: String,
            surname: String,
            password: String,
            postalCode: String?,
            rewardsNumber: String,
            emailAddress: String,
            phoneNumber: String,
            oneTimePassword: String,
            transactionId: String,
    ): Either<GQLResponse<AndroidActivateCustomerMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidActivateCustomerMutation(
                            ActivateCustomerInput(
                                    activationSource = Optional.presentIfNotNull(activationSource),
                                    countryCode = countryCode,
                                    otpValidationInput = Optional.presentIfNotNull(
                                            OtpValidationInput(
                                                    oneTimePassword = oneTimePassword,
                                                    transactionId = transactionId
                                            )
                                    ),
                                    emailAddress = Optional.presentIfNotNull(
                                            CustomerEmailAddressInput(
                                                    address = Optional.presentIfNotNull(
                                                            emailAddress
                                                    )
                                            )
                                    ),
                                    phone = Optional.presentIfNotNull(
                                            CustomerPhoneInput(
                                                    number = Optional.presentIfNotNull(phoneNumber),
                                                    type = Optional.presentIfNotNull(
                                                            LookupInput(
                                                                    code = "MT"
                                                            )
                                                    ),
                                                    country = Optional.presentIfNotNull(
                                                            LookupInput(
                                                                    code = countryCode
                                                            )
                                                    ),
                                            )
                                    ),
                                    givenName = givenName,
                                    surname = surname,
                                    password = password,
                                    postalCode = Optional.presentIfNotNull(postalCode),
                                    rewardsNumber = rewardsNumber,
                                    sendEnrollmentEmail = Optional.presentIfNotNull(emailAddress.isNotEmpty())
                            )
                    )
            )

    suspend fun postUserGenderInformation(
            customerId: String,
            eTag: String,
            gender: String
    ): Either<GQLResponse<AndroidUpdateUserProfileMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateUserProfileMutation(
                            UpdateCustomerProfileInput(
                                    id = customerId,
                                    revisionToken = eTag,
                                    profile = Optional.presentIfNotNull(
                                            CustomerProfileInput(
                                                    gender = Optional.presentIfNotNull(
                                                            getGenderValue(gender)
                                                    )
                                            )
                                    )
                            )
                    )
            )

    private fun getGenderValue(gender: String): Gender? {
        return when (gender) {
            "M" -> Gender.MALE
            "F" -> Gender.FEMALE
            else -> null
        }
    }

    suspend fun postUserBirthDayInformation(
            customerId: String,
            eTag: String,
            birthDay: String
    ): Either<GQLResponse<AndroidUpdateUserPersonalInformationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateUserPersonalInformationMutation(
                            payload = UpdateCustomerPersonalInformationInput(
                                    id = customerId,
                                    revisionToken = eTag,
                                    personalInformation = Optional.presentIfNotNull(
                                            CustomerPersonalInformationInput(
                                                    birthday = Optional.presentIfNotNull(birthDay),
                                                    preferredLanguage = Optional.absent()
                                            )
                                    )
                            )
                    ),
                    headers = mapOf("If-Match" to eTag)
            )

    suspend fun postUserPersonalContactInformation(
            customerId: String,
            eTag: String,
            personalInfo: EditedPersonalInformation
    ): Either<GQLResponse<AndroidUpdateUserContactInformationMutation.Data>, GQLError> =

            marriottEndPoint.mutate(
                    AndroidUpdateUserContactInformationMutation(
                            payload = UpdateCustomerContactInformationInput(
                                    id = customerId,
                                    revisionToken = eTag,
                                    contactInformation = Optional.presentIfNotNull(
                                            CustomerContactInformationInput(
                                                    phones = buildPhones(personalInfo),
                                                    emails = buildEmails(personalInfo),
                                                    addresses = buildAddresses(personalInfo)
                                            )
                                    )
                            )
                    ),
                    headers = mapOf("If-Match" to eTag)
            )

    suspend fun updatePersonalContactInformationWithHrt(
            customerId: String,
            eTag: String,
            personalInfo: EditedPersonalInformation
    ): Either<GQLResponse<AndroidHrtUpdateCustomerContactInformationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidHrtUpdateCustomerContactInformationMutation(
                            input = HrtUpdateCustomerContactInformationInput(
                                    id = customerId,
                                    revisionToken = eTag,
                                    contactInformation = Optional.presentIfNotNull(
                                            CustomerContactInformationInput(
                                                    addresses = buildAddresses(personalInfo),
                                                    emails = buildEmails(personalInfo),
                                                    phones = buildPhones(personalInfo),
                                            )
                                    )
                            ),
                    ),
                    headers = mapOf("If-Match" to eTag)
            )

    private fun buildPhones(info: EditedPersonalInformation): Optional<List<CustomerPhoneInput>> {
        return Optional.presentIfNotNull(
                if (info.phoneNumber.isEmpty() &&
                    info.userHomePhoneNumber.isEmpty() &&
                    info.userBusinessPhoneNumber.isEmpty()
                ) {
                    emptyList()
                } else {
                    phoneList(info)
                }
        )
    }

    private fun buildEmails(
            info: EditedPersonalInformation
    ): Optional<List<CustomerEmailAddressInput>> {
        return Optional.presentIfNotNull(
                listOf(
                        CustomerEmailAddressInput(
                                address = Optional.presentIfNotNull(
                                        info.userEmail
                                ),
                                primary = Optional.presentIfNotNull(
                                        true
                                )
                        )
                )
        )
    }

    private fun buildAddresses(info: EditedPersonalInformation): Optional<List<CustomerAddressInput>> {
        return Optional.presentIfNotNull(
                listOf(
                        CustomerAddressInput(
                                address = Optional.presentIfNotNull(
                                        CustomerAddressDetailsInput(
                                                city = info.city,
                                                country = LookupInput(
                                                        info.countryCode
                                                ),
                                                line1 = Optional.presentIfNotNull(
                                                        info.streetAddressLine1
                                                ),
                                                line2 = Optional.presentIfNotNull(
                                                        info.streetAddressLine2
                                                ),
                                                postalCode = info.zipCode,
                                                stateProvince = info.state
                                        )
                                ),
                                type = Optional.presentIfNotNull(
                                        AddressType.HOME
                                )
                        )
                )
        )
    }

    private fun phoneList(personalInfo: EditedPersonalInformation) =
            mutableListOf<CustomerPhoneInput>().apply {
                if (personalInfo.phoneNumber.isNotEmpty()) {
                    this += CustomerPhoneInput(
                            number = Optional.presentIfNotNull(personalInfo.phoneNumber),
                            country = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = personalInfo.countryCode
                                    )
                            ),
                            type = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = PHONE_CODE_MOBILE
                                    )
                            )
                    )
                }

                if (personalInfo.userHomePhoneNumber.isNotEmpty()) {
                    this += CustomerPhoneInput(
                            number = Optional.presentIfNotNull(personalInfo.userHomePhoneNumber),
                            country = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = personalInfo.countryCode
                                    )
                            ),
                            type = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = PHONE_HOME_CODE
                                    )
                            )
                    )
                }

                if (personalInfo.userBusinessPhoneNumber.isNotEmpty()) {
                    this += CustomerPhoneInput(
                            number = Optional.presentIfNotNull(
                                    personalInfo.userBusinessPhoneNumber
                            ),
                            country = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = personalInfo.countryCode
                                    )
                            ),
                            type = Optional.presentIfNotNull(
                                    LookupInput(
                                            code = PHONE_BUSINESS_CODE
                                    )
                            )
                    )
                }

            }

    /**
     * function to enroll(join) the user
     */
    suspend fun enrollCustomer(
            customerInput: EnrollCustomerInput
    ): Either<GQLResponse<AndroidEnrollCustomerMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidEnrollCustomerMutation(customerInput))

    /**
     *  function to  update Earn Preferences
     */
    suspend fun updateLoyaltyRewards(
            updateLoyaltyRewardsInput: UpdateLoyaltyRewardsInput
    ): Either<GQLResponse<AndroidUpdateLoyaltyRewardsMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidUpdateLoyaltyRewardsMutation(updateLoyaltyRewardsInput))

    /**
     *  function to  update MFA auth Preferences
     */
    suspend fun updateCustomerAuthPreference(
            updateCustomerAuthPreferenceInput: UpdateCustomerAuthPreferenceInput
    ): Either<GQLResponse<AndroidUpdateCustomerAuthPreferenceMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateCustomerAuthPreferenceMutation(updateCustomerAuthPreferenceInput)
            )

    /**
     * function to update HRT update MFA auth preferences
     */
    suspend fun updateCustomerAuthPreferenceWithHrt(
            input: HrtUpdateCustomerAuthPreferenceInput
    ): Either<GQLResponse<AndroidHrtUpdateCustomerAuthPreferenceMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidHrtUpdateCustomerAuthPreferenceMutation(input))

    /**
     * function to changePassword
     */
    suspend fun changePassword(
            updateCustomerPasswordInput: UpdateCustomerPasswordInput
    ): Either<GQLResponse<AndroidUpdateCustomerPasswordMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidUpdateCustomerPasswordMutation(updateCustomerPasswordInput)
            )

    /**
     * function to changePassword with HRT
     */
    suspend fun changePasswordWithHrt(
            input: HrtUpdateCustomerPasswordInput
    ): Either<GQLResponse<AndroidHrtUpdateCustomerPasswordMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidHrtUpdateCustomerPasswordMutation(input))

    /**
     *  function to register promotions
     */
    suspend fun registerLoyaltyPromotion(
            registerLoyaltyPromotionsInput: RegisterLoyaltyPromotionsInput
    ): Either<GQLResponse<AndroidRegisterLoyaltyPromotionsMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidRegisterLoyaltyPromotionsMutation(registerLoyaltyPromotionsInput)
            )

    /**
     *  function to  reset user password
     */
    suspend fun resetCustomerPassword(
            resetCustomerPasswordInput: ResetCustomerPasswordInput
    ): Either<GQLResponse<AndroidResetCustomerPasswordMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidResetCustomerPasswordMutation(resetCustomerPasswordInput)
            )

    /**
     *  function to  change  password,logged out state.
     */
    suspend fun completeCustomerPasswordReset(
            completeCustomerPasswordResetInput: CompleteCustomerPasswordResetInput
    ): Either<GQLResponse<AndroidCompleteCustomerPasswordResetMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCompleteCustomerPasswordResetMutation(completeCustomerPasswordResetInput)
            )

    /**
     * Function to update Customer Communication Options
     */
    suspend fun updateCustomerCommunicationOptionsSubscription(
            customerId: String,
            revisionToken: String,
            communicationOptionsList: List<CustomerCommunicationOptionInput>?
    ): Either<GQLResponse<AndroidUpdateCustomerCommunicationOptionsMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
                AndroidUpdateCustomerCommunicationOptionsMutation(
                        input = UpdateCustomerCommunicationOptionsInput(
                                customerId = customerId,
                                revisionToken = revisionToken,
                                options = Optional.presentIfNotNull(communicationOptionsList)
                        )
                )
        )
    }

    /**
     * Function to update the Customer Features
     */
    suspend fun updateCustomerFeatures(
            customerId: String,
            customerFeaturesList: List<CustomerFeatureInput>?
    ): Either<GQLResponse<AndroidAddCustomerFeaturesMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
                AndroidAddCustomerFeaturesMutation(
                        input = AddCustomerFeaturesInput(
                                customerId = customerId,
                                customerFeatures = customerFeaturesList.orEmpty().map {
                                    CustomerFeaturesInput(
                                            code = ConsumerFeatureTypes.valueOf(it.code),
                                            value = it.value
                                    )
                                }
                        )
                )
        )
    }

    /**
     * Method gets folio information associated with the rewards number
     */
    suspend fun fetchFolio(
            folioInput: FolioInput
    ): Either<GQLResponse<AndroidFolioQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidFolioQuery(folioInput))

    /**
     * Returns a list of folios with the given rewards number.
     *
     * @param folioInput the given rewards number, date range, and property id
     * @return a list of folios if API is successful, else error
     */
    suspend fun fetchFolios(
            folioInput: FolioInput
    ): Either<GQLResponse<AndroidFoliosQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidFoliosQuery(folioInput))

    /**
     * Function to sign in using EAA Flow
     * @param signInUserInput - User Input Data
     * @return - EAA Sign In Response or Error in case of API failure
     */
    suspend fun eaaSignInUser(
            signInUserInput: SignInUserInput
    ): Either<GQLResponse<AndroidEAASignInUserWithoutMFAQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidEAASignInUserWithoutMFAQuery(signInUserInput))

    /**
     * Function to generate one time password using email or phone number of user
     * @param challengeUserInput - Input that contains users email, phone number, sessionId etc
     * @return - Response data - Success or Failure
     */
    suspend fun challengeUserEAASignIn(
            challengeUserInput: ChallengeUserAdaptiveInput
    ): Either<GQLResponse<AndroidChallengeUserAdaptiveQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidChallengeUserAdaptiveQuery(challengeUserInput))

    /**
     * Function to sign in user using EAA MFA flow
     * @param signInUserAdaptiveInput - input that contains otpValue entered by user, sessionId etc
     * @return - Response data - Success or Failure
     */
    suspend fun signInUserAdaptive(
            signInUserAdaptiveInput: SignInUserAdaptiveInput
    ): Either<GQLResponse<AndroidSignInUserAdaptiveQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidSignInUserAdaptiveQuery(signInUserAdaptiveInput))

    /**
     * Function to get a new access token given the refresh token that was provided when signing in
     * using the EAA flow.
     * @param refreshAccessTokenInput Input that contains the refresh token
     * @return Response data - Success or Failure
     */
    suspend fun signInUserRefreshToken(
            refreshAccessTokenInput: RefreshAccessTokenInput
    ): Either<GQLResponse<AndroidEAARefreshAccessTokenQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidEAARefreshAccessTokenQuery(
                            Optional.presentIfNotNull(refreshAccessTokenInput)
                    )
            )

    /**
     * Function to fetch the Previous Years Nights Details Summery
     * @param customerId
     * @param startYear
     * @param endYear
     * @return - Response data - Success or Failure
     */
    suspend fun fetchPreviousYearsNightsDetailsSummery(
            customerId: String,
            startYear: Optional<Int>,
            endYear: Optional<Int>
    ): Either<GQLResponse<AndroidYearlyQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidYearlyQuery(
                            customerId = customerId,
                            startYear = startYear,
                            endYear = endYear
                    )
            )

    /**
     * Function to transliterate the user Name
     * @param TransliterateInput - input that contains sourcesText that user input Firstname and lastName ,sourceLanguage to CHINESE and targetLanguage to ENGLISH
     * @return - Response data - Success or Failure
     */
    suspend fun transliterate(
            input: Optional<TransliterateInput>
    ): Either<GQLResponse<AndroidTransliterateQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidTransliterateQuery(input))

    /**
     * Function to update the Customer Stay Subscriptions
     */
    suspend fun updateCustomerSubscriptions(
            customerId: String,
            subscriptions: List<CustomerSubscriptionInput?>
    ): Either<GQLResponse<AndroidUpdateCustomerSubscriptionsMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
                AndroidUpdateCustomerSubscriptionsMutation(
                        input = UpdateCustomerSubscriptionsInput(
                                customerId = customerId,
                                subscriptions = subscriptions.toOptional()
                        )

                )
        )
    }

    /**
     * Returns the customer profile
     * @param input contains user input Email, Firstname, lastName and country
     * @return the customer profile if API succeeds, else returns failure
     */
    suspend fun getLookupCustomerProfiles(
            input: LookupCustomerProfilesInput
    ): Either<GQLResponse<AndroidLookupCustomerProfilesQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidLookupCustomerProfilesQuery(input))

    /**
     * Function to fetch customer QrCode
     *
     * @param customerId the user's customer ID
     * @param deviceId the unique device id
     * @return the customer qrCode if GQL succeeds, else returns failure
     */
    suspend fun getCustomerQrCode(
        customerId: String,
        deviceId: String
    ): Either<GQLResponse<AndroidGetQrCodeQuery.Data>, GQLError> =
        marriottEndPoint.query(
            AndroidGetQrCodeQuery(
                customerId = customerId,
                deviceId = Optional.present(deviceId)
            )
        )

    /**
     * Invalidates the token.
     *
     * @param refreshToken the refresh token
     * @return the response or error of the mutation
     */
    suspend fun invalidateToken(
            refreshToken: String
    ): Either<GQLResponse<AndroidInvalidateRefreshTokenMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
            AndroidInvalidateRefreshTokenMutation(
                input = InvalidateRefreshTokenInput(
                    refreshToken = refreshToken
                )
            )
        )
    }

    /**
     * Fetches the user relationship information from graphql
     * @param customerId user's cid
     * @return Either<GQLResponse, GQLError>, GQLResponse if success, else GQLError
     */
    suspend fun getUserRelationshipInformation(
        customerId: String
    ): Either<GQLResponse<AndroidUserRelationshipInformationQuery.Data>, GQLError> =
        marriottEndPoint.query(
            AndroidUserRelationshipInformationQuery(
                customerId
            )
        )

    /**
     * Fetches the user corporate relationship information from graphql
     * @param customerId user's cid
     * @returns Either<GQLResponse, GQLError>, GQLResponse if success, else GQLError
     */
    suspend fun getUserCorporateRelationshipInformation(
        customerId: String
    ): Either<GQLResponse<AndroidUserCorporateRelationshipInformationQuery.Data>, GQLError> =
        marriottEndPoint.query(
            AndroidUserCorporateRelationshipInformationQuery(
                customerId
            )
        )
}
