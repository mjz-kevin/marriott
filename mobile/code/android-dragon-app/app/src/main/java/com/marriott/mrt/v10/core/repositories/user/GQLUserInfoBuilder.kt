package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.CustomerFeatureDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.AncillaryFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PreferencesFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.FeaturesByGroupFields.PrivacyConsentFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.UserContactInformation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserGenderModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRelationShipModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.GuestInfoUtils.checkGuestInfoString
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GQLUserInfoBuilder @Inject constructor(
        private val userAPIService: UserGQLService,
        private val pushNotificationRepository: PushNotificationRepository,
        lookupsRepository: LookupsRepository
) {

    private val communicationOptionsTypes = lookupsRepository.communicationOptionsTypes
            .observeLookup()
            .filterSuccessfulValues()

    suspend fun build(
            existingModel: UserInfoModel?,
            customerId: String
    ): Either<UserInfoModel, ApiError> {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        return if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            when (val eTagResponse = buildWithETag(customerId, existingModel)) {
                is Either.Success -> {
                    Either.Success(eTagResponse.value.first)
                }

                is Either.Failure -> {
                    eTagResponse
                }
            }
        }
    }

    suspend fun buildWithETag(
            customerId: String,
            existingModel: UserInfoModel? = null
    ): Either<Pair<UserInfoModel, String?>, ApiError> {
        return when (val data = userAPIService.fetchUserBasicInfo(customerId)) {
            is Either.Success -> {
                if (data.value.response?.customer?.profile != null) {
                    Either.Success(
                            Pair(
                                    mapResponseToUserInfoModel(
                                            customerId = customerId,
                                            response = data.value.response,
                                            existingModel
                                    ),
                                    data.value.response?.customer?.revisionToken?.getOrDefault()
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

    suspend fun updateSavedPreferences(
            customerId: String,
            eTag: String,
            idList: List<String>
    ): Either<String?, ApiError> {
        return userAPIService.postUserPreferences(customerId, eTag, idList)
                .mapToEither("Failed to save preferences for $customerId") { data ->
                    val responseStatus =
                            data?.updateCustomerPreferences?.status?.firstOrNull()?.responseStatus
                    if (responseStatus?.httpStatus == 200) {
                        ""
                    } else {
                        responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                    }
                }
    }

    /**
     * Method to map the response into model
     */
    private suspend fun mapResponseToUserInfoModel(
            customerId: String,
            response: AndroidUserBasicInformationQuery.Data?,
            existingModel: UserInfoModel?,
    ) = UserInfoModel(
            customerId = customerId,
            givenName = response?.customer?.profile?.name?.givenName.titleCase().getOrDefault(
                    existingModel?.givenName
            ),
            lastName = response?.customer?.profile?.name?.surname.getOrDefault(
                    existingModel?.lastName
            ),
            localizedGivenName = response?.customer?.profile?.localizedName?.givenName,
            localizedLastName = response?.customer?.profile?.localizedName?.surname,
            isNotificationSubscribed = response?.customer?.subscriptions?.find { subscriptions ->
                (
                        subscriptions?.deviceId == DeviceUtils.Application.getDeviceId() &&
                                subscriptions.guestServiceDeviceId == pushNotificationRepository.getGuestServiceId()
                        )
            }?.subscribed
                    ?: existingModel?.isNotificationSubscribed ?: false,
            savedPropertyIds = response?.customer?.savedProperties?.map { it?.id ?: "" }.orEmpty(),
            addresses = response?.customer?.contactInformation?.userContactInformation?.addresses?.mapNotNull(
                    ::toUserAddress
            )
                    ?: existingModel?.addresses.orEmpty(),
            phones = response?.customer?.contactInformation?.userContactInformation?.phones?.mapNotNull(
                    ::toUserPhone
            )
                    ?: existingModel?.phones.orEmpty(),
            emails = response?.customer?.contactInformation?.userContactInformation?.emails?.mapNotNull(
                    ::toUserEmail
            )
                    ?: existingModel?.emails.orEmpty(),
            isSubscribedForOffer = isCustomerCommunicationOptionEnabled(
                    response?.customer?.communicationOptions
            ),
            //Todo: LookupModel parameter  will be removed once the GQL ticket https://jira.marriott.com/browse/PO-17872 is ready
            communicationOptions = response?.customer?.communicationOptions?.toCommunicationOptionsModelList(
                    communicationOptionsTypes.first()
            )
                    ?: existingModel?.communicationOptions.orEmpty(),
            featuresByGroup = toFeaturesByGroupModel(
                    response?.customer?.featuresByGroup?.featuresByGroupFields
            ),
            roomPreferences = response?.customer?.preferences?.preferences?.mapNotNull(
                    ::toUserPreference
            )
                    ?: existingModel?.roomPreferences.orEmpty(),
            userRelationships = response?.customer?.partnerRelationshipConnection.mapToPartnerRelationshipModel(),
            preferredLanguageCode = response?.customer?.profile?.preferredLanguage?.code.orEmpty(),
            birthday = response?.customer?.profile?.birthday ?: existingModel?.birthday.orEmpty(),
            gender = toUserGenderModel(response?.customer?.profile?.gender),
            mfaOptIn = response?.customer?.mfaOptIn ?: existingModel?.mfaOptIn.getOrDefault(false)
    )

    private fun isCustomerCommunicationOptionEnabled(
            options: List<AndroidUserBasicInformationQuery.CommunicationOption?>?
    ): Boolean {
        return options?.any {
            it?.method?.code?.equals(GQLSubscriptionBuilder.NOTIFICATION_METHOD, true) == true &&
                    it.subscribed == true
        }.getOrFalse()
    }

    private fun toUserAddress(address: UserContactInformation.Address?): UserAddressModel {
        val address1 = checkGuestInfoString(address?.address?.line1.getOrDefault())
        val address2 = checkGuestInfoString(address?.address?.line2.getOrDefault())
        val city = checkGuestInfoString(address?.address?.city.getOrDefault())

        return UserAddressModel(
                addressCode = "",
                addressType = address?.type?.name.getOrDefault(),
                addressLine1 = address1,
                addressLine2 = address2,
                city = city,
                state = address?.address?.stateProvince.getOrDefault(),
                country = address?.address?.country?.description.getOrDefault(),
                countryCode = address?.address?.country?.code.getOrDefault(),
                postalCode = address?.address?.postalCode.getOrDefault(),
                isMailingAddress = address?.isMailable.getOrFalse(),
                isPrimaryAddress = address?.primary.getOrFalse()
        )
    }

    private fun toUserPhone(phone: UserContactInformation.Phone?) =
            UserPhoneModel(
                    countryCode = phone?.country?.code.getOrDefault(),
                    phoneCode = phone?.type?.code.getOrDefault(),
                    phoneTypeDescription = "",
                    phoneNumber = phone?.number.getOrDefault()
            )

    private fun toUserEmail(email: UserContactInformation.Email?) =
            UserEmailModel(
                    emailAddress = email?.address.getOrDefault(),
                    isPrimary = email?.primary.getOrFalse()
            )

    private fun toUserPreference(pref: AndroidUserBasicInformationQuery.Preference?) =
            UserPreferenceModel(
                    id = pref?.id.getOrDefault(),
                    description = pref?.description.getOrDefault(),
                    categoryCode = pref?.category?.code.getOrDefault()
            )

    //Todo: Below methods should be made as extensions, so that other builders can also use it.
    private fun toFeaturesByGroupModel(featuresByGroup: FeaturesByGroupFields?) =
            FeaturesByGroupModel(
                    privacyConsentFeatures =
                    featuresByGroup?.privacyConsentFeatures?.toPrivacyConcernFeatureModel(),
                    ancillaryFeatures =
                    featuresByGroup?.ancillaryFeatures?.toAncillaryFeatureModel(),
                    preferencesFeatures =
                    featuresByGroup?.preferencesFeatures?.toPreferencesFeatureModel()
            )

    private fun List<PrivacyConsentFeature?>?.toPrivacyConcernFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun List<AncillaryFeature?>?.toAncillaryFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun List<PreferencesFeature?>?.toPreferencesFeatureModel(): List<FeatureModel>? =
            this?.mapNotNull {
                it?.customerFeatureDetails?.toFeatureModel()
            }

    private fun CustomerFeatureDetails.toFeatureModel(): FeatureModel {
        return FeatureModel(
                feature = this.feature?.code?.let {
                    FeatureDetailModel(
                            code = this.feature?.code!!,
                            enumCode = this.feature?.enumCode?.rawValue.toString(),
                            description = this.feature?.description,
                    )
                },
                value = this.value
        )
    }

    private fun toUserGenderModel(genderModel: AndroidUserBasicInformationQuery.Gender?) =
            UserGenderModel(
                    code = genderModel?.code.getOrDefault(),
                    label = genderModel?.label.getOrDefault(),
                    description = genderModel?.description.getOrDefault()
            )

    private fun List<AndroidUserBasicInformationQuery.CommunicationOption?>?.toCommunicationOptionsModelList(
            lookupModel: LookupModel?
    ): List<CommunicationOptionsModel> = this.orEmpty().mapNotNull {
        CommunicationOptionsModel(
                methodCode = it?.method?.code.toString(),
                methodDescription = it?.method?.description.toString(),
                typeCode = it?.type?.code.toString(),
                typeDescription = it?.type?.description.toString(),
                subscribed = it?.subscribed.getOrFalse(),
                label = getCommunicationOptionLabelFromLookup(
                        lookupModel,
                        it?.type?.code.toString()
                )
        )
    }

    private fun AndroidUserBasicInformationQuery.PartnerRelationshipConnection?.mapToPartnerRelationshipModel(): List<UserRelationShipModel> {
        val userRelationshipModelList: MutableList<UserRelationShipModel> = ArrayList()
        if (this?.userRelationshipFields?.residence != null) {
            userRelationshipModelList.add(
                    UserRelationShipModel(
                            relationshipId = this.userRelationshipFields.residence?.userResidentAssociations?.relationshipId,
                            type = this.userRelationshipFields.residence?.userResidentAssociations?.type?.rawValue,
                            status = this.userRelationshipFields.residence?.userResidentAssociations?.status?.rawValue,
                            associationCode = this.userRelationshipFields.residence?.userResidentAssociations?.relationshipType?.rawValue,
                            associationType = this.userRelationshipFields.residence?.userResidentAssociations?.relationshipType?.rawValue
                    )
            )
        }

        if (this?.userRelationshipFields?.associations?.clubMemberAssociations?.ritzCarltonClubMember != null) {
            userRelationshipModelList.add(
                    UserRelationShipModel(
                            relationshipId = this.userRelationshipFields.associations?.clubMemberAssociations?.ritzCarltonClubMember?.relationshipId,
                            type = null,
                            status = null,
                            associationCode = this.userRelationshipFields.associations?.clubMemberAssociations?.ritzCarltonClubMember?.associationCode,
                            associationType = this.userRelationshipFields.associations?.clubMemberAssociations?.ritzCarltonClubMember?.associationType
                    )
            )
        }

        if (this?.userRelationshipFields?.associations?.userFranchiseAssociations?.franchiseOwner != null) {
            userRelationshipModelList.add(
                    UserRelationShipModel(
                            relationshipId = this.userRelationshipFields.associations?.userFranchiseAssociations?.franchiseOwner?.relationshipId,
                            type = null,
                            status = null,
                            associationCode = this.userRelationshipFields.associations?.userFranchiseAssociations?.franchiseOwner?.associationCode,
                            associationType = this.userRelationshipFields.associations?.userFranchiseAssociations?.franchiseOwner?.associationType
                    )
            )
        }

        return userRelationshipModelList
    }

    private fun getCommunicationOptionLabelFromLookup(
            lookupModel: LookupModel?,
            typeCode: String
    ): String = lookupModel?.dataItemList?.find {
        it.code.equals(typeCode, true)
    }?.label ?: ""
}
