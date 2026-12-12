package com.marriott.mrt.v10.core.repositories.user

import android.content.SharedPreferences
import androidx.core.content.edit
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAuthenticationMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsents
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.daos.qr.QRDao
import com.marriott.mrt.v10.core.persistence.daos.user.AccountActivityDao
import com.marriott.mrt.v10.core.persistence.daos.user.CommunicationPreferencesDao
import com.marriott.mrt.v10.core.persistence.daos.user.ProgramPartnerDao
import com.marriott.mrt.v10.core.persistence.daos.user.PromotionDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.daos.user.UserInfoDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.join.EnrollCustomerModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.Partner
import com.marriott.mrt.v10.core.persistence.models.user.TransliterateResponse
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesModel
import com.marriott.mrt.v10.core.persistence.models.user.UserGenderModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreviousYearsNightsDetailSummaryModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.addCommunicationOptions
import com.marriott.mrt.v10.core.persistence.models.user.isNewPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isPastPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredPromotionAchieved
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.GQLAssessCustomerRiskInfoBuilder
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.great_landing.GreatLandingJoinBuilder
import com.marriott.mrt.v10.core.repositories.transliteration.TransliterateBuilder
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository for data very closely related to a user and their status.
 *
 * All data fetching and modification related to a user should go
 * through this repository.
 */

/**
 * Generic Policies for UserRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicySixHours
private val refreshPromotionPolicy = cachePolicyFifteenMinutes
private val refreshCommunicationPrefsPolicy = cachePolicyTwentyFourHours

/**
 * ViewModels should use this observer unless the need the customer expiry and refresh policies
 */
fun <T : BaseModel> MRTModelState<T>.observeUser(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        refreshPolicy
)

/**
 * ViewModels should use this observer for getting promotions
 */
fun <T : BaseModel> MRTModelState<T>.observeUserPromotion(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        refreshPromotionPolicy
)

/**
 * ViewModels should use this observer for getting user communication preferences
 */
fun <T : BaseModel> MRTModelState<T>.observeCommunicationPreferences(): Flow<LoadingState<T>> =
        observe(
                expirePolicy,
                refreshCommunicationPrefsPolicy
        )

@Suppress("LongParameterList")
@Singleton
class UserRepository @Inject constructor(
        private val authManager: AuthManager,
        private val userInfoDao: UserInfoDao,
        private val userInfoBuilder: GQLUserInfoBuilder,
        private val rewardsDao: RewardsDao,
        private val rewardsBuilder: GQLUserRewardsBuilder,
        private val programPartnerDao: ProgramPartnerDao,
        private val programPartnersBuilder: GQLProgramPartnersBuilder,
        private val accountActivityDao: AccountActivityDao,
        private val accountActivityBuilder: GQLAccountActivityBuilder,
        private val communicationPreferencesDao: CommunicationPreferencesDao,
        private val communicationPreferencesBuilder: CommunicationPreferencesBuilder,
        private val updatePreferredLanguageBuilder: GQLUpdatePreferredLanguageBuilder,
        private val assessCustomerRiskBuilder: GQLAssessCustomerRiskInfoBuilder,
        private val promotionBuilder: UserPromotionBuilder,
        private val promotionDao: PromotionDao,
        private val qrDao: QRDao,
        private val activateAccountBuilder: GQLActivateAccountBuilder,
        private val updateUserContactInformationBuilder: GQLUpdateUserContactInformationBuilder,
        private val updateEditedPersonalInformationBuilder: GQLEditPersonalInformationBuilder,
        private val gQLJoinBuilder: GQLJoinBuilder,
        private val gQLAuthPreferenceBuilder: GQLAuthPreferenceBuilder,
        private val gQLEarnPreferencesBuilder: GQLEarnPreferencesBuilder,
        private val gQLUserPromotionsBuilder: GQLUserPromotionsBuilder,
        private val gqlSubscriptionBuilder: GQLSubscriptionBuilder,
        private val gQLResetPasswordBuilder: GQLResetPasswordBuilder,
        private val gQLCompleteCustomerPasswordResetBuilder: GQLCompleteCustomerPasswordResetBuilder,
        private val gqlCustomerFeaturesBuilder: GQLCustomerFeaturesBuilder,
        private val changePasswordBuilder: ChangePasswordBuilder,
        private val greatLandingJoinBuilder: GreatLandingJoinBuilder,
        private val gqlPreviousYearsNightsDetailSummaryBuilder: GQLPreviousYearsNightsDetailSummaryBuilder,
        private val transliterateBuilder: TransliterateBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME)
        private val notificationPreferences: SharedPreferences,
        private val featureFlagRepository: FeatureFlagRepository
) {

    companion object {
        private const val DATE_TYPE_24_MONTHS: Int = 24
        private const val DATE_TYPE_12_MONTHS: Int = 12
    }

    val userInfo: MRTCustomerModelState<UserInfoModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = userInfoDao::userInfoFlow,
                modelBuilder = userInfoBuilder::build,
                persist = userInfoDao::insert,
                cacheKey = "UserInfo"
        )
    }

    suspend fun getUserInfoFromDB(customerId: String): UserInfoModel? =
            userInfoDao.userInfo(customerId)

    val rewards: MRTCustomerModelState<UserRewardsModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = rewardsDao::rewardsFlow,
                modelBuilder = rewardsBuilder::build,
                persist = rewardsDao::insert,
                cacheKey = "CustomerRewards"
        )
    }

    suspend fun getRewardsFromDB(customerId: String): UserRewardsModel? =
            rewardsDao.rewards(customerId)

    val programPartners: MRTCustomerModelState<MyProgramPartners> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = programPartnerDao::programPartnerFlow,
                modelBuilder = programPartnersBuilder::build,
                persist = programPartnerDao::insert,
                cacheKey = "ProgramPartners ${authManager.customerIdOrEmpty}"
        )
    }

    val communicationPreferences: MRTCustomerModelState<UserCommunicationPreferencesModel> by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = communicationPreferencesDao::communicationPreferencesFlow,
                modelBuilder = communicationPreferencesBuilder::build,
                persist = communicationPreferencesDao::insert,
                cacheKey = "CommunicationPreferences"
        )
    }

    val accountActivity by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = accountActivityDao::accountActivityFlow,
                modelBuilder = { existingModel, customerId ->
                    accountActivityBuilder.build(
                            existingModel = existingModel,
                            customerId = customerId,
                            numberOfMonths = if (featureFlagRepository.isFlagEnabled(
                                        FeatureFlagEntry.MRT_INCREASE_ACCOUNT_ACTIVITY_HISTORY_FEATURE
                                )
                            ) {
                                DATE_TYPE_24_MONTHS
                            } else {
                                DATE_TYPE_12_MONTHS
                            }
                    )
                },
                persist = accountActivityDao::insert,
                cacheKey = "AccountActivity"
        )
    }

    val promotions by lazy {
        mrtModelStateManager.mrtCustomerModelState(
                model = promotionDao::promotionsFlow,
                modelBuilder = promotionBuilder::build,
                persist = promotionDao::insert,
                cacheKey = "CustomerPromotions"
        )
    }

    fun getPromotionFlow() = promotions.observeUserPromotion()
            .filterTerminalValues()
            .distinctUntilChangedBy {
                if (it is LoadingState.Error) {
                    Triple(it.value, it.isValueExpired, it.error)
                } else {
                    it
                }
            }

    suspend fun getPromotionsFromDB(customerId: String): UserPromotionsModel? =
            promotionDao.promotionsModel(customerId)

    /**
     * Returns a flow of LoadingState, which if successful contains the preferred language code as
     * returned by the API.
     */
    fun updatePreferredLanguage(newPreferredLanguageCode: String) = updateRemote(
            newModel = newPreferredLanguageCode,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(
                        authManager.customerId ?: authManager.tempCustomerId.orEmpty()
                ).mapSuccess {
                    Pair(it.first.preferredLanguageCode, it.second)
                }
            },
            updateRemote = { languageCode, eTag ->
                updatePreferredLanguageBuilder.postUserPreferredLanguage(
                        authManager.customerIdOrEmpty,
                        languageCode.getOrDefault(),
                        eTag.orEmpty()
                )
            },
            updateLocal = { languageCode ->
                userInfoDao.updatePreferredLanguageCode(
                        authManager.customerIdOrEmpty,
                        languageCode.getOrDefault()
                )
                Either.Success(Unit)
            }

    )

    suspend fun updateSortedSavedProperty(propertyIdList: List<String>) {
        val userInfo = userInfoDao.userInfo(authManager.customerIdOrEmpty)
                ?: throw NoSuchElementException("UserInfo cannot be null")
        userInfoDao.insert(
                userInfo.copy(savedPropertyIds = propertyIdList)
                        .copyModelInfo(userInfo)
        )
    }

    /**
     * Update user's room preferences
     *
     * @param preferences the list of preferences to update the user
     */
    suspend fun updateRoomPreferences(preferences: List<UserPreferenceModel>) = updateRemote(
            newModel = UserPreferenceModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first.roomPreferences, it.second)
                }
            },
            updateRemote = { _, eTag ->
                userInfoBuilder.updateSavedPreferences(
                        authManager.customerIdOrEmpty,
                        eTag.orEmpty(),
                        preferences.map { it.id }
                ).mapSuccess {}
            },
            updateLocal = {
                val userInfo = userInfoDao.userInfo(authManager.customerIdOrEmpty)
                        ?: throw NoSuchElementException("UserInfo cannot be null")

                val updatedInfo = userInfo.copy(roomPreferences = preferences)
                        .copyModelInfo(userInfo)

                userInfoDao.insert(updatedInfo)

                Either.Success(updatedInfo).mapSuccess {}
            }
    )

    /**
     * This function is used to obtain authentication methods like email and sms.
     * if this API returns both email and sms then user will be presented with both email
     * and sms options to verify his/her identity.
     * We are falling back to tempCustomerId in case if customerId is empty because in case of
     * MFA login we will not set customerId as login process would not be complete.
     * In that case customerId which is needed to fetch authentication methods will be obtained from
     * tempCustomerId
     * @return - API response which includes authentication methods
     */
    suspend fun assessRisk() = assessCustomerRiskBuilder.build(
            authManager.customerId
                    ?: authManager.tempCustomerId.orEmpty()
    ).mapToLoadingState()

    /**
     * This function is used to generate OTP based on selected authentication method.
     * We are falling back to tempCustomerId in case if customerId is empty because in case of
     * MFA login we will not set customerId as login process would not be complete.
     * In that case customerId which is needed to generate OTP will be obtained from
     * tempCustomerId
     * @return - API response which includes success/failure
     */
    suspend fun generateCustomerOneTimePassword(
            transactionId: String?,
            authenticationMethod: CustomerAuthenticationMethod,
            maskedValue: String
    ) = assessCustomerRiskBuilder.generateOneTimeCustomerOTP(
            authManager.customerId ?: authManager.tempCustomerId.orEmpty(),
            transactionId,
            authenticationMethod,
            maskedValue
    ).mapToLoadingState()

    /**
     * This function is used to generate OTP based on phone number.
     * @param phoneNumber - User Phone number
     * @param checkAccountAssociation - Boolean value to determine whether to check if the phone
     * number is associated with any account. The default is true due to most cases need to pass the true value
     * @param email - User email
     * @return - API response which includes success/failure
     */
    suspend fun generateOneTimePasswordForPhoneNumber(
            phoneNumber: String,
            checkAccountAssociation: Boolean = true,
            email: String = ""
    ) = assessCustomerRiskBuilder.generateOneTimePasswordForPhoneNumber(
            phoneNumber,
            email,
            checkAccountAssociation
    ).mapToLoadingState()

    /**
     * Function to check whether the mobile is auth enabled or not
     * @param memberNumber user member number
     * @return - API response which includes success/failure
     */
    suspend fun isMobileAuthEnabled(
            memberNumber: String
    ) = assessCustomerRiskBuilder.isMobileAuthEnabled(
            memberNumber
    ).mapToLoadingState()

    /**
     * This function register mobile phone.
     * Function to register mobile phone for the user
     * @param otpCode - oneTimePassword
     * @param phoneNumber - User Phone number
     * @param rewardsNumber - User member number
     * @param transactionId- transactionId
     * @return - API response which includes success/failure
     */
    suspend fun registerMobilePhone(
            otpCode: String,
            phoneNumber: String,
            rewardsNumber: String,
            transactionId: String
    ) = assessCustomerRiskBuilder.registerMobilePhone(
            otpCode,
            phoneNumber,
            rewardsNumber,
            transactionId
    ).mapToLoadingState()

    /**
     * This function is used to verify OTP based on selected authentication method.
     * We are falling back to tempCustomerId in case if customerId is empty because in case of
     * MFA login we will not set customerId as login process would not be complete.
     * In that case customerId which is needed to verify OTP will be obtained from
     * tempCustomerId
     * @return - API response which includes success/failure
     */
    suspend fun verifyCustomerOneTimePassword(
            transactionId: String?,
            authenticationMethod: CustomerAuthenticationMethod,
            password: String,
            register: Boolean
    ) = assessCustomerRiskBuilder.validateOneTimeCustomerOTP(
            authManager.customerId ?: authManager.tempCustomerId.orEmpty(),
            transactionId,
            authenticationMethod,
            password,
            register
    ).mapToLoadingState()

    /**
     * This function is used to verify OTP with HRT.
     * @return - API response which includes success/failure
     */
    suspend fun verifyOtpAdaptive(
            isElevatedToken: Boolean,
            otpValue: String,
            sessionId: String
    ) = assessCustomerRiskBuilder.validateCustomerOtpAdaptive(
            isElevatedToken = isElevatedToken,
            otpValue = otpValue,
            sessionId = sessionId
    ).mapToLoadingState()

    /**
     * This function is used to update the user phone number on based of customerId
     * @param countryCode - user selected country code
     * @param phoneNumber - user entered Phone number
     * @return - API response which includes success/failure
     */
    fun updateUserPhoneNumber(
            countryCode: String,
            phoneNumber: String,
            phoneType: String
    ) = updateRemote(
            newModel = UserInfoModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(
                        authManager.customerId ?: authManager.tempCustomerId.orEmpty()
                ).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote = { _, eTag ->
                updateUserContactInformationBuilder.updatePhoneNumber(
                        customerId = authManager.customerId ?: authManager.tempCustomerId.orEmpty(),
                        revisionToken = eTag.orEmpty(),
                        countryCode = countryCode,
                        phoneNumber = phoneNumber,
                        phoneType = phoneType
                ).mapSuccess { }
            },
            updateLocal = { phNumber ->
                Either.Success(Unit)
            }
    )

    suspend fun fetchCustomerActivationReadiness(
            activationSource: String,
            country: String,
            givenName: String,
            postalCode: String,
            surname: String,
            username: String,
    ) = activateAccountBuilder.build(
            activationSource,
            country,
            givenName,
            postalCode,
            surname,
            username
    ).mapToLoadingState()

    suspend fun activateCustomer(
            activationSource: String,
            countryCode: String,
            givenName: String,
            surname: String,
            password: String,
            postalCode: String?,
            rewardsNumber: String,
            emailAddress: String,
    ) = activateAccountBuilder.build(
            activationSource,
            countryCode,
            givenName,
            surname,
            password,
            postalCode,
            rewardsNumber,
            emailAddress
    ).mapToLoadingState()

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
    fun activateCustomerWithOtpCode(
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
    ) = updateRemote(
            updateRemote = {
                activateAccountBuilder.build(
                        activationSource,
                        countryCode,
                        givenName,
                        surname,
                        password,
                        postalCode,
                        rewardsNumber,
                        emailAddress,
                        phoneNumber,
                        oneTimePassword,
                        transactionId,
                )
            },
            updateLocal = {
            }
    )

    fun updateEditPersonalInformation(editedPersonalInfo: EditedPersonalInformation) = updateRemote(
            newModel = UserInfoModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote = { _, eTag ->
                updateEditedPersonalInformationBuilder.postPersonalInformation(
                        authManager.customerIdOrEmpty,
                        eTag = eTag.orEmpty(),
                        personalInfo = editedPersonalInfo
                ).mapSuccess {}
            },
            updateLocal = {
                userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                    if (this != null) {
                        val updateUserInfoModel =
                                updateEditedPersonalInformationBuilder.buildUserInfoModel(
                                        editedPersonalInfo,
                                        this
                                )
                        userInfoDao.update(updateUserInfoModel)
                        Either.Success(updateUserInfoModel).mapSuccess {}
                    } else {
                        Either.Failure(ApiError("UserInfo cannot be null"))
                    }
                }
            }
    )

    fun updatePersonalContactInformationWithHrt(editedPersonalInfo: EditedPersonalInformation) =
            updateRemote(
                    newModel = UserInfoModel::class.java,
                    fetchRemoteModel = {
                        userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                            Pair(it.first, it.second)
                        }
                    },
                    updateRemote = { _, eTag ->
                        updateEditedPersonalInformationBuilder.updatePersonalContactInformationWithHrt(
                                authManager.customerIdOrEmpty,
                                eTag = eTag.orEmpty(),
                                personalInfo = editedPersonalInfo
                        ).mapSuccess {}
                    },
                    updateLocal = {
                        userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                            if (this != null) {
                                val updateUserInfoModel =
                                        updateEditedPersonalInformationBuilder.buildUserInfoModel(
                                                editedPersonalInfo,
                                                this
                                        )
                                userInfoDao.update(updateUserInfoModel)
                                Either.Success(updateUserInfoModel).mapSuccess {}
                            } else {
                                Either.Failure(ApiError("UserInfo cannot be null"))
                            }
                        }
                    }
            )

    fun updateGenderPersonalInformation(genderCode: String) = updateRemote(
            newModel = UserInfoModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote = { _, eTag ->
                updateEditedPersonalInformationBuilder.postGenderPersonalInformation(
                        authManager.customerIdOrEmpty,
                        eTag = eTag.orEmpty(),
                        gender = genderCode
                ).mapSuccess {}
            },
            updateLocal = {
                userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                    if (this != null) {
                        val updateUserInfoModel = this.copy(
                                gender = UserGenderModel(
                                        code = genderCode,
                                        description = "",
                                        label = ""
                                )
                        ).copyModelInfo(this)
                        userInfoDao.update(updateUserInfoModel)
                        Either.Success(updateUserInfoModel).mapSuccess {}
                    } else {
                        Either.Failure(ApiError("UserInfo cannot be null"))
                    }
                }
            }
    )

    fun updateBirthDayPersonalInformation(birthDay: String) = updateRemote(
            newModel = UserInfoModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote = { _, eTag ->
                updateEditedPersonalInformationBuilder.postBirthDayPersonalInformation(
                        authManager.customerIdOrEmpty,
                        eTag = eTag.orEmpty(),
                        birthDay = birthDay,
                ).mapSuccess {}
            },
            updateLocal = {
                userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                    if (this != null) {
                        val updateUserInfoModel = this.copy(
                                birthday = birthDay
                        ).copyModelInfo(this)
                        userInfoDao.update(updateUserInfoModel)
                        Either.Success(updateUserInfoModel).mapSuccess {}
                    } else {
                        Either.Failure(ApiError("UserInfo cannot be null"))
                    }
                }
            }
    )

    /**
     * This method executes CN and Global enrollment APIs. It will first invoke CN enrollment
     * for all calls and upon successful response invokes global enrollment API.
     *
     * @param communicationPreferences Opt-in preferences
     * @param countryCode Customer's country code
     * @param currencyCode reward currency type
     * @param emailAddress email address
     * @param enrollmentSource enrollment source
     * @param givenName given/first name
     * @param password password
     * @param phone phone number
     * @param phoneType phone type
     * @param dialingCountryCodeSelected dialing country code
     * @param postalCode postal/zip code
     * @param programs enrollment rewards program
     * @param surname surname/last name
     * @param nameTranslated translation for name
     * @param translatedGivenName translation for given/first name
     * @param translatedSurName translation for surname/last name
     * @param otpCode otp code
     * @param transactionId transaction id (got from OTP Event)
     * @param privacyConsents privacy consents
     * @param deviceLocale device's current locale
     * @return a flow of the remote update response
     */
    suspend fun enrollCustomer(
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
            translatedGivenName: String = "",
            translatedSurName: String = "",
            otpCode: String = "",
            transactionId: String = "",
            privacyConsents: List<EnrollmentPrivacyConsents?>,
            deviceLocale: String
    ): Flow<LoadingState<EnrollCustomerModel>> {
        val enrollCNCustomerResponse = enrollCNCustomer(
                communicationPreferences,
                countryCode,
                emailAddress,
                givenName,
                phone,
                postalCode,
                surname
        )
        return if (enrollCNCustomerResponse is Either.Failure) {
            flowOf(enrollCNCustomerResponse.mapToLoadingState())
        } else {
            val enrollGlobalCustomerResponse = enrollGlobalCustomer(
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
                    translatedGivenName = translatedGivenName,
                    translatedSurName = translatedSurName,
                    otpCode = otpCode,
                    transactionId = transactionId,
                    privacyConsents = privacyConsents,
                    deviceLocale = deviceLocale
            )
            flowOf(
                    enrollGlobalCustomerResponse.mapToLoadingState()
            )
        }
    }

    private suspend fun enrollCNCustomer(
            communicationPreferences: List<EnrollmentCommunicationPreference?>,
            countryCode: String,
            emailAddress: String,
            givenName: String,
            phone: String,
            postalCode: String,
            surname: String
    ) = greatLandingJoinBuilder.build(
            communicationPreferences,
            countryCode,
            emailAddress,
            givenName,
            phone,
            postalCode,
            surname
    )

    private suspend fun enrollGlobalCustomer(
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
            translatedGivenName: String = "",
            translatedSurName: String = "",
            otpCode: String = "",
            transactionId: String = "",
            privacyConsents: List<EnrollmentPrivacyConsents?>,
            deviceLocale: String
    ) = gQLJoinBuilder.build(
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
            translatedGivenName = translatedGivenName,
            translatedSurName = translatedSurName,
            otpCode = otpCode,
            transactionId = transactionId,
            privacyConsents = privacyConsents,
            localizedLanguageCode = deviceLocale,
            preferredLanguage = deviceLocale
    )

    /**
     * This function updates the user's mfa auth preference.
     */
    fun updateCustomerAuthPreference(
            customerId: String,
            isMFAEnabled: Boolean
    ) =
            updateRemote(
                    updateRemote = {
                        gQLAuthPreferenceBuilder.build(
                                customerId = customerId,
                                isMFAEnabled = isMFAEnabled
                        )
                    },
                    updateLocal = {
                        userInfoDao.updateAuthPreference(customerId = customerId, mfaOptIn = it)
                    }
            )

    /**
     * Updates the user's MFA auth preferences through HRT journey.
     * The update is done remotely then, if successful, locally.
     *
     * The local update reflects the value returned from the remote update.
     *
     * @param customerId the user's customer id
     * @param isMFAEnabled the new value for the user's MFA auth preferences
     *
     * @return a flow of the remote update response
     */
    suspend fun updateCustomerAuthPreferenceWithHrt(
            customerId: String,
            isMFAEnabled: Boolean
    ) =
            updateRemote(
                    updateRemote = {
                        gQLAuthPreferenceBuilder.buildWithHrt(
                                customerId = customerId,
                                isMFAEnabled = isMFAEnabled
                        )
                    },
                    updateLocal = { result ->
                        userInfoDao.updateAuthPreference(
                                customerId = customerId,
                                mfaOptIn = result
                        )
                    }
            )

    fun updateEarnPreferences(
            customerId: String,
            isHpCurrencySelected: Boolean,
            currencyDescription: String,
            currencyCode: String,
            accountNumber: String,
            airLineCode: String
    ) = updateRemote(
            newModel = UserRewardsModel::class.java,
            fetchRemoteModel = {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote = { _, eTag ->
                gQLEarnPreferencesBuilder.build(
                        customerId,
                        eTag.orEmpty(),
                        isHpCurrencySelected = isHpCurrencySelected,
                        currencyCode = currencyCode,
                        accountNumber = accountNumber,
                        airLineCode = airLineCode
                )
            },
            updateLocal = {
                rewardsDao.updatePreferredEarnCurrency(
                        customerId,
                        currencyDescription,
                        currencyCode
                )
                if (isHpCurrencySelected.not()) {
                    rewardsDao.updatePartner(customerId, Partner(accountNumber, airLineCode, true))
                }
                Either.Success(Unit).mapSuccess {}
            }
    )

    fun toggleStayPush(
            stayPushInd: Boolean,
            deviceId: String,
            guestServiceId: String
    ) = updateRemote(
            newModel = Boolean::class,
            fetchRemoteModel =
            {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first, it.second)
                }
            },
            updateRemote =
            { _, eTag ->
                gqlSubscriptionBuilder.buildUpdatePushSubscription(
                        authManager.customerIdOrEmpty,
                        stayPushInd,
                        deviceId,
                        guestServiceId
                )
            },
            updateLocal =
            {
                userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                    if (this != null) {
                        val updateUserInfoModel = this.copy(
                                isNotificationSubscribed = stayPushInd
                        ).copyModelInfo(this)
                        userInfoDao.update(updateUserInfoModel)
                        Either.Success(updateUserInfoModel).mapSuccess {}
                    } else {
                        Either.Failure(ApiError("UserInfo cannot be null"))
                    }
                }
            }
    )

    suspend fun resetCustomerPassword(
            userName: String,
            firstName: String,
            lastName: String,
            countryCode: String,
            otpPreference: OtpPreference?
    ) = gQLResetPasswordBuilder.build(
            userName = userName,
            firstName = firstName,
            lastName = lastName,
            countryCode = countryCode,
            otpPreference = otpPreference
    ).mapToLoadingState()

    /**
     * Change password in setting main screen where user type old password and set new password
     * @param customerId boolean to determine whether to add or remove property
     * @param newPassword user enter new password
     * @param oldPassword user  holding the previous password
     */

    suspend fun changePassword(customerId: String, newPassword: String, oldPassword: String) =
            changePasswordBuilder.changePassword(
                    newPassword = newPassword,
                    oldPassword = oldPassword,
                    userName = customerId
            ).mapToLoadingState()

    /**
     * Change password in setting main screen where user type old password and set new password with hrt
     * @param customerId Email id or rewards number
     * @param newPassword user enter new password
     * @param oldPassword user  holding the previous password
     */
    suspend fun changePasswordWithHrt(
            customerId: String,
            newPassword: String,
            oldPassword: String
    ) =
            changePasswordBuilder.changePasswordWithHrt(
                    newPassword = newPassword,
                    oldPassword = oldPassword,
                    userName = customerId
            ).mapToLoadingState()

    /**
     *  transliterate in join screen where it will translate the chines name and surname into english
     *  @param givenName  user's first name
     *  @param surname user's last name
     */
    suspend fun transliterate(
            givenName: String,
            surname: String
    ): LoadingState<TransliterateResponse> =
            transliterateBuilder.build(givenName, surname).mapToLoadingState()

    /**
     * This method updates the value for the marketing push notification toggle in comm preferences screen
     * @param isOffersSubscribed - Value to set the toggle to
     * @param customerId - Used to grab the shared pref key for the user
     */
    fun toggleOffersPush(
            isOffersSubscribed: Boolean,
            customerId: String
    ) {
        notificationPreferences.edit {
            putBoolean(
                    SharedPreferenceConstants.NotificationPrefs.Keys.getMarketingPushNotificationStatusKey(
                            customerId
                    ),
                    isOffersSubscribed
            )
        }
    }

    /**
     * This method updates the Communication Preferences. Fetch the communicationOptions and later Update the
     * communicationOptions with the new toggle value and make remote call to server. Later update
     * the local
     */
    fun updateUserCommunicationPreferences(
            userChangedOptionsModelList: List<CommunicationOptionsModel>
    ) = updateRemote(
            fetchRemoteModel =
            {
                userInfoBuilder.buildWithETag(authManager.customerIdOrEmpty).mapSuccess {
                    Pair(it.first.communicationOptions, it.second)
                }
            },
            updateRemote = { remoteOptionModelList, eTag ->
                gqlSubscriptionBuilder.updateCommunicationOptionsSubscription(
                        authManager.customerIdOrEmpty,
                        eTag.orEmpty(),
                        userChangedOptionsModelList,
                        remoteOptionModelList
                ).mapSuccess {
                    it
                }
            },
            updateLocal = { optionModelList ->
                userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
                    if (this != null && !optionModelList.isNullOrEmpty()) {
                        val updateUserInfoModel = this.addCommunicationOptions(
                                optionModelList = optionModelList,
                                isSubscribedForOffer =
                                optionModelList.firstOrNull {
                                    it.methodCode.equals(
                                            GQLSubscriptionBuilder.NOTIFICATION_METHOD,
                                            true
                                    )
                                }?.subscribed.getOrFalse()
                        )
                        userInfoDao.update(updateUserInfoModel)
                        Either.Success(updateUserInfoModel).mapSuccess {}
                    } else {
                        Either.Failure(ApiError("UserInfo cannot be null"))
                    }
                }
            }
    )

    /**
     * This method updates the Customer Features
     */
    fun updateCustomerFeatures(customerFeaturesList: List<CustomerFeatureInput>?) = updateRemote(
            updateRemote = {
                gqlCustomerFeaturesBuilder.updateCustomerFeatures(
                        authManager.customerIdOrEmpty,
                        customerFeaturesList
                ).mapSuccess {
                    it
                }
            },
            updateLocal = {
                updateUserInfo(it)
            }
    )

    /**
     * Clearing data from database when user signs out
     */
    suspend fun signOut() {
        userInfoDao.clearAll()
        rewardsDao.clearAll()
        accountActivityDao.clearAll()
        communicationPreferencesDao.clearAll()
        promotionDao.clearAll()
        qrDao.clearAll()
    }

    fun registerPromotion(id: String) =
            updateRemote(
                    updateRemote = {
                        gQLUserPromotionsBuilder.build(
                                authManager.customerIdOrEmpty,
                                id = id
                        )
                    },
                    updateLocal = { remotePromotionsModel ->
                        val userPromotionModel =
                                promotionDao.promotionsModel(authManager.customerIdOrEmpty)
                                        ?: throw NoSuchElementException(
                                                "PromotionModel cannot be null"
                                        )

                        userPromotionModel.promotions.let { oldPromotions ->
                            val newPromotions = oldPromotions.map { localItem ->
                                var promotionState = localItem.promotionState
                                remotePromotionsModel.promotions.map { remoteItem ->
                                    if (remoteItem.promotionId == localItem.promotionId) {
                                        promotionState = remoteItem.promotionState
                                    }
                                }
                                // Taking locally cached PromotionModel items and updating their
                                // "promotionState" and "promotionType" to whatever we got from the API
                                localItem.copy(
                                        promotionState = promotionState,
                                        promotionType = getPromotionType(promotionState)
                                )
                            }
                            promotionDao.updatePromotionsModel(
                                    authManager.customerIdOrEmpty,
                                    newPromotions
                            )
                        }
                    }
            )

    /**
     * This method updates the UserInfo to the Database
     */
    private suspend fun updateUserInfo(featureByGroupModel: FeaturesByGroupModel) {
        userInfoDao.userInfo(authManager.customerIdOrEmpty).run {
            if (this != null) {
                val updateUserInfoModel = this.copy(
                        featuresByGroup = featureByGroupModel
                ).copyModelInfo(this)
                userInfoDao.update(updateUserInfoModel)
                Either.Success(updateUserInfoModel).mapSuccess {}
            } else {
                Either.Failure(ApiError("UserInfo cannot be null"))
            }
        }
    }

    /**
     * Get the promotion type based on the promotion state
     * @param state
     * @return promotion type
     */
    private fun getPromotionType(state: String): String {
        return when {
            state.isNewPromotion() -> {
                UserPromotionsModel.NEW_PROMOTION
            }

            state.isRegisteredPromotion() -> {
                if (state.isRegisteredPromotionAchieved()) {
                    UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS
                } else {
                    UserPromotionsModel.REGISTERED_PROMOTIONS
                }
            }

            state.isPastPromotion() -> {
                UserPromotionsModel.PAST_PROMOTION
            }

            else -> {
                StringConstants.EMPTY_STRING
            }
        }
    }

    /**
     * Changing the password in Signed out state, using mail deep linking.
     * @param password
     * @param resetToken
     */
    suspend fun completeCustomerPasswordReset(
            password: String,
            resetToken: String
    ) =
            gQLCompleteCustomerPasswordResetBuilder.build(
                    password = password,
                    resetToken = resetToken
            ).mapToLoadingState()

    suspend fun forceRefreshUserRewardsData() {
        authManager.customerId?.let { id ->
            val result = rewardsBuilder.build(rewardsDao.rewardsFlow(id).first(), id)
            if (result is Either.Success) {
                result.value.let { model ->
                    populateDefaultModelData(model)
                    rewardsDao.insert(model)
                }
            }
        }
    }

    /**
     * Changing the password by phone otp
     * @param otpCode
     * @param password
     * @param token
     * @param transactionId
     */
    suspend fun completeCustomerPasswordReset(
            otpCode: String,
            token: String,
            password: String,
            transactionId: String
    ) = gQLCompleteCustomerPasswordResetBuilder.build(
            otpCode = otpCode,
            token = token,
            password = password,
            transactionId = transactionId
    ).mapToLoadingState()

    /**
     * Function to fetch the Previous Years Nights Details Summery
     * @param startYear
     * @param endYear
     * @return remote Data
     */

    suspend fun fetchPreviousYearsNightsDetailsSummary(
            startYear: Int,
            endYear: Int
    ): LoadingState<UserPreviousYearsNightsDetailSummaryModel> =
            gqlPreviousYearsNightsDetailSummaryBuilder.build(
                    customerId = authManager.customerId
                            ?: authManager.tempCustomerId.orEmpty(),
                    startYear = startYear,
                    endYear = endYear
            ).mapToLoadingState()

    /**
     * Update the date when the point expired reminder dialog is shown
     * @param date Expired date
     * @param daysLeft the number of expired days left
     */
    fun updatePointExpiredReminderShownFlag(date: String, daysLeft: Int) {
        notificationPreferences.edit().putInt(
                SharedPreferenceConstants.NotificationPrefs.Keys.getPointExpiredDays(
                        authManager.customerId
                                ?: authManager.tempCustomerId.orEmpty()
                ),
                daysLeft
        ).apply()
        notificationPreferences.edit().putString(
                SharedPreferenceConstants.NotificationPrefs.Keys.POINT_EXPIRED_DATE,
                date
        ).apply()
    }

    /**
     * Clear the point expired reminder dialog shown flag
     */
    fun removePointExpiredReminderShownFlag() {
        notificationPreferences.edit().remove(
                SharedPreferenceConstants.NotificationPrefs.Keys.getPointExpiredDays(
                        authManager.customerId
                                ?: authManager.tempCustomerId.orEmpty()
                )
        ).apply()
        notificationPreferences.edit().remove(
                SharedPreferenceConstants.NotificationPrefs.Keys.POINT_EXPIRED_DATE
        ).apply()
    }

    /**
     * Get the point expired date by customer id
     */
    fun getPointExpiredDate() = notificationPreferences.getString(
            SharedPreferenceConstants.NotificationPrefs.Keys.POINT_EXPIRED_DATE,
            null
    )

    /**
     * Get the point expired days left by customer id
     */
    fun getPointExpiredDaysLeft() = notificationPreferences.getInt(
            SharedPreferenceConstants.NotificationPrefs.Keys.getPointExpiredDays(
                    authManager.customerId
                            ?: authManager.tempCustomerId.orEmpty()
            ),
            0
    )

    fun userEmailAddress(): Flow<String?> {
        return userInfo
            .observeUser()
            .filterTerminalValues()
            .map {
                it.value()
                    ?.emails
                    ?.primaryOrFirst()
                    ?.emailAddress
            }
    }

    /**
     * Returns the customer ID of the currently signed-in user, or `null` if unavailable.
     */
    fun currentCustomerId(): String? = authManager.customerId
}
